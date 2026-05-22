import assert from 'node:assert/strict'
import { mkdir, mkdtemp, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import path from 'node:path'
import test from 'node:test'

import { validateContractPacks } from './validate-contract-packs.mjs'

async function withFixture(files, run) {
  const root = await mkdtemp(path.join(tmpdir(), 'leumitdb-contract-packs-'))
  try {
    await Promise.all(
      Object.entries(files).map(async ([filePath, contents]) => {
        const absolute = path.join(root, filePath)
        await mkdir(path.dirname(absolute), { recursive: true })
        await writeFile(absolute, contents)
      }),
    )

    return await run(root)
  } finally {
    await rm(root, { force: true, recursive: true })
  }
}

function contractPack(overrides = {}) {
  return JSON.stringify(
    {
      id: 'frontend-api',
      kind: 'api',
      status: 'draft',
      ownerLane: 'platform',
      sourceFiles: ['contracts/frontend-api/source/frontend-api.contract.ts'],
      generatedTargets: ['frontend/src/generated/frontend-api/client.ts'],
      guardrails: ['generated-targets-only'],
      evidenceFile: 'docs/reports/contracts/frontend-api-evidence.md',
      ...overrides,
    },
    null,
    2,
  )
}

test('accepts a complete contract pack whose source and evidence files exist', async () => {
  await withFixture(
    {
      'contracts/frontend-api/contract-pack.json': contractPack(),
      'contracts/frontend-api/source/frontend-api.contract.ts': 'export const contract = {}\n',
      'docs/reports/contracts/frontend-api-evidence.md': '# Evidence\n',
    },
    async (root) => {
      const result = await validateContractPacks({ rootDir: root })

      assert.equal(result.passed, true)
      assert.equal(result.packCount, 1)
      assert.deepEqual(result.findings, [])
    },
  )
})

test('rejects contract packs that omit required fields', async () => {
  await withFixture(
    {
      'contracts/frontend-api/contract-pack.json': JSON.stringify({
        id: 'frontend-api',
        kind: 'api',
        status: 'draft',
        ownerLane: 'platform',
        sourceFiles: [],
        generatedTargets: [],
        guardrails: [],
      }),
    },
    async (root) => {
      const result = await validateContractPacks({ rootDir: root })

      assert.equal(result.passed, false)
      assert.equal(result.findings.some((finding) => finding.field === 'evidenceFile'), true)
    },
  )
})

test('rejects source files and evidence files that do not exist relative to the repo root', async () => {
  await withFixture(
    {
      'contracts/frontend-api/contract-pack.json': contractPack({
        sourceFiles: ['contracts/frontend-api/source/missing.contract.ts'],
        evidenceFile: 'docs/reports/contracts/missing-evidence.md',
      }),
    },
    async (root) => {
      const result = await validateContractPacks({ rootDir: root })

      assert.equal(result.passed, false)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'missing-file').length, 2)
    },
  )
})

test('rejects generated target paths outside approved generated directories', async () => {
  await withFixture(
    {
      'contracts/frontend-api/contract-pack.json': contractPack({
        generatedTargets: [
          'frontend/src/generated/frontend-api/client.ts',
          'frontend/src/clients/leumitdb/api/client.ts',
          'backend/src/main/generated/java/com/example/Dto.java',
          'backend/src/test/generated/java/com/example/DtoTest.java',
          'docs/generated/contracts/frontend-api.md',
        ],
      }),
      'contracts/frontend-api/source/frontend-api.contract.ts': 'export const contract = {}\n',
      'docs/reports/contracts/frontend-api-evidence.md': '# Evidence\n',
    },
    async (root) => {
      const result = await validateContractPacks({ rootDir: root })

      assert.equal(result.passed, false)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'invalid-generated-target').length, 1)
      assert.match(result.findings[0].message, /frontend\/src\/generated\//)
    },
  )
})

test('rejects first-level contract directories without contract-pack manifests', async () => {
  await withFixture(
    {
      'contracts/orphan/schema.json': '{}\n',
    },
    async (root) => {
      const result = await validateContractPacks({ rootDir: root })

      assert.equal(result.passed, false)
      assert.equal(result.findings.some((finding) => finding.ruleId === 'missing-contract-pack'), true)
    },
  )
})

test('rejects an empty contracts directory with no packs', async () => {
  await withFixture(
    {
      'contracts/.keep': '\n',
    },
    async (root) => {
      const result = await validateContractPacks({ rootDir: root })

      assert.equal(result.passed, false)
      assert.equal(result.findings.some((finding) => finding.ruleId === 'no-contract-packs-found'), true)
    },
  )
})

test('validates valid and invalid examples for json-schema contract packs', async () => {
  await withFixture(
    {
      'contracts/thing/contract-pack.json': contractPack({
        id: 'contracts.thing',
        kind: 'json-schema-contract-pack',
        sourceFiles: ['contracts/thing/schemas/thing.schema.json', 'contracts/thing/examples/valid/ok.json', 'contracts/thing/examples/invalid/bad.json'],
        generatedTargets: [],
        evidenceFile: 'docs/reports/contracts/thing-evidence.md',
      }),
      'contracts/thing/schemas/thing.schema.json': JSON.stringify({
        $schema: 'https://json-schema.org/draft/2020-12/schema',
        type: 'object',
        additionalProperties: false,
        required: ['name'],
        properties: { name: { type: 'string', minLength: 1 } },
      }),
      'contracts/thing/examples/valid/ok.json': JSON.stringify({ name: 'ok' }),
      'contracts/thing/examples/invalid/bad.json': JSON.stringify({ name: 'ok', extra: true }),
      'docs/reports/contracts/thing-evidence.md': '# Evidence\n',
    },
    async (root) => {
      const result = await validateContractPacks({ rootDir: root })

      assert.equal(result.passed, true)
    },
  )
})
