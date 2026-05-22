#!/usr/bin/env node
import { mkdir, readFile, writeFile } from 'node:fs/promises'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const ALLOWED_CLASSES = new Set(['shell', 'preview', 'apply', 'operation', 'job'])
const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url))
const REPO_ROOT = path.resolve(SCRIPT_DIR, '../..')

export const DEFAULT_PATHS = Object.freeze({
  inventory: path.resolve(REPO_ROOT, '../../ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md'),
  registry: path.resolve(REPO_ROOT, 'contracts/commands/source/command-registry.yaml'),
  externalLegacyRegistry: path.resolve(REPO_ROOT, '../../ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml'),
  pack: path.resolve(REPO_ROOT, 'contracts/commands/contract-pack.json'),
  generatedInventory: path.resolve(REPO_ROOT, 'contracts/commands/source/command-inventory.generated.json'),
  commandIdSchema: path.resolve(REPO_ROOT, 'contracts/commands/schemas/command-id.schema.json'),
  commandResultSchema: path.resolve(REPO_ROOT, 'contracts/commands/schemas/command-result.schema.json'),
  evidence: path.resolve(REPO_ROOT, 'docs/reports/contracts/commands-evidence.md'),
})

function stripBackticks(value) {
  return value.trim().replace(/`/g, '')
}

function parseListCell(value) {
  const normalized = value.trim()
  if (normalized === '' || normalized === 'none') return []
  return normalized
    .split(/\s*,\s*/)
    .map((part) => stripBackticks(part))
    .filter(Boolean)
}

function splitMarkdownRow(line) {
  const trimmed = line.trim()
  if (!trimmed.startsWith('|') || !trimmed.endsWith('|')) return null
  return trimmed
    .slice(1, -1)
    .split('|')
    .map((cell) => cell.trim())
}

export function parseCommandInventoryMarkdown(markdown) {
  const commands = []
  for (const [lineIndex, line] of markdown.split(/\r?\n/).entries()) {
    const cells = splitMarkdownRow(line)
    if (!cells || cells.length < 6) continue

    const idMatch = cells[0].match(/^`(commands\.ibmi\.[^`]+)`$/)
    if (!idMatch) continue

    const id = idMatch[1]
    const commandClass = cells[1].trim()
    if (!ALLOWED_CLASSES.has(commandClass)) {
      throw new Error(`invalid command class "${commandClass}" for ${id} at line ${lineIndex + 1}`)
    }

    commands.push({
      id,
      class: commandClass,
      target: stripBackticks(cells[2]),
      invocationSources: parseListCell(cells[3]),
      resultTargets: parseListCell(cells[4]),
      mutation: cells.slice(5).join(' | ').trim(),
      sourceLine: lineIndex + 1,
    })
  }

  const seen = new Set()
  const duplicates = []
  for (const command of commands) {
    if (seen.has(command.id)) duplicates.push(command.id)
    seen.add(command.id)
  }
  if (duplicates.length > 0) {
    throw new Error(`duplicate command ids in inventory: ${[...new Set(duplicates)].join(', ')}`)
  }

  return commands
}

export function parseRegistryYamlIds(yaml) {
  const ids = []
  for (const line of yaml.split(/\r?\n/)) {
    const match = line.match(/^\s*-\s+id:\s*([^#\s].*?)\s*$/)
    if (match) ids.push(match[1].replace(/^['"]|['"]$/g, ''))
  }
  return ids
}

export function auditCommandIds(canonicalIds, registryIds) {
  const canonical = [...new Set(canonicalIds)].sort()
  const registry = [...new Set(registryIds)].sort()
  const registrySet = new Set(registry)
  const canonicalSet = new Set(canonical)
  const missingInRegistry = canonical.filter((id) => !registrySet.has(id))
  const extraInRegistry = registry.filter((id) => !canonicalSet.has(id))
  return {
    canonicalCount: canonical.length,
    registryCount: registry.length,
    missingInRegistry,
    extraInRegistry,
    hasDrift: missingInRegistry.length > 0 || extraInRegistry.length > 0,
  }
}

export function buildCommandIdSchema(commands) {
  return {
    $schema: 'https://json-schema.org/draft/2020-12/schema',
    $id: 'https://leumitdb.local/contracts/commands/schemas/command-id.schema.json',
    title: 'LeumitDB IBM i Workbench Canonical Command Id',
    description:
      'Canonical commands.ibmi.* ids parsed from ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md. Legacy command ids are intentionally not aliases.',
    type: 'string',
    enum: [...new Set(commands.map((command) => command.id))].sort(),
  }
}

export function buildCommandResultSchema() {
  return {
    $schema: 'https://json-schema.org/draft/2020-12/schema',
    $id: 'https://leumitdb.local/contracts/commands/schemas/command-result.schema.json',
    title: 'LeumitDB Command Result',
    type: 'object',
    additionalProperties: false,
    required: ['commandId', 'status'],
    properties: {
      commandId: { $ref: './command-id.schema.json' },
      status: { type: 'string', enum: ['previewed', 'applied', 'rejected', 'operationStarted'] },
      operationId: { type: 'string', minLength: 1 },
      jobId: { type: 'string', minLength: 1 },
      snapshotId: { type: 'string', minLength: 1 },
      changedResources: { type: 'array', items: { type: 'string', minLength: 1 }, uniqueItems: true },
      focus: { type: 'object', additionalProperties: true },
      panel: { type: 'object', additionalProperties: true },
      dialog: { type: 'object', additionalProperties: true },
      toast: { type: 'object', additionalProperties: true },
      issues: {
        type: 'array',
        items: {
          type: 'object',
          additionalProperties: true,
          required: ['code', 'message'],
          properties: {
            code: { type: 'string', minLength: 1 },
            message: { type: 'string', minLength: 1 },
            target: { type: 'string', minLength: 1 },
            severity: { type: 'string', enum: ['info', 'warning', 'error'] },
          },
        },
      },
    },
  }
}

export function buildGeneratedInventory(commands) {
  return {
    source: '../../ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md',
    commandCount: commands.length,
    commands: commands.map((command) => ({
      id: command.id,
      class: command.class,
      target: command.target,
      invocationSources: command.invocationSources,
      resultTargets: command.resultTargets,
      mutation: command.mutation,
      sourceLine: command.sourceLine,
    })),
  }
}

export function buildLocalCommandRegistryYaml(commands) {
  const lines = ['contract: leumitdb-commands', 'commandIds:']
  for (const command of [...commands].sort((left, right) => left.id.localeCompare(right.id))) {
    const domain = command.id.split('.')[2] || 'ibmi'
    lines.push(`- id: ${command.id}`)
    lines.push(`  domain: ${domain}`)
    lines.push(`  class: ${command.class}`)
  }
  return `${lines.join('\n')}\n`
}

export function buildContractPack(commands) {
  return {
    id: 'contracts.leumitdb.commands',
    kind: 'command-contract-pack',
    status: 'implemented-existing',
    ownerLane: 'Lane B - Command Runtime Contracts',
    sourceFiles: [
      'contracts/commands/source/command-inventory.generated.json',
      'contracts/commands/source/command-registry.yaml',
      'contracts/commands/schemas/command-id.schema.json',
      'contracts/commands/schemas/command-result.schema.json',
      'contracts/commands/frontend-reachability-exceptions.json',
      'contracts/commands/schemas/frontend-reachability-exceptions.schema.json',
    ],
    generatedTargets: [],
    guardrails: [
      'node tools/contract-kernel/validate-command-inventory.mjs --audit records current canonical-vs-legacy drift.',
      'node tools/contract-kernel/validate-command-inventory.mjs --strict is the future gate after command registry migration.',
      `Canonical command count: ${commands.length}; legacy ids are not silently aliased.`,
      'node tools/contract-kernel/validate-command-handler-coverage.mjs fails guarded frontend invocation sources unless commands are registered or explicitly disabled in contracts/commands/frontend-reachability-exceptions.json.',
    ],
    evidenceFile: 'docs/reports/contracts/commands-evidence.md',
  }
}

function formatJson(value) {
  return `${JSON.stringify(value, null, 2)}\n`
}

export function buildEvidence({ commands, localDrift, externalLegacyDrift, inventoryPath, registryPath, externalLegacyRegistryPath }) {
  const lines = []
  lines.push('# Commands Contract Evidence')
  lines.push('')
  lines.push('Generated by `tools/contract-kernel/validate-command-inventory.mjs`.')
  lines.push('')
  lines.push('## Sources')
  lines.push('')
  lines.push(`- Command inventory: \`${path.relative(REPO_ROOT, inventoryPath)}\``)
  lines.push(`- Strict local registry: \`${path.relative(REPO_ROOT, registryPath)}\``)
  lines.push(`- External legacy registry evidence source: \`${path.relative(REPO_ROOT, externalLegacyRegistryPath)}\``)
  lines.push('')
  lines.push('## Canonical Inventory')
  lines.push('')
  lines.push(`- Canonical \`commands.ibmi.*\` ids: ${commands.length}`)
  lines.push(`- Allowed classes observed: ${[...new Set(commands.map((command) => command.class))].sort().join(', ')}`)
  lines.push('- Legacy ids are not treated as aliases. Any non-canonical local registry id is strict drift.')
  lines.push('')
  lines.push('## Strict Gate vs Local LeumitDB Registry')
  lines.push('')
  lines.push(`- Local registry ids: ${localDrift.registryCount}`)
  lines.push(`- Missing canonical ids in local registry: ${localDrift.missingInRegistry.length}`)
  lines.push(`- Extra non-canonical ids in local registry: ${localDrift.extraInRegistry.length}`)
  lines.push(`- Strict status: ${localDrift.hasDrift ? 'FAIL' : 'PASS'}`)
  lines.push('')
  lines.push('## External ApplicationShell Legacy Drift — Evidence Only')
  lines.push('')
  lines.push(`- External registry ids: ${externalLegacyDrift.registryCount}`)
  lines.push(`- Missing canonical ids in external registry: ${externalLegacyDrift.missingInRegistry.length}`)
  lines.push(`- Extra non-canonical ids in external registry: ${externalLegacyDrift.extraInRegistry.length}`)
  lines.push('- Strict gate impact: none')
  lines.push('')
  lines.push('### External missing canonical ids')
  lines.push('')
  if (externalLegacyDrift.missingInRegistry.length === 0) lines.push('- None')
  else externalLegacyDrift.missingInRegistry.forEach((id) => lines.push(`- \`${id}\``))
  lines.push('')
  lines.push('### External extra legacy ids')
  lines.push('')
  if (externalLegacyDrift.extraInRegistry.length === 0) lines.push('- None')
  else externalLegacyDrift.extraInRegistry.forEach((id) => lines.push(`- \`${id}\``))
  lines.push('')
  lines.push('## Frontend invocation-source reachability guard')
  lines.push('')
  lines.push('- Guarded sources: `graphToolbar`, `editorToolbar`, `commandMenu`, `treeContextMenu`, `graphContextMenu`, `editorContextMenu`.')
  lines.push('- Guard behavior: commands declared on guarded visible sources must be frontend-registered or explicitly disabled in `contracts/commands/frontend-reachability-exceptions.json` with a user-facing disabled reason.')
  lines.push('- Gate: `node tools/contract-kernel/validate-command-handler-coverage.mjs`.')
  lines.push('')
  lines.push('## Canonical command ids')
  lines.push('')
  commands
    .map((command) => command.id)
    .sort()
    .forEach((id) => lines.push(`- \`${id}\``))
  return `${lines.join('\n')}\n`
}

async function writeArtifact(filePath, contents) {
  await mkdir(path.dirname(filePath), { recursive: true })
  await writeFile(filePath, contents)
}

export async function buildExpectedArtifacts(options = {}) {
  const paths = { ...DEFAULT_PATHS, ...options.paths }
  const inventoryMarkdown = await readFile(paths.inventory, 'utf8')
  const commands = parseCommandInventoryMarkdown(inventoryMarkdown)
  const canonicalIds = commands.map((command) => command.id)

  let registryYaml
  try {
    registryYaml = await readFile(paths.registry, 'utf8')
  } catch (error) {
    if (error.code !== 'ENOENT') throw error
    registryYaml = buildLocalCommandRegistryYaml(commands)
  }
  const externalLegacyRegistryYaml = await readFile(paths.externalLegacyRegistry, 'utf8')

  const localDrift = auditCommandIds(canonicalIds, parseRegistryYamlIds(registryYaml))
  const externalLegacyDrift = auditCommandIds(canonicalIds, parseRegistryYamlIds(externalLegacyRegistryYaml))
  const artifacts = new Map([
    [paths.pack, formatJson(buildContractPack(commands))],
    [paths.generatedInventory, formatJson(buildGeneratedInventory(commands))],
    [paths.registry, buildLocalCommandRegistryYaml(commands)],
    [paths.commandIdSchema, formatJson(buildCommandIdSchema(commands))],
    [paths.commandResultSchema, formatJson(buildCommandResultSchema())],
    [paths.evidence, buildEvidence({ commands, localDrift, externalLegacyDrift, inventoryPath: paths.inventory, registryPath: paths.registry, externalLegacyRegistryPath: paths.externalLegacyRegistry })],
  ])
  return { commands, drift: localDrift, localDrift, externalLegacyDrift, paths, artifacts }
}

export async function writeExpectedArtifacts(expected) {
  for (const [filePath, contents] of expected.artifacts) {
    await writeArtifact(filePath, contents)
  }
}

export async function checkExpectedArtifacts(expected) {
  const stale = []
  for (const [filePath, expectedContents] of expected.artifacts) {
    let current
    try {
      current = await readFile(filePath, 'utf8')
    } catch (error) {
      stale.push({ filePath, reason: error.code === 'ENOENT' ? 'missing' : error.message })
      continue
    }
    if (current !== expectedContents) stale.push({ filePath, reason: 'stale' })
  }
  return stale
}

// Backwards-compatible helper for tests/importers: writes artifacts and returns audit.
export async function generateAndAudit(options = {}) {
  const expected = await buildExpectedArtifacts(options)
  await writeExpectedArtifacts(expected)
  return expected
}

function parseArgs(argv) {
  const flags = new Set(argv)
  if (flags.has('--help')) return { help: true }
  if (flags.has('--write') && flags.has('--check')) {
    throw new Error('choose only one output mode: --write or --check')
  }
  return {
    mode: flags.has('--strict') ? 'strict' : 'audit',
    write: flags.has('--write'),
    check: flags.has('--check') || !flags.has('--write'),
  }
}

export async function runCli(argv = process.argv.slice(2)) {
  const args = parseArgs(argv)
  if (args.help) {
    console.log('Usage: node tools/contract-kernel/validate-command-inventory.mjs [--audit|--strict] [--check|--write]')
    console.log('  --check   compare generated artifacts/evidence against checked-in files; no writes (default)')
    console.log('  --write   regenerate generated artifacts/evidence')
    console.log('  --audit   report registry drift but exit 0 if artifacts are fresh')
    console.log('  --strict  exit 1 when artifacts are stale or registry drift exists')
    return 0
  }

  const expected = await buildExpectedArtifacts()
  const { commands, drift, paths } = expected
  console.log(`Parsed ${commands.length} canonical commands from ${path.relative(REPO_ROOT, paths.inventory)}`)

  if (args.write) {
    await writeExpectedArtifacts(expected)
    for (const filePath of expected.artifacts.keys()) console.log(`Wrote ${path.relative(REPO_ROOT, filePath)}`)
  } else {
    const stale = await checkExpectedArtifacts(expected)
    if (stale.length > 0) {
      for (const entry of stale) console.error(`Stale command contract artifact: ${path.relative(REPO_ROOT, entry.filePath)} (${entry.reason})`)
      return 1
    }
    console.log('Command contract artifacts are up to date.')
  }

  console.log(`Drift: ${drift.missingInRegistry.length} missing canonical ids, ${drift.extraInRegistry.length} extra registry ids`)

  if (args.mode === 'strict' && drift.hasDrift) {
    console.error('Command inventory drift found. See evidence report for details.')
    return 1
  }
  return 0
}

if (import.meta.url === `file://${process.argv[1]}`) {
  runCli().then((code) => {
    process.exitCode = code
  }).catch((error) => {
    console.error(error.stack || error.message)
    process.exitCode = 1
  })
}
