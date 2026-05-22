import { describe, expect, it } from 'vitest'

const productSources = import.meta.glob('../clients/leumitdb/app/**/*.{ts,tsx}', {
  eager: true,
  import: 'default',
  query: '?raw',
}) as Record<string, string>

describe('operation dialog architecture boundary', () => {
  it('keeps operation modal infrastructure out of LeumitDB product-local code', () => {
    const violations = Object.entries(productSources)
      .filter(([file]) => !file.endsWith('.test.ts') && !file.endsWith('.test.tsx'))
      .filter(([, source]) => /function\s+ConnectionOperationDialog|connectionOperationDialog__/.test(source))
      .map(([file]) => file)

    expect(violations).toEqual([])
  })
})
