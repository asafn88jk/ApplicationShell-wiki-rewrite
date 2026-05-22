import {
  createNoopLanguageProfile,
  noopCompletionProvider,
  noopDiagnosticsProvider,
  noopHoverProvider,
} from './noopProviders'
import type {
  EditorCompletionProvider,
  EditorDiagnosticsProvider,
  EditorHoverProvider,
  EditorLanguageId,
  EditorLanguageProfile,
  EditorLanguageProfileContext,
  EditorLanguageRegistry,
  EditorLanguageResolution,
} from './types'

function languageKey(languageId: EditorLanguageId): string {
  return languageId.trim().toLowerCase()
}

function resolveExtensions(profile: EditorLanguageProfile, context: EditorLanguageProfileContext) {
  if (!profile.baseExtensions) {
    return []
  }

  if (typeof profile.baseExtensions === 'function') {
    return profile.baseExtensions(context)
  }

  return profile.baseExtensions
}

export function createEditorLanguageRegistry(initialProfiles: readonly EditorLanguageProfile[] = []): EditorLanguageRegistry {
  const profiles = new Map<string, EditorLanguageProfile>()
  const completionProviders = new Map<string, EditorCompletionProvider>()
  const diagnosticsProviders = new Map<string, EditorDiagnosticsProvider>()
  const hoverProviders = new Map<string, EditorHoverProvider>()

  const registry: EditorLanguageRegistry = {
    getProfile: (languageId) => profiles.get(languageKey(languageId)),
    registerCompletionProvider: (languageId, provider) => {
      completionProviders.set(languageKey(languageId), provider)
    },
    registerDiagnosticsProvider: (languageId, provider) => {
      diagnosticsProviders.set(languageKey(languageId), provider)
    },
    registerHoverProvider: (languageId, provider) => {
      hoverProviders.set(languageKey(languageId), provider)
    },
    registerProfile: (profile) => {
      profiles.set(languageKey(profile.languageId), profile)
    },
    resolveLanguage: (languageId): EditorLanguageResolution => {
      const key = languageKey(languageId)
      const profile = profiles.get(key) ?? createNoopLanguageProfile(languageId)

      return {
        completionProvider: completionProviders.get(key) ?? profile.completionProvider ?? noopCompletionProvider,
        diagnosticsProvider: diagnosticsProviders.get(key) ?? profile.diagnosticsProvider ?? noopDiagnosticsProvider,
        getExtensions: (context) => resolveExtensions(profile, context),
        hoverProvider: hoverProviders.get(key) ?? profile.hoverProvider ?? noopHoverProvider,
        profile,
      }
    },
  }

  initialProfiles.forEach((profile) => registry.registerProfile(profile))

  return registry
}
