import { describe, expect, it } from 'vitest'
import * as ui from './ui'

const rawPrimitiveImportPatterns = [
  /^@radix-ui\//,
  /^@headlessui\//,
  /^@mui\//,
  /^antd$/,
  /^antd\//,
  /^react-aria-components$/,
  /^react-aria$/,
  /^class-variance-authority$/,
  /^clsx$/,
  /^tailwind-merge$/,
  /^lucide-react$/,
] as const

type ImportViolation = {
  file: string
  importPath: string
}

const sourceModules = import.meta.glob(['./**/*.{ts,tsx}', '../clients/leumitdb/**/*.{ts,tsx}'], {
  eager: true,
  import: 'default',
  query: '?raw',
}) as Record<string, string>

function findImportSpecifiers(source: string): string[] {
  return Array.from(
    source.matchAll(/\bimport(?:\s+type)?(?:[\s\S]*?\sfrom\s*)?['"]([^'"]+)['"]/g),
    (match) => match[1],
  )
}

function isRawPrimitiveImport(importPath: string): boolean {
  return rawPrimitiveImportPatterns.some((pattern) => pattern.test(importPath))
}

function findRawPrimitiveImports(files: Record<string, string>): ImportViolation[] {
  return Object.entries(files).flatMap(([file, source]) => {
    if (file.endsWith('.test.ts') || file.endsWith('.test.tsx')) {
      return []
    }
    if (file.startsWith('./ui/') || file.startsWith('./icons/')) {
      return []
    }

    return findImportSpecifiers(source)
      .filter(isRawPrimitiveImport)
      .map((importPath) => ({
        file,
        importPath,
      }))
  })
}

describe('shell UI primitive import boundary', () => {
  it('exposes the approved UI primitive import barrel', () => {
    expect(ui).toMatchObject({
      Button: expect.any(Function),
      Dialog: expect.any(Function),
      IconButton: expect.any(Function),
      Toolbar: expect.any(Function),
      Input: expect.any(Function),
      Select: expect.any(Function),
      Checkbox: expect.any(Function),
      Switch: expect.any(Function),
      Tabs: expect.any(Function),
      Progress: expect.any(Function),
      Table: expect.any(Function),
      Tree: expect.any(Function),
      SplitPane: expect.any(Function),
      Tooltip: expect.any(Function),
      Separator: expect.any(Function),
    })
  })

  it('allows shell and contribution code to import app UI primitives', () => {
    const imports = findImportSpecifiers("import { Button } from './ui'\nimport type { TreeNode } from './ui'\n")

    expect(imports).toEqual(['./ui', './ui'])
    expect(imports.some(isRawPrimitiveImport)).toBe(false)
  })

  it('detects raw external primitive package imports', () => {
    const imports = findImportSpecifiers(
      "import { Root } from '@radix-ui/react-tabs'\nimport { clsx } from 'clsx'\n",
    )

    expect(imports.filter(isRawPrimitiveImport)).toEqual(['@radix-ui/react-tabs', 'clsx'])
  })

  it('keeps shell and contribution source behind app UI primitive wrappers', () => {
    expect(Object.keys(sourceModules).length).toBeGreaterThan(0)

    expect(findRawPrimitiveImports(sourceModules)).toEqual([])
  })
})
