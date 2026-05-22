#!/usr/bin/env node
import { access, readdir, readFile } from 'node:fs/promises'
import path from 'node:path'
import process from 'node:process'
import { fileURLToPath } from 'node:url'

const REQUIRED_STRING_FIELDS = ['id', 'kind', 'status', 'ownerLane', 'evidenceFile']
const REQUIRED_ARRAY_FIELDS = ['sourceFiles', 'generatedTargets', 'guardrails']
const GENERATED_TARGET_PREFIXES = [
  'frontend/src/generated/',
  'backend/src/main/generated/',
  'backend/src/test/generated/',
  'docs/generated/',
]

export async function validateContractPacks({ rootDir = process.cwd() } = {}) {
  const root = path.resolve(rootDir)
  const { packPaths, missingManifestPaths } = await findContractPackPaths(root)
  const findings = []

  if (packPaths.length === 0) {
    addFinding(findings, {
      filePath: 'contracts',
      ruleId: 'no-contract-packs-found',
      message: 'No contract-pack.json files found under contracts/*/.',
    })
  }

  for (const missingPath of missingManifestPaths) {
    addFinding(findings, {
      filePath: toRepoPath(root, missingPath),
      ruleId: 'missing-contract-pack',
      message: 'Every first-level contracts/* directory must contain contract-pack.json.',
    })
  }

  for (const packPath of packPaths) {
    await validatePack({ root, packPath, findings })
  }

  return {
    passed: findings.length === 0,
    packCount: packPaths.length,
    findings,
  }
}

async function findContractPackPaths(root) {
  const contractsDir = path.join(root, 'contracts')
  let entries

  try {
    entries = await readdir(contractsDir, { withFileTypes: true })
  } catch (error) {
    if (error.code === 'ENOENT') {
      return { packPaths: [], missingManifestPaths: [] }
    }
    throw error
  }

  const firstLevelDirs = entries.filter((entry) => entry.isDirectory()).map((entry) => path.join(contractsDir, entry.name)).sort()
  const packPaths = []
  const missingManifestPaths = []
  for (const dir of firstLevelDirs) {
    const candidatePath = path.join(dir, 'contract-pack.json')
    try {
      await access(candidatePath)
      packPaths.push(candidatePath)
    } catch (error) {
      if (error.code !== 'ENOENT') throw error
      missingManifestPaths.push(candidatePath)
    }
  }
  return { packPaths, missingManifestPaths }
}

async function validatePack({ root, packPath, findings }) {
  const filePath = toRepoPath(root, packPath)
  let pack

  try {
    pack = JSON.parse(await readFile(packPath, 'utf8'))
  } catch (error) {
    if (error.code === 'ENOENT') {
      return
    }
    addFinding(findings, {
      filePath,
      ruleId: 'invalid-json',
      message: `Contract pack JSON could not be parsed: ${error.message}`,
    })
    return
  }

  for (const field of REQUIRED_STRING_FIELDS) {
    if (typeof pack[field] !== 'string' || pack[field].trim() === '') {
      addFinding(findings, {
        filePath,
        field,
        ruleId: 'missing-required-field',
        message: `Contract pack field "${field}" is required and must be a non-empty string.`,
      })
    }
  }

  for (const field of REQUIRED_ARRAY_FIELDS) {
    if (!Array.isArray(pack[field])) {
      addFinding(findings, {
        filePath,
        field,
        ruleId: 'missing-required-field',
        message: `Contract pack field "${field}" is required and must be an array.`,
      })
      continue
    }

    for (const [index, value] of pack[field].entries()) {
      if (typeof value !== 'string' || value.trim() === '') {
        addFinding(findings, {
          filePath,
          field,
          ruleId: 'invalid-list-entry',
          message: `Contract pack field "${field}" entry ${index} must be a non-empty string.`,
        })
      }
    }
  }

  if (Array.isArray(pack.sourceFiles)) {
    for (const sourceFile of pack.sourceFiles) {
      if (typeof sourceFile === 'string' && sourceFile.trim() !== '') {
        await validateExistingRepoFile({ root, packFilePath: filePath, field: 'sourceFiles', repoPath: sourceFile, findings })
      }
    }
  }

  if (typeof pack.evidenceFile === 'string' && pack.evidenceFile.trim() !== '') {
    await validateExistingRepoFile({ root, packFilePath: filePath, field: 'evidenceFile', repoPath: pack.evidenceFile, findings })
  }

  if (Array.isArray(pack.generatedTargets)) {
    for (const generatedTarget of pack.generatedTargets) {
      if (typeof generatedTarget !== 'string' || generatedTarget.trim() === '') {
        continue
      }
      if (!GENERATED_TARGET_PREFIXES.some((prefix) => generatedTarget.startsWith(prefix))) {
        addFinding(findings, {
          filePath,
          field: 'generatedTargets',
          ruleId: 'invalid-generated-target',
          message: `Generated target "${generatedTarget}" must start with one of: ${GENERATED_TARGET_PREFIXES.join(', ')}.`,
        })
      }
    }
  }

  await validateJsonSchemaPackExamples({ root, packPath, packFilePath: filePath, pack, findings })
}

async function validateExistingRepoFile({ root, packFilePath, field, repoPath, findings }) {
  if (path.isAbsolute(repoPath) || repoPath.split(/[\\/]/).includes('..')) {
    addFinding(findings, {
      filePath: packFilePath,
      field,
      ruleId: 'invalid-repo-path',
      message: `Path "${repoPath}" must be relative to the repo root and must not traverse upward.`,
    })
    return
  }

  const absolutePath = path.join(root, repoPath)
  try {
    await access(absolutePath)
  } catch (error) {
    if (error.code !== 'ENOENT') {
      throw error
    }
    addFinding(findings, {
      filePath: packFilePath,
      field,
      ruleId: 'missing-file',
      message: `Listed ${field} path "${repoPath}" does not exist relative to the repo root.`,
    })
  }
}

function addFinding(findings, finding) {
  findings.push(finding)
}

async function validateJsonSchemaPackExamples({ root, packPath, packFilePath, pack, findings }) {
  if (!String(pack.kind || '').includes('json-schema')) return

  const packDir = path.dirname(packPath)
  const schemasDir = path.join(packDir, 'schemas')
  let entries
  try {
    entries = await readdir(schemasDir, { withFileTypes: true })
  } catch {
    addFinding(findings, {
      filePath: packFilePath,
      ruleId: 'missing-schemas-dir',
      message: 'JSON schema contract pack must contain schemas/*.json.',
    })
    return
  }

  const schemas = new Map()
  for (const entry of entries.filter((candidate) => candidate.isFile() && candidate.name.endsWith('.json'))) {
    const absolutePath = path.join(schemasDir, entry.name)
    try {
      schemas.set(entry.name, JSON.parse(await readFile(absolutePath, 'utf8')))
    } catch (error) {
      addFinding(findings, {
        filePath: toRepoPath(root, absolutePath),
        ruleId: 'invalid-schema-json',
        message: `Schema JSON could not be parsed: ${error.message}`,
      })
    }
  }
  if (schemas.size === 0) return

  const rootSchemaName = inferRootSchemaName(pack.id, schemas)
  for (const [kind, expectedValid] of [['valid', true], ['invalid', false]]) {
    const examplesDir = path.join(packDir, 'examples', kind)
    let examples
    try {
      examples = await readdir(examplesDir, { withFileTypes: true })
    } catch {
      continue
    }
    for (const entry of examples.filter((candidate) => candidate.isFile() && candidate.name.endsWith('.json'))) {
      const absolutePath = path.join(examplesDir, entry.name)
      let value
      try {
        value = JSON.parse(await readFile(absolutePath, 'utf8'))
      } catch (error) {
        addFinding(findings, {
          filePath: toRepoPath(root, absolutePath),
          ruleId: 'invalid-example-json',
          message: `Example JSON could not be parsed: ${error.message}`,
        })
        continue
      }
      const schemaName = entry.name.includes('import-scope') && schemas.has('import-scope.schema.json')
        ? 'import-scope.schema.json'
        : rootSchemaName
      const errors = validateJsonValue(value, schemas.get(schemaName), { schemas, schemaName, pointer: '$' })
      if (expectedValid && errors.length > 0) {
        addFinding(findings, {
          filePath: toRepoPath(root, absolutePath),
          ruleId: 'valid-example-failed-schema',
          message: `Valid example failed ${schemaName}: ${errors.slice(0, 3).join('; ')}`,
        })
      }
      if (!expectedValid && errors.length === 0) {
        addFinding(findings, {
          filePath: toRepoPath(root, absolutePath),
          ruleId: 'invalid-example-passed-schema',
          message: `Invalid example unexpectedly passed ${schemaName}.`,
        })
      }
    }
  }
}

function inferRootSchemaName(packId, schemas) {
  if (packId.includes('l0-import') && schemas.has('l0-import-result.schema.json')) return 'l0-import-result.schema.json'
  if (packId.includes('avatica-runtime') && schemas.has('avatica-url-parts.schema.json')) return 'avatica-url-parts.schema.json'
  return schemas.keys().next().value
}

function validateJsonValue(value, schema, context) {
  const resolved = resolveRefSchema(schema, context)
  if (!resolved || typeof resolved !== 'object') return [`${context.pointer}: missing schema`]
  if (resolved !== schema) return validateJsonValue(value, resolved.schema, { ...context, schemaName: resolved.schemaName })

  const errors = []
  if (schema.const !== undefined && value !== schema.const) errors.push(`${context.pointer}: expected const ${JSON.stringify(schema.const)}`)
  if (schema.enum && !schema.enum.includes(value)) errors.push(`${context.pointer}: expected one of ${schema.enum.join(', ')}`)
  if (schema.type && !matchesType(value, schema.type)) errors.push(`${context.pointer}: expected type ${schema.type}`)

  if (schema.required && isPlainObject(value)) {
    for (const required of schema.required) {
      if (!(required in value)) errors.push(`${context.pointer}: missing required property ${required}`)
    }
  }

  if ((schema.type === 'object' || schema.properties) && isPlainObject(value)) {
    if (schema.additionalProperties === false && schema.properties) {
      for (const key of Object.keys(value)) {
        if (!(key in schema.properties)) errors.push(`${context.pointer}: unexpected property ${key}`)
      }
    }
    for (const [key, childSchema] of Object.entries(schema.properties || {})) {
      if (key in value) errors.push(...validateJsonValue(value[key], childSchema, { ...context, pointer: `${context.pointer}.${key}` }))
    }
  }

  if ((schema.type === 'array' || schema.items) && Array.isArray(value)) {
    if (schema.minItems !== undefined && value.length < schema.minItems) errors.push(`${context.pointer}: expected at least ${schema.minItems} items`)
    if (schema.uniqueItems && new Set(value.map((item) => JSON.stringify(item))).size !== value.length) errors.push(`${context.pointer}: expected unique items`)
    if (schema.items) value.forEach((item, index) => errors.push(...validateJsonValue(item, schema.items, { ...context, pointer: `${context.pointer}[${index}]` })))
  }

  if (typeof value === 'string') {
    if (schema.minLength !== undefined && value.length < schema.minLength) errors.push(`${context.pointer}: shorter than minLength ${schema.minLength}`)
    if (schema.maxLength !== undefined && value.length > schema.maxLength) errors.push(`${context.pointer}: longer than maxLength ${schema.maxLength}`)
    if (schema.pattern && !(new RegExp(schema.pattern).test(value))) errors.push(`${context.pointer}: does not match pattern ${schema.pattern}`)
  }
  if (typeof value === 'number') {
    if (schema.minimum !== undefined && value < schema.minimum) errors.push(`${context.pointer}: smaller than minimum ${schema.minimum}`)
    if (schema.maximum !== undefined && value > schema.maximum) errors.push(`${context.pointer}: larger than maximum ${schema.maximum}`)
  }

  if (schema.anyOf && !schema.anyOf.some((candidate) => validateJsonValue(value, candidate, context).length === 0)) errors.push(`${context.pointer}: did not match anyOf`)
  if (schema.allOf) schema.allOf.forEach((candidate) => errors.push(...validateJsonValue(value, candidate, context)))
  if (schema.not && validateJsonValue(value, schema.not, context).length === 0) errors.push(`${context.pointer}: matched forbidden not schema`)
  return errors
}

function resolveRefSchema(schema, context) {
  if (!schema?.$ref) return schema
  if (schema.$ref.startsWith('#/$defs/')) {
    return { schemaName: context.schemaName, schema: context.schemas.get(context.schemaName)?.$defs?.[schema.$ref.slice('#/$defs/'.length)] }
  }
  return { schemaName: schema.$ref, schema: context.schemas.get(schema.$ref) }
}

function matchesType(value, type) {
  if (type === 'object') return isPlainObject(value)
  if (type === 'array') return Array.isArray(value)
  if (type === 'integer') return Number.isInteger(value)
  if (type === 'number') return typeof value === 'number'
  if (type === 'string') return typeof value === 'string'
  if (type === 'boolean') return typeof value === 'boolean'
  if (type === 'null') return value === null
  return true
}

function isPlainObject(value) {
  return value !== null && typeof value === 'object' && !Array.isArray(value)
}

function toRepoPath(root, absolutePath) {
  return path.relative(root, absolutePath).split(path.sep).join('/')
}

function parseArgs(argv) {
  const rootIndex = argv.indexOf('--root')
  return {
    rootDir: rootIndex === -1 ? process.cwd() : argv[rootIndex + 1],
    json: argv.includes('--json'),
  }
}

async function runCli() {
  const { rootDir, json } = parseArgs(process.argv.slice(2))
  const result = await validateContractPacks({ rootDir })

  if (json) {
    console.log(JSON.stringify(result, null, 2))
  } else if (result.passed) {
    console.log(`Contract pack validation passed (${result.packCount} pack(s) scanned).`)
  } else {
    console.error(`Contract pack validation failed: ${result.findings.length} violation(s) in ${result.packCount} pack(s).`)
    for (const finding of result.findings) {
      const field = finding.field ? ` ${finding.field}` : ''
      console.error(`${finding.filePath}${field} ${finding.ruleId}: ${finding.message}`)
    }
  }

  process.exitCode = result.passed ? 0 : 1
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  await runCli()
}
