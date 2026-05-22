import assert from 'node:assert/strict'
import { mkdir, mkdtemp, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import path from 'node:path'
import test from 'node:test'

import { collectPackInventory, renderDashboard } from './pack-inventory.mjs'

async function withFixture(files, run) {
  const root = await mkdtemp(path.join(tmpdir(), 'leumitdb-pack-inventory-'))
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

function pack(dir, status) {
  return JSON.stringify({
    id: `contracts.example.${dir}`,
    kind: 'example-pack',
    status,
    ownerLane: 'test',
    sourceFiles: [`contracts/${dir}/source.txt`],
    generatedTargets: [],
    guardrails: ['node tools/example-check.mjs'],
    evidenceFile: `docs/reports/contracts/${dir}.md`,
  })
}

test('inventory marks implemented packs DONE and non-implemented packs NOT_DONE', async () => {
  await withFixture({
    'contracts/done/contract-pack.json': pack('done', 'implemented-existing'),
    'contracts/done/source.txt': 'source',
    'contracts/notdone/contract-pack.json': pack('notdone', 'draft'),
    'contracts/notdone/source.txt': 'source',
    'docs/reports/contracts/done.md': '# Evidence\n',
    'docs/reports/contracts/notdone.md': '# Evidence\n',
  }, async (rootDir) => {
    const inventory = await collectPackInventory({ rootDir })
    assert.equal(inventory.summary.DONE, 1)
    assert.equal(inventory.summary.NOT_DONE, 1)
    assert.match(renderDashboard(inventory), /No hardcoded parent-plan surfaces remain/)
  })
})
