#!/usr/bin/env node
import { spawnSync } from 'node:child_process'
import process from 'node:process'

const commands = [
  ['node', ['tools/contract-kernel/validate-contract-packs.mjs']],
  ['node', ['tools/contract-kernel/validate-command-inventory.mjs', '--strict', '--check']],
  ['node', ['tools/contract-kernel/validate-command-handler-coverage.mjs']],
  ['node', ['tools/contract-kernel/validate-frontend-api-adapter-exceptions.mjs']],
  ['node', ['tools/contract-kernel/guardrail-audit.mjs']],
]

for (const [bin, args] of commands) {
  const result = spawnSync(bin, args, { stdio: 'inherit' })
  if (result.status !== 0) process.exit(result.status ?? 1)
}
console.log('Contract Kernel validation passed.')
