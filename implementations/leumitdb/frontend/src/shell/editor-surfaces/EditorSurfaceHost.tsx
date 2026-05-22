import type {
  EditorSurfaceChange,
  EditorSurfaceCommand,
  EditorSurfaceId,
  EditorSurfaceRegistry,
  EditorSurfaceSecondarySelection,
} from './types'
import { UnsupportedSurfaceState } from './SurfaceHostShell'

type EditorSurfaceHostProps = {
  onChange?: (change: EditorSurfaceChange) => void
  onCommand?: (command: EditorSurfaceCommand) => void
  onSecondarySelect?: (selection: EditorSurfaceSecondarySelection | null) => void
  previousValidSurfaceId?: EditorSurfaceId
  registry: EditorSurfaceRegistry
  surfaceId: EditorSurfaceId
}

export function EditorSurfaceHost({
  onChange,
  onCommand,
  onSecondarySelect,
  previousValidSurfaceId,
  registry,
  surfaceId,
}: EditorSurfaceHostProps) {
  const definition = registry.getSurface(surfaceId)
  const host = definition ? registry.getHost(definition.kind) : undefined

  if (!definition || !host) {
    return (
      <UnsupportedSurfaceState message={`Variant "${surfaceId}" is not registered.`}>
        {previousValidSurfaceId ? (
          <PreviousValidSurface
            onCommand={onCommand}
            onChange={onChange}
            onSecondarySelect={onSecondarySelect}
            registry={registry}
            surfaceId={previousValidSurfaceId}
          />
        ) : null}
      </UnsupportedSurfaceState>
    )
  }

  const Host = host.component

  return <Host definition={definition} onChange={onChange} onCommand={onCommand} onSecondarySelect={onSecondarySelect} />
}

function PreviousValidSurface({
  onChange,
  onCommand,
  onSecondarySelect,
  registry,
  surfaceId,
}: Omit<EditorSurfaceHostProps, 'previousValidSurfaceId'>) {
  const definition = registry.getSurface(surfaceId)
  const host = definition ? registry.getHost(definition.kind) : undefined

  if (!definition || !host) {
    return null
  }

  const Host = host.component

  return <Host definition={definition} onChange={onChange} onCommand={onCommand} onSecondarySelect={onSecondarySelect} />
}
