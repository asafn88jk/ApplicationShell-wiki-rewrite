import { describe, expect, it } from 'vitest'

const generatedLeumitdbRoot = 'frontend/src/generated/contracts/leumitdb/'
const manualApiRoot = 'frontend/src/clients/leumitdb/api/'

const futureGeneratedTargets = [
  'frontend/src/generated/contracts/leumitdb/frontend-api/index.ts',
  'frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts',
  'frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts',
  'frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts',
  'frontend/src/generated/contracts/leumitdb/users/index.ts',
  'frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts',
  'frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts',
] as const

const manualAdapterExamples = [
  'frontend/src/clients/leumitdb/api/auth.ts',
  'frontend/src/clients/leumitdb/api/connectionProfiles.ts',
  'frontend/src/clients/leumitdb/api/users.ts',
] as const

describe('frontend generated/manual API client boundary', () => {
  it('keeps future generated LeumitDB targets under the generated contracts root', () => {
    expect(futureGeneratedTargets).not.toHaveLength(0)

    for (const target of futureGeneratedTargets) {
      expect(target).toMatch(/^frontend\/src\/generated\/contracts\/leumitdb\/[^/]+\/[^/]+\.ts$/)
      expect(target.startsWith(generatedLeumitdbRoot)).toBe(true)
      expect(target.startsWith(manualApiRoot)).toBe(false)
    }
  })

  it('keeps handwritten API adapters outside generated roots', () => {
    expect(manualAdapterExamples).not.toHaveLength(0)

    for (const adapter of manualAdapterExamples) {
      expect(adapter.startsWith(manualApiRoot)).toBe(true)
      expect(adapter.startsWith('frontend/src/generated/')).toBe(false)
    }
  })
})
