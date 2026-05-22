#!/usr/bin/env node
import { readFileSync, readdirSync, statSync } from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url))
const REPO_ROOT = path.resolve(SCRIPT_DIR, '../..')

const GUARDED_FRONTEND_INVOCATION_SOURCES = new Set([
  'commandMenu',
  'editorContextMenu',
  'editorToolbar',
  'graphContextMenu',
  'graphToolbar',
  'treeContextMenu',
])

function readJsonIfExists(file, fallback) {
  if (!statExists(file)) return fallback
  return JSON.parse(readFileSync(file, 'utf8'))
}

function walk(dir, predicate, out = []) {
  if (!statExists(dir)) return out
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) walk(full, predicate, out)
    else if (entry.isFile() && predicate(full)) out.push(full)
  }
  return out
}

function statExists(file) {
  try { statSync(file); return true } catch { return false }
}

function read(repoRoot, rel) {
  return readFileSync(path.join(repoRoot, rel), 'utf8')
}

export function parseFrontendCanonicalIds(text) {
  return [...text.matchAll(/['"](commands\.ibmi\.[^'"]+)['"]\s*:/g)].map((match) => match[1])
}

export function parseInventoryCanonicalIds(text) {
  return [...text.matchAll(/`(commands\.ibmi\.[^`]+)`/g)].map((match) => match[1])
}

export function parseInventoryCommandRows(text) {
  const rows = []
  for (const match of text.matchAll(/^\| `(commands\.ibmi\.[^`]+)` \| ([^|]+) \| ([^|]+) \| ([^|]+) \|/gm)) {
    rows.push({
      id: match[1],
      commandClass: match[2].trim().replaceAll('`', ''),
      target: match[3].trim().replaceAll('`', ''),
      invocationSources: [...match[4].matchAll(/`([^`]+)`/g)].map((source) => source[1]),
    })
  }
  return rows
}

function validateFrontendReachability({ frontendCanonicalIds, inventoryRows, repoRoot }) {
  const failures = []
  const frontendCanonicalIdSet = new Set(frontendCanonicalIds)
  const manifestPath = path.join(repoRoot, 'contracts/commands/frontend-reachability-exceptions.json')
  const manifest = readJsonIfExists(manifestPath, { exceptions: [] })
  const exceptions = Array.isArray(manifest.exceptions) ? manifest.exceptions : []
  const exceptionById = new Map()

  if (!Array.isArray(manifest.exceptions)) {
    failures.push('Frontend command reachability exception manifest must contain an exceptions array.')
  }

  for (const exception of exceptions) {
    const commandId = exception?.commandId
    if (typeof commandId !== 'string' || !commandId.startsWith('commands.ibmi.')) {
      failures.push(`Frontend command reachability exception has invalid commandId: ${String(commandId)}`)
      continue
    }
    if (exceptionById.has(commandId)) {
      failures.push(`Frontend command reachability exception is declared more than once: ${commandId}`)
    }
    exceptionById.set(commandId, exception)
    if (!Array.isArray(exception.sources) || exception.sources.length === 0) {
      failures.push(`Frontend command reachability exception must list sources: ${commandId}`)
    }
    if (typeof exception.reason !== 'string' || exception.reason.trim().length < 8) {
      failures.push(`Frontend command reachability exception must explain why the command is not reachable: ${commandId}`)
    }
    if (typeof exception.disabledReason !== 'string' || exception.disabledReason.trim().length < 8) {
      failures.push(`Frontend command reachability exception must provide the disabled reason users should see: ${commandId}`)
    }
  }

  const inventoryRowsById = new Map(inventoryRows.map((row) => [row.id, row]))
  for (const [commandId, exception] of exceptionById) {
    const row = inventoryRowsById.get(commandId)
    if (!row) {
      failures.push(`Frontend command reachability exception is stale; command is absent from inventory: ${commandId}`)
      continue
    }
    const guardedSources = row.invocationSources.filter((source) => GUARDED_FRONTEND_INVOCATION_SOURCES.has(source))
    const exceptionSources = Array.isArray(exception.sources) ? exception.sources : []
    for (const source of exceptionSources) {
      if (!GUARDED_FRONTEND_INVOCATION_SOURCES.has(source)) {
        failures.push(`Frontend command reachability exception uses an unguarded/unknown source ${source}: ${commandId}`)
      }
      if (!guardedSources.includes(source)) {
        failures.push(`Frontend command reachability exception source is not declared by inventory (${source}): ${commandId}`)
      }
    }
    if (frontendCanonicalIdSet.has(commandId)) {
      failures.push(`Frontend command reachability exception is stale; command is now registered in the frontend: ${commandId}`)
    }
  }

  for (const row of inventoryRows) {
    const guardedSources = row.invocationSources.filter((source) => GUARDED_FRONTEND_INVOCATION_SOURCES.has(source))
    if (guardedSources.length === 0) continue
    if (frontendCanonicalIdSet.has(row.id)) continue
    const exception = exceptionById.get(row.id)
    if (!exception) {
      failures.push(`Frontend command with guarded invocation source is neither registered nor explicitly disabled: ${row.id} (${guardedSources.join(', ')})`)
      continue
    }
    const exceptionSources = new Set(Array.isArray(exception.sources) ? exception.sources : [])
    for (const source of guardedSources) {
      if (!exceptionSources.has(source)) {
        failures.push(`Frontend command reachability exception does not cover source ${source}: ${row.id}`)
      }
    }
  }

  return failures
}

export function parseBackendRegistryIds(text) {
  return parseQuotedRegistryIds(text)
}

export function parseBackendCanonicalRegistryIds(text) {
  const ids = parseRegistrySetIds(text, 'CANONICAL_COMMAND_IDS')
  return ids.length > 0 ? ids : parseBackendRegistryIds(text)
}

function parseRegistrySetIds(text, setName) {
  const match = text.match(new RegExp(`${setName}[\\s\\S]*?(?:List|Set)\\.of\\s*\\(([\\s\\S]*?)\\)\\s*\\)?\\s*;`))
  if (!match) return []
  return parseQuotedRegistryIds(match[1])
}

function parseQuotedRegistryIds(text) {
  return [...text.matchAll(/"([^"]+)"/g)].map((match) => match[1]).filter((id) => /^[a-zA-Z0-9_.:-]+$/.test(id))
}

export function parseHandlerIdsFromJava(text, file = 'unknown') {
  const ids = []
  if (!text.includes('LeumitDbCommandHandler') && !text.includes('SemanticApplyCommandHandler')) return ids
  for (const match of text.matchAll(/commandId\s*\(\s*\)\s*\{\s*return\s+"([^"]+)"\s*;/g)) {
    ids.push({ id: match[1], file, kind: 'handler' })
  }
  for (const match of text.matchAll(/super\("(commands\.ibmi\.[^"]+)"/g)) {
    ids.push({ id: match[1], file, kind: 'handler' })
  }
  return ids
}

export function parseExplicitRejectorIdsFromJava(text, file = 'unknown') {
  const ids = []
  let pendingRejectorLines = 0
  for (const line of text.split(/\r?\n/)) {
    if (/extends\s+ExplicitlyRejected\b/.test(line)) pendingRejectorLines = 4
    if (pendingRejectorLines <= 0) continue
    const match = line.match(/super\("(commands\.ibmi\.[^"]+)"/)
    if (match) {
      ids.push({ id: match[1], file })
      pendingRejectorLines = 0
      continue
    }
    pendingRejectorLines -= 1
  }
  return ids
}

function parseHandlerIds(repoRoot) {
  const files = walk(path.join(repoRoot, 'backend/src/main/java'), (full) => full.endsWith('.java'))
  const ids = []
  for (const file of files) {
    const text = readFileSync(file, 'utf8')
    const rel = path.relative(repoRoot, file).replaceAll(path.sep, '/')
    ids.push(...parseHandlerIdsFromJava(text, rel))
  }
  return ids
}

function parseExplicitRejectorIds(repoRoot) {
  const files = walk(path.join(repoRoot, 'backend/src/main/java'), (full) => full.endsWith('.java'))
  const ids = []
  for (const file of files) {
    const text = readFileSync(file, 'utf8')
    const rel = path.relative(repoRoot, file).replaceAll(path.sep, '/')
    ids.push(...parseExplicitRejectorIdsFromJava(text, rel))
  }
  return ids
}

export function analyzeCommandHandlerCoverage(repoRoot = REPO_ROOT, options = {}) {
  const frontendCanonicalIds = [...new Set(parseFrontendCanonicalIds(read(repoRoot, 'frontend/src/clients/leumitdb/app/commandRuntime.ts')))].sort()
  const inventoryPath = options.inventoryPath ?? path.resolve(repoRoot, '../../ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md')
  const inventoryText = readFileSync(inventoryPath, 'utf8')
  const inventoryRows = parseInventoryCommandRows(inventoryText)
  const inventoryCanonicalIds = [...new Set(parseInventoryCanonicalIds(inventoryText))].sort()
  const inventoryCanonicalIdSet = new Set(inventoryCanonicalIds)
  const registryText = read(repoRoot, 'backend/src/main/java/com/leumitdb/commands/CommandContractRegistry.java')
  const backendCanonicalRegistryIds = new Set(parseBackendCanonicalRegistryIds(registryText))
  const backendRegistryIds = new Set(parseBackendRegistryIds(registryText))
  const handlers = parseHandlerIds(repoRoot)
  const handlerIds = new Set(handlers.map((handler) => handler.id))
  const explicitRejectors = parseExplicitRejectorIds(repoRoot)
  const explicitRejectorIds = new Set(explicitRejectors.map((rejector) => rejector.id))
  const failures = []

  failures.push(...validateFrontendReachability({ frontendCanonicalIds, inventoryRows, repoRoot }))

  for (const id of frontendCanonicalIds) {
    if (!inventoryCanonicalIdSet.has(id)) {
      failures.push(`Frontend canonical command is absent from command inventory: ${id}`)
    }
  }

  for (const id of inventoryCanonicalIds) {
    if (!backendCanonicalRegistryIds.has(id)) {
      failures.push(`Canonical command is absent from backend registry: ${id}`)
    }
    if (!handlerIds.has(id)) {
      failures.push(`Canonical command has no backend handler: ${id}`)
    }
  }

  for (const handler of handlers) {
    if (!backendRegistryIds.has(handler.id)) {
      failures.push(`Backend command handler id is absent from CommandContractRegistry: ${handler.id} (${handler.file})`)
    }
  }

  for (const rejector of explicitRejectors) {
    if (!backendRegistryIds.has(rejector.id)) {
      failures.push(`Explicit canonical rejector id is absent from CommandContractRegistry: ${rejector.id} (${rejector.file})`)
    }
    if (!inventoryCanonicalIdSet.has(rejector.id)) {
      failures.push(`Explicit canonical rejector id is absent from command inventory: ${rejector.id} (${rejector.file})`)
    }
  }

  const handlerLocationsById = new Map()
  for (const handler of handlers) {
    const existing = handlerLocationsById.get(handler.id) ?? []
    existing.push(handler.file)
    handlerLocationsById.set(handler.id, existing)
  }
  for (const [id, files] of [...handlerLocationsById.entries()].sort(([a], [b]) => a.localeCompare(b))) {
    if (files.length > 1) {
      failures.push(`Backend command handler id is declared more than once: ${id} (${files.join(', ')})`)
    }
  }

  for (const duplicate of findDuplicates(explicitRejectors.map((rejector) => rejector.id))) {
    failures.push(`Explicit canonical rejector id is declared more than once: ${duplicate}`)
  }

  if (explicitRejectors.length === 0) {
    failures.push('No explicit canonical rejectors were found; incomplete canonical commands must extend ExplicitlyRejected and be counted.')
  }

  return {
    backendRegistryCount: backendRegistryIds.size,
    canonicalCount: inventoryCanonicalIds.length,
    explicitRejectorCount: explicitRejectorIds.size,
    frontendReachabilityExceptionCount: readJsonIfExists(path.join(repoRoot, 'contracts/commands/frontend-reachability-exceptions.json'), { exceptions: [] }).exceptions?.length ?? 0,
    explicitRejectorIds: [...explicitRejectorIds].sort(),
    failures,
    frontendCanonicalCount: frontendCanonicalIds.length,
    handlerCount: handlers.length,
  }
}

function findDuplicates(values) {
  const seen = new Set()
  const duplicates = new Set()
  for (const value of values) {
    if (seen.has(value)) duplicates.add(value)
    seen.add(value)
  }
  return [...duplicates].sort()
}

function main() {
  const result = analyzeCommandHandlerCoverage()
  if (result.failures.length > 0) {
    console.error('Command handler coverage failed:')
    for (const failure of result.failures) console.error(`- ${failure}`)
    process.exit(1)
  }

  console.log(`Command handler coverage passed (${result.canonicalCount} canonical ids, ${result.frontendCanonicalCount} frontend-exposed, ${result.handlerCount} backend handlers, ${result.explicitRejectorCount} explicit canonical rejectors, ${result.frontendReachabilityExceptionCount} frontend reachability exceptions).`)
}

const invokedPath = process.argv[1] ? path.resolve(process.argv[1]) : ''
if (invokedPath === fileURLToPath(import.meta.url)) main()
