import assert from 'node:assert/strict'
import { mkdir, mkdtemp, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import path from 'node:path'
import test from 'node:test'

import { validateFrontendApiAdapterExceptions } from './validate-frontend-api-adapter-exceptions.mjs'

async function withFixture(files, run) {
  const root = await mkdtemp(path.join(tmpdir(), 'leumitdb-frontend-api-adapter-exceptions-'))
  try {
    await Promise.all(Object.entries(files).map(async ([filePath, contents]) => {
      const absolute = path.join(root, filePath)
      await mkdir(path.dirname(absolute), { recursive: true })
      await writeFile(absolute, contents)
    }))
    return await run(root)
  } finally {
    await rm(root, { force: true, recursive: true })
  }
}

const sourceContract = `
export interface CurrentUserView { id: string }
export interface CreateConnectionProfileRequest { name: string }
export interface MetadataSetInputView { id: string }
`

function manifest(exceptions) {
  return JSON.stringify({
    version: 1,
    policy: 'remaining frontend API DTO shadows must be listed until migrated to generated contracts',
    scanRoots: ['frontend/src/clients/leumitdb/api'],
    exceptions,
  }, null, 2)
}

test('accepts adapter DTO shadows only when every detected shadow is documented in the manifest', async () => {
  await withFixture({
    'contracts/frontend-api/source/frontend-api.contract.ts': sourceContract,
    'contracts/frontend-api/adapter-exception-manifest.json': manifest([
      {
        file: 'frontend/src/clients/leumitdb/api/auth.ts',
        symbol: 'BackendCurrentUserView',
        shadows: ['CurrentUserView'],
        reason: 'legacy adapter response shape pending DTO migration',
        removeWhen: 'auth adapter imports generated CurrentUserView',
      },
      {
        file: 'frontend/src/clients/leumitdb/api/connectionProfiles.ts',
        symbol: 'CreateConnectionProfileInput',
        shadows: ['CreateConnectionProfileRequest'],
        reason: 'legacy adapter command input pending DTO migration',
        removeWhen: 'connection profile adapter imports generated CreateConnectionProfileRequest',
      },
    ]),
    'frontend/src/clients/leumitdb/api/auth.ts': 'export type BackendCurrentUserView = { id: string }\n',
    'frontend/src/clients/leumitdb/api/connectionProfiles.ts': 'export type CreateConnectionProfileInput = { name: string }\n',
  }, async (root) => {
    const result = await validateFrontendApiAdapterExceptions({ rootDir: root })

    assert.equal(result.passed, true)
    assert.deepEqual(result.findings, [])
  })
})

test('rejects undocumented frontend API adapter DTO shadows', async () => {
  await withFixture({
    'contracts/frontend-api/source/frontend-api.contract.ts': sourceContract,
    'contracts/frontend-api/adapter-exception-manifest.json': manifest([]),
    'frontend/src/clients/leumitdb/api/metadataCatalog.ts': 'type BackendMetadataSetInputView = { id: string }\n',
  }, async (root) => {
    const result = await validateFrontendApiAdapterExceptions({ rootDir: root })

    assert.equal(result.passed, false)
    assert.equal(result.findings.some((finding) => finding.ruleId === 'undocumented-adapter-dto-shadow'), true)
    assert.match(result.findings[0].message, /BackendMetadataSetInputView/)
  })
})

test('rejects stale manifest exceptions that no longer point at an existing shadow declaration', async () => {
  await withFixture({
    'contracts/frontend-api/source/frontend-api.contract.ts': sourceContract,
    'contracts/frontend-api/adapter-exception-manifest.json': manifest([
      {
        file: 'frontend/src/clients/leumitdb/api/auth.ts',
        symbol: 'BackendCurrentUserView',
        shadows: ['CurrentUserView'],
        reason: 'legacy adapter response shape pending DTO migration',
        removeWhen: 'auth adapter imports generated CurrentUserView',
      },
    ]),
    'frontend/src/clients/leumitdb/api/auth.ts': 'export type CurrentUserAlias = { id: string }\n',
  }, async (root) => {
    const result = await validateFrontendApiAdapterExceptions({ rootDir: root })

    assert.equal(result.passed, false)
    assert.equal(result.findings.some((finding) => finding.ruleId === 'stale-adapter-exception'), true)
  })
})

test('rejects manifest exceptions that reference unknown source contract symbols', async () => {
  await withFixture({
    'contracts/frontend-api/source/frontend-api.contract.ts': sourceContract,
    'contracts/frontend-api/adapter-exception-manifest.json': manifest([
      {
        file: 'frontend/src/clients/leumitdb/api/auth.ts',
        symbol: 'BackendCurrentUserView',
        shadows: ['MissingContractView'],
        reason: 'legacy adapter response shape pending DTO migration',
        removeWhen: 'auth adapter imports generated CurrentUserView',
      },
    ]),
    'frontend/src/clients/leumitdb/api/auth.ts': 'export type BackendCurrentUserView = { id: string }\n',
  }, async (root) => {
    const result = await validateFrontendApiAdapterExceptions({ rootDir: root })

    assert.equal(result.passed, false)
    assert.equal(result.findings.some((finding) => finding.ruleId === 'unknown-shadow-contract-symbol'), true)
  })
})
