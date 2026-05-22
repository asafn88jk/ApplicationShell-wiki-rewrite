import type {
  EditorSurfaceDefinition,
  EditorSurfaceHostDefinition,
  EditorSurfaceKind,
  EditorSurfaceRegistry,
} from './types'

export function createEditorSurfaceRegistry(): EditorSurfaceRegistry {
  const hosts = new Map<EditorSurfaceKind, EditorSurfaceHostDefinition>()
  const surfaces = new Map<string, EditorSurfaceDefinition>()

  return {
    getHost: (kind) => hosts.get(kind),
    getSurface: (id) => surfaces.get(id),
    registerHost: (definition) => {
      hosts.set(definition.kind, definition as EditorSurfaceHostDefinition)
    },
    registerSurface: (definition) => {
      surfaces.set(definition.id, definition)
    },
  }
}
