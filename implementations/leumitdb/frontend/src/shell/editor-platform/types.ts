import type { Extension } from '@codemirror/state'

export type EditorLanguageId = string

export type EditorLanguageProviderContext = {
  cursorOffset: number
  document: string
  documentVersion?: number
  languageId: EditorLanguageId
}

export type EditorCompletionItem = {
  apply?: string
  detail?: string
  info?: string
  label: string
  source?: string
  type?: string
}

export type EditorCompletionResult = {
  from: number
  options: readonly EditorCompletionItem[]
}

export type EditorCompletionProvider = (
  context: EditorLanguageProviderContext,
) => EditorCompletionResult | Promise<EditorCompletionResult>

export type EditorDiagnosticSeverity = 'error' | 'warning' | 'info'

export type EditorDiagnostic = {
  code?: string
  from: number
  message: string
  severity: EditorDiagnosticSeverity
  source?: string
  to: number
}

export type EditorDiagnosticsProvider = (
  context: EditorLanguageProviderContext,
) => readonly EditorDiagnostic[] | Promise<readonly EditorDiagnostic[]>

export type EditorHover = {
  contents: string
  from: number
  to: number
}

export type EditorHoverProvider = (
  context: EditorLanguageProviderContext,
) => EditorHover | null | Promise<EditorHover | null>

export type EditorLanguageProfileContext = EditorLanguageProviderContext

export type EditorLanguageProfile = {
  baseExtensions?: Extension[] | ((context: EditorLanguageProfileContext) => Extension[])
  completionProvider?: EditorCompletionProvider
  diagnosticsProvider?: EditorDiagnosticsProvider
  displayName: string
  hoverProvider?: EditorHoverProvider
  id: string
  languageId: EditorLanguageId
}

export type EditorLanguageResolution = {
  completionProvider: EditorCompletionProvider
  diagnosticsProvider: EditorDiagnosticsProvider
  getExtensions: (context: EditorLanguageProfileContext) => Extension[]
  hoverProvider: EditorHoverProvider
  profile: EditorLanguageProfile
}

export type EditorLanguageRegistry = {
  getProfile: (languageId: EditorLanguageId) => EditorLanguageProfile | undefined
  registerCompletionProvider: (languageId: EditorLanguageId, provider: EditorCompletionProvider) => void
  registerDiagnosticsProvider: (languageId: EditorLanguageId, provider: EditorDiagnosticsProvider) => void
  registerHoverProvider: (languageId: EditorLanguageId, provider: EditorHoverProvider) => void
  registerProfile: (profile: EditorLanguageProfile) => void
  resolveLanguage: (languageId: EditorLanguageId) => EditorLanguageResolution
}
