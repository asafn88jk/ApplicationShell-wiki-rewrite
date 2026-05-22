import assert from 'node:assert/strict'
import { mkdir, mkdtemp, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import path from 'node:path'
import test from 'node:test'

import { auditGuardrails } from './guardrail-audit.mjs'

async function withFixture(files, run) {
  const root = await mkdtemp(path.join(tmpdir(), 'leumitdb-guardrail-audit-'))
  try {
    for (const [filePath, contents] of Object.entries(files)) {
      const absolute = path.join(root, filePath)
      await mkdir(path.dirname(absolute), { recursive: true })
      await writeFile(absolute, contents)
    }
    return await run(root)
  } finally {
    await rm(root, { force: true, recursive: true })
  }
}

function pack(guardrails) {
  return JSON.stringify({ id: 'contracts.example', guardrails })
}

test('guardrail audit fails packs with no machine-checkable guardrail text', async () => {
  await withFixture({
    'contracts/a/contract-pack.json': pack(['document only']),
    'contracts/b/contract-pack.json': pack(['node tools/check.mjs']),
  }, async (rootDir) => {
    const result = await auditGuardrails({ rootDir })
    assert.equal(result.passed, false)
    assert.equal(result.findings.some((finding) => finding.ruleId === 'no-machine-guardrail'), true)
  })
})
