#!/usr/bin/env node
import { collectPackInventory, renderDashboard } from './pack-inventory.mjs'
import { mkdir, readFile, writeFile } from 'node:fs/promises'
import path from 'node:path'
import process from 'node:process'
import { fileURLToPath } from 'node:url'

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url))
const REPO_ROOT = path.resolve(SCRIPT_DIR, '../..')
const outputPath = path.join(REPO_ROOT, 'docs/reports/contracts/contract-implementation-dashboard.md')
const check = process.argv.includes('--check')
const inventory = await collectPackInventory()
const expected = renderDashboard(inventory)

if (check) {
  const current = await readFile(outputPath, 'utf8')
  if (current !== expected) {
    console.error('Contract implementation dashboard is stale. Run pnpm run contracts:docs:generate.')
    process.exit(1)
  }
  console.log('Contract implementation dashboard is up to date.')
} else {
  await mkdir(path.dirname(outputPath), { recursive: true })
  await writeFile(outputPath, expected)
  console.log('Generated docs/reports/contracts/contract-implementation-dashboard.md')
}
