import type { ReactNode } from 'react'
import type {
  WorkbenchActivity,
  WorkbenchCommand,
  WorkbenchCommandSource,
  WorkbenchEditorSurfaceSet,
  WorkbenchSecondarySelection,
  WorkbenchSelection,
} from '../workbench/types'

type EditorAreaProps = {
  activeSurfaceId?: string
  activity?: WorkbenchActivity
  children?: ReactNode
  dispatchCommand?: (command: WorkbenchCommand, sourceRegion?: WorkbenchCommandSource) => Promise<void> | void
  onSecondarySelect?: (selection: WorkbenchSecondarySelection | null) => void
  selection?: WorkbenchSelection
  surfaceSet?: WorkbenchEditorSurfaceSet
}

export function EditorArea({
  activeSurfaceId,
  activity,
  children,
  dispatchCommand,
  onSecondarySelect,
  selection,
  surfaceSet,
}: EditorAreaProps) {
  let content: ReactNode = children

  if (!content && activity && selection && dispatchCommand) {
    const editorContext = { activeSurfaceId, activity, dispatchCommand, onSecondarySelect, selection, surfaceSet }
    content = selection.node?.renderEditor
      ? selection.node.renderEditor(editorContext)
      : activity.renderEditor?.(editorContext) ?? null
  }

  return (
    <section className="shell-editorArea" data-testid="shell.editorArea" aria-label="Editor">
      {content ?? <div className="shell-emptyState shell-editorPlaceholder">Select an explorer item to open an editor.</div>}
    </section>
  )
}
