import type {
  EditorCompletionProvider,
  EditorCompletionResult,
  EditorDiagnostic,
  EditorDiagnosticsProvider,
  EditorHoverProvider,
  EditorLanguageId,
  EditorLanguageProfile,
} from './types'

const emptyCompletionOptions = Object.freeze([]) as readonly []
const emptyDiagnostics = Object.freeze([]) as readonly EditorDiagnostic[]

export const noopCompletionProvider: EditorCompletionProvider = (context): EditorCompletionResult => ({
  from: context.cursorOffset,
  options: emptyCompletionOptions,
})

export const noopDiagnosticsProvider: EditorDiagnosticsProvider = () => emptyDiagnostics

export const noopHoverProvider: EditorHoverProvider = () => null

export function createNoopLanguageProfile(languageId: EditorLanguageId): EditorLanguageProfile {
  return {
    baseExtensions: [],
    displayName: languageId,
    id: 'noop',
    languageId,
  }
}
