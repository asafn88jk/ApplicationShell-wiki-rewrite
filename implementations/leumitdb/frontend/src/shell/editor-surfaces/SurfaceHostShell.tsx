import type { ReactNode } from 'react'
import { Button, Toolbar } from '../ui'
import type {
  EditorSurfaceAction,
  EditorSurfaceCommand,
  EditorSurfaceDefinition,
  EditorSurfaceId,
} from './types'

type SurfaceHostShellProps = {
  children: ReactNode
  definition: EditorSurfaceDefinition
  extraActions?: EditorSurfaceAction[]
  onCommand?: (command: EditorSurfaceCommand) => void
}

export function SurfaceHostShell({ children, definition, extraActions = [], onCommand }: SurfaceHostShellProps) {
  const actions = [...(definition.actions ?? []), ...extraActions]

  return (
    <section className="editorSurface" data-surface-id={definition.id} data-testid="editor-surface">
      <header className="editorSurface__header">
        <div className="editorSurface__titleBlock">
          <h2>{definition.title ?? definition.id}</h2>
          {definition.description ? <p>{definition.description}</p> : null}
        </div>
        {definition.isDirty ? <span className="editorSurface__dirty">Unsaved</span> : null}
        {actions.length > 0 ? (
          <Toolbar aria-label={`${definition.id} commands`} density="compact">
            {actions.map((action) => (
              <Button
                commandId={action.id}
                data-testid="shell.command.button"
                density="compact"
                disabled={action.disabled}
                key={action.id}
                onClick={() => dispatchAction(definition.id, action, onCommand)}
                size="sm"
                title={action.disabledReason}
                variant={action.variant ?? 'secondary'}
              >
                {action.label}
              </Button>
            ))}
          </Toolbar>
        ) : null}
      </header>
      <div className="editorSurface__body">{renderBody(definition, children)}</div>
    </section>
  )
}

export function UnsupportedSurfaceState({
  children,
  message,
}: {
  children?: ReactNode
  message: ReactNode
}) {
  return (
    <div className="editorSurfaceUnsupported">
      <div className="editorSurfaceUnsupported__message" role="alert">
        <strong>Unsupported editor surface</strong>
        <span>{message}</span>
      </div>
      {children ? <div className="editorSurfaceUnsupported__previous">{children}</div> : null}
    </div>
  )
}

function dispatchAction(
  surfaceId: EditorSurfaceId,
  action: EditorSurfaceAction,
  onCommand?: (command: EditorSurfaceCommand) => void,
) {
  onCommand?.({
    commandId: action.id,
    payload: action.payload,
    surfaceId,
  })
}

function renderBody(definition: EditorSurfaceDefinition, children: ReactNode) {
  switch (definition.status) {
    case 'loading':
      return <div className="editorSurface__state">Loading editor surface...</div>
    case 'empty':
      return <div className="editorSurface__state">No editor surface content.</div>
    case 'error':
      return <div className="editorSurface__state editorSurface__state--error">{definition.error ?? 'Editor surface failed.'}</div>
    default:
      return children
  }
}
