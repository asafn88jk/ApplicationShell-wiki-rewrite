#!/usr/bin/env node
import { spawnSync } from 'node:child_process'
import process from 'node:process'

const commands = [
  ['node', ['tools/contract-kernel/validate-command-inventory.mjs', '--strict', '--check']],
  ['node', ['contracts/frontend-api/scripts/generate-frontend-contracts.mjs', '--check']],
]

for (const [bin, args] of commands) {
  const result = spawnSync(bin, args, { stdio: 'inherit' })
  if (result.status !== 0) process.exit(result.status ?? 1)
}
console.log('Generated contract artifacts are up to date.')
