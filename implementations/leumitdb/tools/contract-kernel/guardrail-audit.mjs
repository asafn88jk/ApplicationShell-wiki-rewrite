#!/usr/bin/env node
import { readFile, readdir } from 'node:fs/promises'
import path from 'node:path'
import process from 'node:process'
import { fileURLToPath } from 'node:url'

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url))
const REPO_ROOT = path.resolve(SCRIPT_DIR, '../..')

const GUARD_KEYWORDS = ['node ', 'pnpm ', 'mvn ', 'semgrep', 'dependency-cruiser', 'ArchUnit', 'shell policy', 'static guard', 'validate', 'check', 'fails']

export async function auditGuardrails({ rootDir = REPO_ROOT } = {}) {
  const root = path.resolve(rootDir)
  const dirs = (await readdir(path.join(root, 'contracts'), { withFileTypes: true })).filter((entry) => entry.isDirectory()).map((entry) => entry.name).sort()
  const findings = []
  const packs = []
  for (const dir of dirs) {
    const repoPath = `contracts/${dir}/contract-pack.json`
    const pack = JSON.parse(await readFile(path.join(root, repoPath), 'utf8'))
    const guardrails = Array.isArray(pack.guardrails) ? pack.guardrails : []
    const effective = guardrails.filter((guardrail) => GUARD_KEYWORDS.some((keyword) => guardrail.includes(keyword)))
    packs.push({ id: pack.id, guardrailCount: guardrails.length, effectiveGuardrailCount: effective.length })
    if (guardrails.length === 0) findings.push({ filePath: repoPath, ruleId: 'missing-guardrails', message: `${pack.id} declares no guardrails.` })
    if (effective.length === 0) findings.push({ filePath: repoPath, ruleId: 'no-machine-guardrail', message: `${pack.id} declares no machine-checkable guardrail text.` })
  }
  return { passed: findings.length === 0, findings, packs }
}

async function main() {
  const json = process.argv.includes('--json')
  const result = await auditGuardrails()
  if (json) console.log(JSON.stringify(result, null, 2))
  else if (result.passed) console.log(`Contract guardrail audit passed (${result.packs.length} pack(s) scanned).`)
  else {
    console.error(`Contract guardrail audit failed: ${result.findings.length} finding(s).`)
    for (const finding of result.findings) console.error(`${finding.filePath} ${finding.ruleId}: ${finding.message}`)
  }
  process.exitCode = result.passed ? 0 : 1
}

if (process.argv[1] === fileURLToPath(import.meta.url)) await main()
