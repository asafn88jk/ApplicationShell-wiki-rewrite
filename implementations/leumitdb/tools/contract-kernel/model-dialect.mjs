#!/usr/bin/env node
import { readFile, readdir } from 'node:fs/promises'
import path from 'node:path'
import process from 'node:process'
import { fileURLToPath } from 'node:url'

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url))
const REPO_ROOT = path.resolve(SCRIPT_DIR, '../..')
const ALLOWED_DIALECT_KEYS = new Set(['forbiddenProperties', 'requiresWhen', 'uniqueBy', 'noNameCollisionWithin'])

export function validateModelDialectObject(value, pointer = '$') {
  const findings = []
  visit(value, pointer, findings)
  return findings
}

function visit(value, pointer, findings) {
  if (Array.isArray(value)) {
    value.forEach((item, index) => visit(item, `${pointer}[${index}]`, findings))
    return
  }
  if (!value || typeof value !== 'object') return
  for (const [key, child] of Object.entries(value)) {
    if (key.startsWith('x-model-') && !ALLOWED_DIALECT_KEYS.has(key.slice('x-model-'.length))) {
      findings.push({ pointer: `${pointer}.${key}`, message: `Unknown model dialect keyword ${key}.` })
    }
    visit(child, `${pointer}.${key}`, findings)
  }
}

async function collectJsonFiles(dir, out = []) {
  let entries
  try { entries = await readdir(dir, { withFileTypes: true }) } catch { return out }
  for (const entry of entries) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) await collectJsonFiles(full, out)
    else if (entry.isFile() && entry.name.endsWith('.json')) out.push(full)
  }
  return out
}

async function main() {
  const files = await collectJsonFiles(path.join(REPO_ROOT, 'contracts'))
  const findings = []
  for (const file of files) {
    const value = JSON.parse(await readFile(file, 'utf8'))
    for (const finding of validateModelDialectObject(value)) findings.push(`${path.relative(REPO_ROOT, file)} ${finding.pointer}: ${finding.message}`)
  }
  if (findings.length > 0) {
    console.error(`Model dialect validation failed: ${findings.length} finding(s).`)
    for (const finding of findings) console.error(`- ${finding}`)
    process.exit(1)
  }
  console.log(`Model dialect validation passed (${files.length} JSON file(s) scanned).`)
}

if (process.argv[1] === fileURLToPath(import.meta.url)) await main()
