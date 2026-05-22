#!/usr/bin/env node
import { readdir, readFile } from 'node:fs/promises'
import path from 'node:path'
import process from 'node:process'
import { fileURLToPath } from 'node:url'

const DEFAULT_CONTRACT_PATH = 'contracts/frontend-api/source/frontend-api.contract.ts'
const DEFAULT_MANIFEST_PATH = 'contracts/frontend-api/adapter-exception-manifest.json'
const DEFAULT_SCAN_ROOTS = ['frontend/src/clients/leumitdb/api']

export async function validateFrontendApiAdapterExceptions({ rootDir = process.cwd() } = {}) {
  const root = path.resolve(rootDir)
  const findings = []
  const contractSymbols = await readContractSymbols({ root, findings })
  const manifest = await readManifest({ root, findings })
  if (!manifest) return { passed: false, findings, detectedShadows: [] }

  const scanRoots = Array.isArray(manifest.scanRoots) && manifest.scanRoots.length > 0 ? manifest.scanRoots : DEFAULT_SCAN_ROOTS
  const declarations = await readAdapterDeclarations({ root, scanRoots, findings })
  const detectedShadows = declarations.flatMap((declaration) => detectShadows(declaration, contractSymbols))
  const exceptions = Array.isArray(manifest.exceptions) ? manifest.exceptions : []
  const exceptionKeys = new Set()

  if (!Array.isArray(manifest.exceptions)) {
    findings.push({
      filePath: DEFAULT_MANIFEST_PATH,
      field: 'exceptions',
      ruleId: 'invalid-adapter-exception-manifest',
      message: 'Adapter exception manifest must contain an exceptions array.',
    })
  }

  for (const [index, exception] of exceptions.entries()) {
    validateException({ exception, index, contractSymbols, declarations, exceptionKeys, findings })
  }

  for (const shadow of detectedShadows) {
    if (!exceptionKeys.has(exceptionKey(shadow))) {
      findings.push({
        filePath: shadow.file,
        ruleId: 'undocumented-adapter-dto-shadow',
        message: `Frontend API adapter DTO shadow "${shadow.symbol}" appears to shadow contract symbol "${shadow.shadows}" but is not listed in ${DEFAULT_MANIFEST_PATH}.`,
      })
    }
  }

  return { passed: findings.length === 0, findings, detectedShadows }
}

async function readContractSymbols({ root, findings }) {
  const absolutePath = path.join(root, DEFAULT_CONTRACT_PATH)
  try {
    const source = await readFile(absolutePath, 'utf8')
    return new Set([...source.matchAll(/^export\s+(?:interface|type)\s+([A-Z][A-Za-z0-9_]*)\b/gm)].map((match) => match[1]))
  } catch (error) {
    findings.push({
      filePath: DEFAULT_CONTRACT_PATH,
      ruleId: error.code === 'ENOENT' ? 'missing-frontend-api-contract' : 'unreadable-frontend-api-contract',
      message: `Could not read frontend API source contract: ${error.message}`,
    })
    return new Set()
  }
}

async function readManifest({ root, findings }) {
  const absolutePath = path.join(root, DEFAULT_MANIFEST_PATH)
  try {
    const raw = await readFile(absolutePath, 'utf8')
    return JSON.parse(raw)
  } catch (error) {
    findings.push({
      filePath: DEFAULT_MANIFEST_PATH,
      ruleId: error.code === 'ENOENT' ? 'missing-adapter-exception-manifest' : 'invalid-adapter-exception-manifest',
      message: `Could not read frontend API adapter exception manifest: ${error.message}`,
    })
    return null
  }
}

async function readAdapterDeclarations({ root, scanRoots, findings }) {
  const files = []
  for (const scanRoot of scanRoots) {
    if (!isSafeRepoPath(scanRoot)) {
      findings.push({
        filePath: DEFAULT_MANIFEST_PATH,
        field: 'scanRoots',
        ruleId: 'invalid-repo-path',
        message: `scanRoots entry "${scanRoot}" must be relative to the repo root and must not traverse upward.`,
      })
      continue
    }
    await collectTsFiles(path.join(root, scanRoot), files)
  }

  const declarations = []
  for (const file of files.sort()) {
    const source = await readFile(file, 'utf8')
    const repoPath = toRepoPath(root, file)
    for (const match of source.matchAll(/^(?:export\s+)?(?:interface|type)\s+([A-Z][A-Za-z0-9_]*)\b/gm)) {
      declarations.push({ file: repoPath, symbol: match[1] })
    }
  }
  return declarations
}

async function collectTsFiles(dir, files) {
  let entries
  try {
    entries = await readdir(dir, { withFileTypes: true })
  } catch (error) {
    if (error.code === 'ENOENT') return
    throw error
  }
  for (const entry of entries) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      if (entry.name === 'node_modules' || entry.name === 'dist') continue
      await collectTsFiles(full, files)
    } else if (/\.(ts|tsx)$/.test(entry.name) && !entry.name.endsWith('.test.ts') && !entry.name.endsWith('.test.tsx')) {
      files.push(full)
    }
  }
}

function detectShadows(declaration, contractSymbols) {
  const candidates = candidateContractSymbols(declaration.symbol)
  return Array.from(candidates).filter((candidate) => contractSymbols.has(candidate)).map((candidate) => ({ ...declaration, shadows: candidate }))
}

function candidateContractSymbols(symbol) {
  const candidates = new Set([symbol])
  if (symbol.startsWith('Backend') && symbol.length > 'Backend'.length) candidates.add(symbol.slice('Backend'.length))
  if (symbol.endsWith('Input')) candidates.add(`${symbol.slice(0, -'Input'.length)}Request`)
  if (symbol.endsWith('Credentials')) candidates.add(`${symbol.slice(0, -'Credentials'.length)}Request`)
  return candidates
}

function validateException({ exception, index, contractSymbols, declarations, exceptionKeys, findings }) {
  const fieldPath = `exceptions[${index}]`
  if (!exception || typeof exception !== 'object' || Array.isArray(exception)) {
    findings.push({ filePath: DEFAULT_MANIFEST_PATH, field: fieldPath, ruleId: 'invalid-adapter-exception', message: 'Exception entry must be an object.' })
    return
  }

  const { file, symbol, shadows, reason, removeWhen } = exception
  for (const field of ['file', 'symbol', 'reason', 'removeWhen']) {
    if (typeof exception[field] !== 'string' || exception[field].trim() === '') {
      findings.push({ filePath: DEFAULT_MANIFEST_PATH, field: `${fieldPath}.${field}`, ruleId: 'invalid-adapter-exception', message: `Exception field "${field}" must be a non-empty string.` })
    }
  }
  if (!Array.isArray(shadows) || shadows.length === 0 || shadows.some((value) => typeof value !== 'string' || value.trim() === '')) {
    findings.push({ filePath: DEFAULT_MANIFEST_PATH, field: `${fieldPath}.shadows`, ruleId: 'invalid-adapter-exception', message: 'Exception field "shadows" must be a non-empty string array.' })
  }
  if (typeof file === 'string' && !isSafeRepoPath(file)) {
    findings.push({ filePath: DEFAULT_MANIFEST_PATH, field: `${fieldPath}.file`, ruleId: 'invalid-repo-path', message: `Exception file "${file}" must be relative to the repo root and must not traverse upward.` })
  }

  if (typeof file === 'string' && typeof symbol === 'string') {
    const declarationExists = declarations.some((declaration) => declaration.file === file && declaration.symbol === symbol)
    if (!declarationExists) {
      findings.push({ filePath: DEFAULT_MANIFEST_PATH, field: fieldPath, ruleId: 'stale-adapter-exception', message: `Exception for ${file}#${symbol} does not match an existing type/interface declaration.` })
    }
  }

  if (Array.isArray(shadows)) {
    for (const shadow of shadows) {
      if (typeof shadow !== 'string' || shadow.trim() === '') continue
      if (!contractSymbols.has(shadow)) {
        findings.push({ filePath: DEFAULT_MANIFEST_PATH, field: `${fieldPath}.shadows`, ruleId: 'unknown-shadow-contract-symbol', message: `Exception references unknown frontend API contract symbol "${shadow}".` })
      }
      if (typeof file === 'string' && typeof symbol === 'string') exceptionKeys.add(exceptionKey({ file, symbol, shadows: shadow }))
    }
  }
}

function exceptionKey({ file, symbol, shadows }) {
  return `${file}#${symbol}->${shadows}`
}

function isSafeRepoPath(repoPath) {
  return typeof repoPath === 'string' && repoPath.trim() !== '' && !path.isAbsolute(repoPath) && !repoPath.split(/[\\/]/).includes('..')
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
  const result = await validateFrontendApiAdapterExceptions({ rootDir })

  if (json) {
    console.log(JSON.stringify(result, null, 2))
  } else if (result.passed) {
    console.log(`Frontend API adapter exception manifest validation passed (${result.detectedShadows.length} documented shadow(s) detected).`)
  } else {
    console.error(`Frontend API adapter exception manifest validation failed: ${result.findings.length} violation(s).`)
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
