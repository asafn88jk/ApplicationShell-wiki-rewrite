import assert from 'node:assert/strict'
import { mkdir, mkdtemp, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import path from 'node:path'
import test from 'node:test'

import { evaluateReleaseGate } from './release-gate.mjs'

async function withFixture(files, run) {
  const root = await mkdtemp(path.join(tmpdir(), 'leumitdb-release-gate-'))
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

test('release gate reports NOT_DONE packs from repo-local contract packs', async () => {
  await withFixture({
    'contracts/a/contract-pack.json': JSON.stringify({
      id: 'contracts.a', kind: 'x', status: 'draft', ownerLane: 'x',
      sourceFiles: [], generatedTargets: [], guardrails: ['node x'], evidenceFile: 'docs/reports/contracts/a.md',
    }),
    'docs/reports/contracts/a.md': '# Evidence\n',
  }, async (rootDir) => {
    const result = await evaluateReleaseGate({ rootDir })
    assert.equal(result.passed, false)
    assert.equal(result.findings.some((finding) => finding.ruleId === 'pack-not-done'), true)
    assert.equal(result.findings.some((finding) => finding.ruleId === 'parent-surface-not-done'), false)
  })
})


test('release gate passes when every repo-local pack is DONE', async () => {
  await withFixture({
    'contracts/a/contract-pack.json': JSON.stringify({
      id: 'contracts.a', kind: 'x', status: 'implemented-existing', ownerLane: 'x',
      sourceFiles: ['contracts/a/source.txt'], generatedTargets: [], guardrails: ['node x'], evidenceFile: 'docs/reports/contracts/a.md',
    }),
    'contracts/a/source.txt': 'source',
    'docs/reports/contracts/a.md': '# Evidence\n',
  }, async (rootDir) => {
    const result = await evaluateReleaseGate({ rootDir })
    assert.equal(result.passed, true)
    assert.equal(result.findings.length, 0)
  })
})
