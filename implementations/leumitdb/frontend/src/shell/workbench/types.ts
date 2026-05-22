import type { ReactNode } from 'react'

export type WorkbenchCommandSource =
  | 'activityBar'
  | 'contextMenu'
  | 'currentUserMenu'
  | 'editorArea'
  | 'explorerPane'
  | 'panel'
  | 'topBar'

export type WorkbenchNavigationTarget = {
  activityId: string
  nodeId?: string
}

export type WorkbenchSecondarySelection = {
  id: string
  kind: string
  payload?: unknown
}

export type WorkbenchEditorSurfaceVariant = {
  id: string
  label: ReactNode
  surfaceIds?: string[]
}

export type WorkbenchEditorSurfaceSet = {
  activeSurfaceId?: string
  activeVariantId?: string
  id: string
  surfaces?: unknown[]
  variants?: WorkbenchEditorSurfaceVariant[]
}


export type WorkbenchUserManagementConfig = {
  canManageUsers: boolean
  content: ReactNode
  description?: ReactNode
  icon?: ReactNode
  label?: string
  title?: ReactNode
}

export type WorkbenchSelection = {
  activity?: WorkbenchActivity
  activityId: string
  node?: WorkbenchTreeNode
  nodeId?: string
  secondarySelection?: WorkbenchSecondarySelection | null
}

export type WorkbenchCommandContext = {
  command: WorkbenchCommand
  selection: WorkbenchSelection
}

export type WorkbenchEditorContext = {
  activity: WorkbenchActivity
  activeSurfaceId?: string
  dispatchCommand: (command: WorkbenchCommand, sourceRegion?: WorkbenchCommandSource) => Promise<void> | void
  onSecondarySelect?: (selection: WorkbenchSecondarySelection | null) => void
  selection: WorkbenchSelection
  surfaceSet?: WorkbenchEditorSurfaceSet
}

export type WorkbenchCommandTone = 'default' | 'danger' | 'primary' | 'secondary'

export type WorkbenchCommand = {
  disabled?: boolean
  disabledReason?: string
  icon?: ReactNode
  id: string
  label: string
  onExecute?: (context: WorkbenchCommandContext) => Promise<void> | void
  run?: (context: WorkbenchCommandContext) => Promise<void> | void
  sourceRegion?: WorkbenchCommandSource
  title?: string
  tone?: WorkbenchCommandTone
}

export type WorkbenchCurrentUserMenuAction = WorkbenchCommand & {
  navigationTarget?: WorkbenchNavigationTarget
}

export type WorkbenchPanelTab = {
  badge?: ReactNode
  content?: ReactNode
  disabledReason?: string
  id: string
  label: string
  render?: (selection: WorkbenchSelection) => ReactNode
}

export type WorkbenchTreeNode = {
  children?: WorkbenchTreeNode[]
  commands?: WorkbenchCommand[] | ((selection: WorkbenchSelection) => WorkbenchCommand[])
  defaultExpanded?: boolean
  description?: ReactNode
  disabled?: boolean
  disabledReason?: string
  icon?: ReactNode
  id: string
  label: string
  subtitle?: ReactNode
  panelTabs?: WorkbenchPanelTab[] | ((selection: WorkbenchSelection) => WorkbenchPanelTab[])
  renderEditor?: (context: WorkbenchEditorContext) => ReactNode
  surfaceSet?: WorkbenchEditorSurfaceSet | ((selection: WorkbenchSelection) => WorkbenchEditorSurfaceSet | undefined)
}

export type WorkbenchActivity = {
  commands?: WorkbenchCommand[] | ((selection: WorkbenchSelection) => WorkbenchCommand[])
  currentUserMenuActions?: WorkbenchCurrentUserMenuAction[]
  defaultNodeId?: string
  icon?: ReactNode
  id: string
  label: string
  nodes?: WorkbenchTreeNode[]
  panelTabs?: WorkbenchPanelTab[] | ((selection: WorkbenchSelection) => WorkbenchPanelTab[])
  renderEditor?: (context: WorkbenchEditorContext) => ReactNode
  secondarySideBar?: ReactNode
  surfaceSet?: WorkbenchEditorSurfaceSet | ((selection: WorkbenchSelection) => WorkbenchEditorSurfaceSet | undefined)
  title?: string
  treeLabel?: string
  treeNodes?: WorkbenchTreeNode[]
  visible?: boolean
}

export type ContextMenuState = {
  commands: WorkbenchCommand[]
  selection: WorkbenchSelection
  sourceElement?: HTMLElement | null
  x: number
  y: number
}
