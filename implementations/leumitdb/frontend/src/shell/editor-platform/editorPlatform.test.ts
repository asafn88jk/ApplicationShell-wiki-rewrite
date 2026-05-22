import { describe, expect, it } from 'vitest'
import { createEditorLanguageRegistry } from './registry'
import { noopCompletionProvider, noopDiagnosticsProvider, noopHoverProvider } from './noopProviders'

const baseContext = {
  cursorOffset: 0,
  document: 'select * from customers',
  languageId: 'java',
}

describe('editor language platform registry', () => {
  it('resolves missing language profiles to deterministic no-op providers', async () => {
    const registry = createEditorLanguageRegistry()

    const resolved = registry.resolveLanguage('java')

    expect(resolved.profile.id).toBe('noop')
    expect(resolved.profile.languageId).toBe('java')
    expect(resolved.profile.displayName).toBe('java')
    expect(await resolved.completionProvider(baseContext)).toEqual({ from: 0, options: [] })
    expect(await resolved.diagnosticsProvider(baseContext)).toEqual([])
    expect(await resolved.hoverProvider(baseContext)).toBeNull()
  })

  it('uses registered providers and keeps omitted providers as no-ops', async () => {
    const registry = createEditorLanguageRegistry()
    registry.registerProfile({ id: 'text-java', languageId: 'java', displayName: 'Java' })
    registry.registerCompletionProvider('java', async (context) => ({
      from: context.cursorOffset,
      options: [{ apply: 'System.out.println()', label: 'println', type: 'function' }],
    }))

    const resolved = registry.resolveLanguage('java')

    expect(resolved.profile.displayName).toBe('Java')
    expect(await resolved.completionProvider({ ...baseContext, cursorOffset: 7 })).toEqual({
      from: 7,
      options: [{ apply: 'System.out.println()', label: 'println', type: 'function' }],
    })
    expect(resolved.diagnosticsProvider).toBe(noopDiagnosticsProvider)
    expect(resolved.hoverProvider).toBe(noopHoverProvider)
  })

  it('exposes reusable deterministic no-op providers', async () => {
    expect(await noopCompletionProvider(baseContext)).toEqual({ from: 0, options: [] })
    expect(await noopDiagnosticsProvider(baseContext)).toEqual([])
    expect(await noopHoverProvider(baseContext)).toBeNull()
  })
})
