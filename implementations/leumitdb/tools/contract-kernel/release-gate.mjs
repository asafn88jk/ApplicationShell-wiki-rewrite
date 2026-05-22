#!/usr/bin/env node
import process from 'node:process'
import { collectPackInventory } from './pack-inventory.mjs'

export async function evaluateReleaseGate(options = {}) {
  const inventory = await collectPackInventory(options)
  const findings = []
  for (const pack of inventory.packs) {
    if (pack.status === 'NOT_DONE') findings.push({ id: pack.id, ruleId: 'pack-not-done', message: pack.statusReason })
  }
  for (const surface of inventory.parentPlanNotDone) findings.push({ id: surface, ruleId: 'parent-surface-not-done', message: 'Parent meta-orchestrator surface is not implemented as a DONE repo-local contract pack.' })
  return { passed: findings.length === 0, findings, summary: inventory.summary }
}

async function main() {
  const json = process.argv.includes('--json')
  const allowNotDone = process.argv.includes('--allow-not-done')
  const result = await evaluateReleaseGate()
  if (json) console.log(JSON.stringify(result, null, 2))
  else if (result.passed) console.log('Contract release gate passed.')
  else {
    console.error(`Contract release gate failed: ${result.findings.length} NOT_DONE item(s).`)
    for (const finding of result.findings) console.error(`${finding.ruleId} ${finding.id}: ${finding.message}`)
  }
  process.exitCode = result.passed || allowNotDone ? 0 : 1
}

if (process.argv[1] === new URL(import.meta.url).pathname) await main()
