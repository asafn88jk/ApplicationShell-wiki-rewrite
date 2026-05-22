import type { ComponentType, ReactNode } from 'react'

export type EditorSurfaceKind = 'form-details' | 'table' | 'code' | 'graph' | (string & {})
export type EditorSurfaceId = string

export type EditorSurfaceStatus = 'ready' | 'loading' | 'empty' | 'error'

export type EditorSurfaceCommand = {
  commandId: string
  payload?: unknown
  surfaceId: EditorSurfaceId
}

export type EditorSurfaceChange = {
  kind: string
  surfaceId: EditorSurfaceId
  value?: unknown
}

export type EditorSurfaceSecondarySelection = {
  id: string
  kind: string
  payload?: unknown
}

export type EditorSurfaceAction = {
  disabled?: boolean
  disabledReason?: string
  id: string
  label: ReactNode
  payload?: unknown
  variant?: 'default' | 'primary' | 'secondary' | 'ghost' | 'destructive' | 'outline' | 'muted'
}

export type EditorSurfaceDefinition<TModel = unknown> = {
  actions?: EditorSurfaceAction[]
  description?: ReactNode
  error?: ReactNode
  id: EditorSurfaceId
  isDirty?: boolean
  isReadOnly?: boolean
  kind: EditorSurfaceKind
  model: TModel
  status?: EditorSurfaceStatus
  title?: ReactNode
}

export type EditorSurfaceHostComponentProps<TModel = unknown> = {
  definition: EditorSurfaceDefinition<TModel>
  onChange?: (change: EditorSurfaceChange) => void
  onCommand?: (command: EditorSurfaceCommand) => void
  onSecondarySelect?: (selection: EditorSurfaceSecondarySelection | null) => void
}

export type EditorSurfaceHostComponent<TModel = unknown> = ComponentType<EditorSurfaceHostComponentProps<TModel>>

export type EditorSurfaceHostDefinition<TModel = unknown> = {
  component: EditorSurfaceHostComponent<TModel>
  kind: EditorSurfaceKind
}

export type EditorSurfaceRegistry = {
  getHost: (kind: EditorSurfaceKind) => EditorSurfaceHostDefinition | undefined
  getSurface: (id: EditorSurfaceId) => EditorSurfaceDefinition | undefined
  registerHost: <TModel = unknown>(definition: EditorSurfaceHostDefinition<TModel>) => void
  registerSurface: (definition: EditorSurfaceDefinition) => void
}

export type FormSurfaceField = {
  autoComplete?: string
  booleanLabel?: ReactNode
  description?: ReactNode
  errors?: ReactNode[]
  id: string
  label: ReactNode
  placeholder?: string
  readOnly?: boolean
  required?: boolean
  renderField?: (props: {
    field: FormSurfaceField
    onChange?: (value: unknown) => void
    value: unknown
  }) => ReactNode
  trailingAction?: EditorSurfaceAction
  type?: 'text' | 'number' | 'boolean' | 'password'
}

export type FormSurfaceSection = {
  fieldIds: string[]
  id: string
  title: ReactNode
}

export type FormSurfaceFact = {
  id: string
  label: ReactNode
  monospace?: boolean
  value: ReactNode
}

export type FormSurfaceModel = {
  data: Record<string, unknown>
  facts?: FormSurfaceFact[]
  fields: FormSurfaceField[]
  hints?: ReactNode[]
  sections?: FormSurfaceSection[]
}

export type TableSurfaceColumn<TRow extends Record<string, unknown> = Record<string, unknown>> = {
  accessorKey?: keyof TRow & string
  header: ReactNode
  id: string
  renderCell?: (props: { row: TRow; value: unknown }) => ReactNode
  valuePath?: keyof TRow & string
}

export type TableSurfaceSelectionMode = 'none' | 'single-row' | 'multi-row' | 'cell'

export type TableSurfaceSort = {
  columnId: string
  direction: 'ascending' | 'descending'
}

export type TableSurfaceFilter = {
  columnId?: string
  id: string
  value: unknown
}

export type TableSurfaceContextMenu<TRow extends Record<string, unknown> = Record<string, unknown>> = {
  commands: EditorSurfaceAction[] | ((row: TRow) => EditorSurfaceAction[])
}

export type TableSurfaceModel<TRow extends Record<string, unknown> = Record<string, unknown>> = {
  actions?: EditorSurfaceAction[]
  columns: Array<TableSurfaceColumn<TRow>>
  contextMenu?: TableSurfaceContextMenu<TRow>
  emptyState?: ReactNode
  filters?: TableSurfaceFilter[]
  filterSlot?: ReactNode
  getRowId?: (row: TRow, index: number) => string
  rows: TRow[]
  selectedCell?: { columnId: string; rowId: string }
  selectedRowIds?: string[]
  selectionMode?: TableSurfaceSelectionMode
  sort?: TableSurfaceSort[]
}

export type CodeLanguageContribution = {
  id: string
  label: string
  renderStatus?: (props: { document: string; languageId: string }) => ReactNode
}

export type CodeSurfaceModel = {
  document: string
  languageId: string
  languages?: CodeLanguageContribution[]
  placeholder?: string
}

export type GraphSurfaceNode = {
  id: string
  label?: ReactNode
  payload?: unknown
  [key: string]: unknown
}

export type GraphSurfaceEdge = {
  id: string
  label?: ReactNode
  source: string
  target: string
  payload?: unknown
  [key: string]: unknown
}

export type GraphSurfaceAdapter = {
  renderCanvas: (props: {
    edges: GraphSurfaceEdge[]
    nodes: GraphSurfaceNode[]
    onSelect: (selection: EditorSurfaceSecondarySelection | null) => void
  }) => ReactNode
}

export type GraphSurfaceModel = {
  adapter?: GraphSurfaceAdapter
  commandPayload?: Record<string, unknown>
  edges: GraphSurfaceEdge[]
  nodes: GraphSurfaceNode[]
}
