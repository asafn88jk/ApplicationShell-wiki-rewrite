import type {
  CodeSurfaceModel,
  EditorSurfaceAction,
  EditorSurfaceDefinition,
  FormSurfaceModel,
  GraphSurfaceEdge,
  GraphSurfaceModel,
  GraphSurfaceNode,
  TableSurfaceColumn,
  TableSurfaceModel,
} from '../../../../shell/public-api'
import type { TreeNode } from '../../../../shell/public-api'

export const VIRTUAL_DATABASES_ACTIVITY_ID = 'virtualDatabases.activity'
export const VIRTUAL_DATABASES_EXPLORER_ID = 'virtualDatabases.explorer'

export const VIRTUAL_DATABASE_EDITOR_VARIANTS = {
  l1Object: [
    { id: 'l1Object.fieldsTable', kind: 'table', label: 'Fields' },
    { id: 'l1Object.previewSql', kind: 'code', label: 'Preview SQL' },
  ],
  l2Object: [
    { id: 'l2Object.fieldsTable', kind: 'table', label: 'Fields' },
    { id: 'l2Object.graph', kind: 'graph', label: 'Graph' },
    { id: 'l2Object.sql', kind: 'code', label: 'SQL' },
    { id: 'l2Object.preview', kind: 'table', label: 'Preview' },
  ],
  l3SavedQuery: [
    { id: 'l3SavedQuery.sql', kind: 'code', label: 'SQL' },
    { id: 'l3SavedQuery.preview', kind: 'table', label: 'Preview' },
  ],
  vdbSchemaNamespace: [
    { id: 'vdbSchemaNamespace.objectsTable', kind: 'table', label: 'Objects' },
    { id: 'vdbSchemaNamespace.fieldsTable', kind: 'table', label: 'Fields' },
    { id: 'vdbSchemaNamespace.graph', kind: 'graph', label: 'Graph' },
  ],
  virtualDatabase: [{ id: 'virtualDatabase.form', kind: 'form-details', label: 'Overview' }],
} as const

export type VirtualDatabaseSelection =
  | { kind: 'empty' }
  | { kind: 'virtualDatabase'; virtualDatabaseId: string }
  | { kind: 'l1Object'; l1ObjectId: string; virtualDatabaseId: string }
  | { kind: 'vdbSchemaNamespace'; namespaceId: string; virtualDatabaseId: string }
  | { kind: 'l2Object'; l2ObjectId: string; namespaceId: string; virtualDatabaseId: string }
  | { kind: 'l3SavedQuery'; l3SavedQueryId: string; namespaceId: string; virtualDatabaseId: string }

export type VirtualDatabaseEditorVariantId =
  (typeof VIRTUAL_DATABASE_EDITOR_VARIANTS)[keyof typeof VIRTUAL_DATABASE_EDITOR_VARIANTS][number]['id']

export type VirtualDatabaseCompileStatus = 'draft' | 'compiled' | 'failed'
export type VirtualDatabasePublishStatus = 'unpublished' | 'published' | 'failed'
export type VirtualDatabaseVisibility = 'private' | 'public'
export type VirtualDatabaseLayer = 'L2' | 'L3'

export type VirtualDatabase = {
  avaticaUrl?: string
  compileStatus: VirtualDatabaseCompileStatus
  description?: string
  id: string
  l1ObjectIds: string[]
  name: string
  ownerUserId: string
  ownerUsername?: string
  publishStatus: VirtualDatabasePublishStatus
  schemaNamespaceIds: string[]
  visibility: VirtualDatabaseVisibility
}

export type L1FieldMapping = {
  enumRangeStatus: 'ready' | 'discovered' | 'disabled' | 'error'
  exposedField: string
  ibmiNotation?: string
  id: string
  included: boolean
  keyTuple?: string
  nullable: boolean
  sourceColumn: string
  sqlType: string
  transform: string
}

export type L1Object = {
  blockingIssues?: VirtualDatabaseBlockingIssue[]
  displayName: string
  fields: L1FieldMapping[]
  id: string
  previewSql: string
  sourceSqlName: string
  virtualDatabaseId: string
}

export type VdbSchemaNamespace = {
  id: string
  name: string
  virtualDatabaseId: string
}

export type L2ObjectField = {
  expression: string
  ibmiNotation?: string
  id: string
  included: boolean
  inputField?: string
  inputObject?: string
  nullable: boolean
  outputField: string
  sqlType: string
}

export type L2Object = {
  blockingIssues?: VirtualDatabaseBlockingIssue[]
  fields: L2ObjectField[]
  id: string
  inputNames: string[]
  kind: 'table' | 'view'
  name: string
  namespaceId: string
  sql?: string
}

export type L3SavedQuery = {
  blockingIssues?: VirtualDatabaseBlockingIssue[]
  id: string
  inputNames: string[]
  name: string
  namespaceId: string
  outputFieldCount: number
  sql: string
}

export type PreviewResult = {
  columns?: string[]
  errorMessage?: string
  returnedRowCount?: number
  rowCap: 200
  rows?: Array<Record<string, unknown>>
  ranAt?: string
  sqlSummary?: string
  status: 'empty' | 'error' | 'success'
  targetId: string
}

export type FieldRangeResult = {
  distinctCount: number
  fieldName: string
  id: string
  lastRunAt?: string
  max?: string
  min?: string
  sampleValues: string[]
  scannedRows: number
  sqlType: string
}

export type FieldRangeDiscovery = {
  errorMessage?: string
  fields?: FieldRangeResult[]
  profileName?: string
  scannedRowLimit: number
  status: 'empty' | 'error' | 'success'
  targetId: string
}

export type VirtualDatabaseBlockingIssue = {
  id: string
  message: string
  severity: 'error'
  source: 'compile' | 'preview' | 'publish' | 'rangeDiscovery'
  targetId?: string
}

export type VirtualDatabaseState = {
  activeRuntimeConnectionId?: string | null
  blockingIssues?: VirtualDatabaseBlockingIssue[]
  currentUserId?: string
  fieldRanges?: FieldRangeDiscovery
  isCurrentUserAdmin?: boolean
  l1Objects: L1Object[]
  l2Objects: L2Object[]
  l3SavedQueries: L3SavedQuery[]
  previewResults?: PreviewResult
  schemaNamespaces: VdbSchemaNamespace[]
  virtualDatabases: VirtualDatabase[]
}

export type VirtualDatabaseActivityDescriptor = {
  activityId: typeof VIRTUAL_DATABASES_ACTIVITY_ID
  defaultSurfaceBindingId: 'virtualDatabase.form'
  explorerId: typeof VIRTUAL_DATABASES_EXPLORER_ID
  icon: 'database-authoring'
  label: 'Virtual Databases'
}

export type VirtualDatabaseTreeModel = {
  emptyState: {
    description: string
    title: string
  }
  header: 'Virtual Databases'
  nodes: TreeNode[]
  selectedNodeId: string | null
}

export type VdbObjectTableRow = {
  id: string
  inputNames: string
  kind: string
  layer: VirtualDatabaseLayer
  name: string
  outputFields: number
  publishedName: string
  rowMenuLabel: string
  selection: string
}

export type VdbNamespaceFieldRow = {
  id: string
  layer: VirtualDatabaseLayer
  objectName: string
  outputField: string
  source: string
  sqlType: string
}

export type PreviewTableRow = Record<string, unknown> & {
  __rowNumber: number
}

type TableSurfaceFilter = NonNullable<TableSurfaceModel['filters']>[number]

export type VirtualDatabasePanelTab = {
  blocking?: boolean
  columns: string[]
  errorMessage?: string
  id: 'panel.previewResults' | 'panel.fieldRanges' | 'panel.compileOutput' | 'panel.publishResult'
  label: string
  rows: Array<Record<string, unknown>>
  status: 'empty' | 'error' | 'success'
  statusLine: string
}

export type VirtualDatabasePanelModel = {
  tabs: VirtualDatabasePanelTab[]
}

export type VirtualDatabaseCreateDraft = {
  description: string
  displayName: string
  name: string
}

export type VirtualDatabaseBlockingToast = {
  blocking: true
  id: string
  message: string
  targetId?: string
  title: string
  tone: 'error'
}

type VirtualDatabaseModelRequest = {
  schemas: Array<{
    description?: string | null
    displayName?: string | null
    name: string
    objects: Array<{
      calciteSql?: string | null
      fields: Array<{
        expression?: string | null
        name: string
        sourceColumnId?: string | null
      }>
      modelLayer: 'L1' | 'L2' | 'L3'
      name: string
      objectKind: string
      sourceRelationId?: string | null
    }>
  }>
}

type L1FieldTableFilters = {
  included?: 'all' | 'included' | 'excluded'
  query?: string
  rangeStatus?: 'all' | L1FieldMapping['enumRangeStatus']
  type?: 'all' | 'numeric' | 'text'
}

type L1FieldTableRow = L1FieldMapping & {
  includedLabel: string
  nullableLabel: string
  rowMenuLabel: string
  selection: string
}

type L2FieldTableRow = L2ObjectField & {
  includedLabel: string
  nullableLabel: string
  rowMenuLabel: string
  selection: string
}

const l1FieldColumns: Array<TableSurfaceColumn<L1FieldTableRow>> = [
  { id: 'select', header: '', valuePath: 'selection' },
  { id: 'sourceColumn', header: 'Source column', valuePath: 'sourceColumn' },
  { id: 'exposedField', header: 'Exposed field', valuePath: 'exposedField' },
  { id: 'sqlType', header: 'SQL-visible type', valuePath: 'sqlType' },
  { id: 'ibmiNotation', header: 'IBM i notation', valuePath: 'ibmiNotation' },
  { id: 'nullable', header: 'Nullable', valuePath: 'nullableLabel' },
  { id: 'keyTuple', header: 'Key tuple', valuePath: 'keyTuple' },
  { id: 'included', header: 'Included', valuePath: 'includedLabel' },
  { id: 'transform', header: 'Transform', valuePath: 'transform' },
  { id: 'enumRangeStatus', header: 'Enum/range status', valuePath: 'enumRangeStatus' },
  { id: 'rowMenu', header: 'row menu', valuePath: 'rowMenuLabel' },
]

const namespaceObjectColumns: Array<TableSurfaceColumn<VdbObjectTableRow>> = [
  { id: 'select', header: '', valuePath: 'selection' },
  { id: 'name', header: 'Name', valuePath: 'name' },
  { id: 'layer', header: 'Layer', valuePath: 'layer' },
  { id: 'kind', header: 'Kind', valuePath: 'kind' },
  { id: 'inputNames', header: 'Inputs', valuePath: 'inputNames' },
  { id: 'outputFields', header: 'Output fields', valuePath: 'outputFields' },
  { id: 'publishedName', header: 'Published name', valuePath: 'publishedName' },
  { id: 'rowMenu', header: 'row menu', valuePath: 'rowMenuLabel' },
]

const namespaceFieldColumns: Array<TableSurfaceColumn<VdbNamespaceFieldRow>> = [
  { id: 'objectName', header: 'Object', valuePath: 'objectName' },
  { id: 'layer', header: 'Layer', valuePath: 'layer' },
  { id: 'outputField', header: 'Field', valuePath: 'outputField' },
  { id: 'source', header: 'Source', valuePath: 'source' },
  { id: 'sqlType', header: 'SQL-visible type', valuePath: 'sqlType' },
]

const l2FieldColumns: Array<TableSurfaceColumn<L2FieldTableRow>> = [
  { id: 'select', header: '', valuePath: 'selection' },
  { id: 'outputField', header: 'Output field', valuePath: 'outputField' },
  { id: 'inputObject', header: 'Input object', valuePath: 'inputObject' },
  { id: 'inputField', header: 'Input field/expression', valuePath: 'inputField' },
  { id: 'sqlType', header: 'SQL-visible type', valuePath: 'sqlType' },
  { id: 'ibmiNotation', header: 'IBM i notation', valuePath: 'ibmiNotation' },
  { id: 'nullable', header: 'Nullable', valuePath: 'nullableLabel' },
  { id: 'included', header: 'Included', valuePath: 'includedLabel' },
  { id: 'expression', header: 'Transform/expression', valuePath: 'expression' },
  { id: 'rowMenu', header: 'row menu', valuePath: 'rowMenuLabel' },
]

export function buildVirtualDatabasesActivity(): VirtualDatabaseActivityDescriptor {
  return {
    activityId: VIRTUAL_DATABASES_ACTIVITY_ID,
    defaultSurfaceBindingId: 'virtualDatabase.form',
    explorerId: VIRTUAL_DATABASES_EXPLORER_ID,
    icon: 'database-authoring',
    label: 'Virtual Databases',
  }
}

export function buildVirtualDatabaseCreateEditor({
  canCreate,
  draft,
}: {
  canCreate: boolean
  draft: VirtualDatabaseCreateDraft
}): EditorSurfaceDefinition<FormSurfaceModel> {
  return {
    actions: [
      surfaceAction(
        'commands.ibmi.vdb.create',
        'Create VDB',
        'primary',
        canCreate ? undefined : 'Virtual database name is required.',
      ),
    ],
    description: 'Create VDB workspaces for L1/L2/L3 authoring, validation, compilation, and publication.',
    id: 'virtualDatabase.create',
    kind: 'form-details',
    model: {
      data: draft,
      fields: [
        { id: 'name', label: 'Database name', required: true },
        { id: 'displayName', label: 'Display name' },
        { id: 'description', label: 'Description' },
      ],
      sections: [
        {
          fieldIds: ['name', 'displayName', 'description'],
          id: 'virtualDatabase',
          title: 'Virtual database',
        },
      ],
    },
    title: 'Virtual Databases',
  }
}

export function buildVirtualDatabaseTree(
  state: VirtualDatabaseState,
  selectedVirtualDatabaseId: string | null = findDefaultVirtualDatabase(state)?.id ?? null,
): VirtualDatabaseTreeModel {
  return {
    emptyState: {
      description: 'Create or clone a virtual database to start authoring L1, L2, and L3 layers.',
      title: 'No virtual databases',
    },
    header: 'Virtual Databases',
    nodes: [
      {
        children: visibleVirtualDatabases(state, 'mine').map((virtualDatabase) =>
          buildVirtualDatabaseNode(state, virtualDatabase, true),
        ),
        disabled: true,
        id: 'group:myVdbs',
        label: 'My VDBs',
      },
      {
        children: visibleVirtualDatabases(state, 'visible').map((virtualDatabase) =>
          buildVirtualDatabaseNode(state, virtualDatabase, false),
        ),
        disabled: true,
        id: 'group:visibleVdbs',
        label: 'Visible VDBs',
      },
    ],
    selectedNodeId: selectedVirtualDatabaseId ? toVirtualDatabaseNodeId(selectedVirtualDatabaseId) : null,
  }
}

export function flattenVirtualDatabaseTreeIds(nodes: TreeNode[]): string[] {
  return nodes.flatMap((node) => [node.id, ...flattenVirtualDatabaseTreeIds(node.children ?? [])])
}

export function getDefaultVirtualDatabaseVariant(selection: Pick<VirtualDatabaseSelection, 'kind'>): VirtualDatabaseEditorVariantId {
  switch (selection.kind) {
    case 'l1Object':
      return 'l1Object.fieldsTable'
    case 'l2Object':
      return 'l2Object.fieldsTable'
    case 'l3SavedQuery':
      return 'l3SavedQuery.sql'
    case 'vdbSchemaNamespace':
      return 'vdbSchemaNamespace.objectsTable'
    case 'virtualDatabase':
      return 'virtualDatabase.form'
    case 'empty':
      return 'virtualDatabase.form'
  }
}

export function createVirtualDatabaseSurfaceDefinitions(
  state: VirtualDatabaseState,
  selection: VirtualDatabaseSelection = findDefaultVirtualDatabaseSelection(state),
): Array<EditorSurfaceDefinition> {
  return buildVirtualDatabaseSurfaceDefinitions(state, selection)
}

export function buildVirtualDatabasePanelModel(state: VirtualDatabaseState): VirtualDatabasePanelModel {
  return {
    tabs: [buildPreviewPanelTab(state.previewResults), buildFieldRangesPanelTab(state.fieldRanges)],
  }
}

export function toVirtualDatabaseBlockingToasts(
  issues: VirtualDatabaseBlockingIssue[] | undefined,
): VirtualDatabaseBlockingToast[] {
  return (issues ?? []).map((issue) => ({
    blocking: true,
    id: issue.id,
    message: issue.message,
    targetId: issue.targetId,
    title: `${capitalize(issue.source)} failed`,
    tone: 'error',
  }))
}

function buildVirtualDatabaseSurfaceDefinitions(
  state: VirtualDatabaseState,
  selection: VirtualDatabaseSelection,
): Array<EditorSurfaceDefinition> {
  switch (selection.kind) {
    case 'virtualDatabase':
      return [buildVirtualDatabaseFormDefinition(state, selection.virtualDatabaseId)]
    case 'l1Object':
      return [
        buildL1FieldsDefinition(state, selection.l1ObjectId),
        buildL1PreviewSqlDefinition(state, selection.l1ObjectId),
      ]
    case 'vdbSchemaNamespace':
      return [
        buildNamespaceObjectsDefinition(state, selection.namespaceId),
        buildNamespaceFieldsDefinition(state, selection.namespaceId),
        buildNamespaceGraphDefinition(state, selection.namespaceId),
      ]
    case 'l2Object':
      return [
        buildL2FieldsDefinition(state, selection.l2ObjectId),
        buildL2GraphDefinition(state, selection.l2ObjectId),
        buildL2SqlDefinition(state, selection.l2ObjectId),
        buildPreviewDefinition(state, 'l2Object.preview', 'l2Object', selection.l2ObjectId, state.previewResults),
      ]
    case 'l3SavedQuery':
      return [
        buildL3SqlDefinition(state, selection.l3SavedQueryId),
        buildPreviewDefinition(state, 'l3SavedQuery.preview', 'l3SavedQuery', selection.l3SavedQueryId, state.previewResults),
      ]
    case 'empty':
      return []
  }
}

function buildVirtualDatabaseFormDefinition(
  state: VirtualDatabaseState,
  virtualDatabaseId: string,
): EditorSurfaceDefinition<FormSurfaceModel & { bindingId: 'virtualDatabase.form'; blockingIssues: VirtualDatabaseBlockingIssue[] }> {
  const virtualDatabase = requireVirtualDatabase(state, virtualDatabaseId)
  const readOnly = !canEditVirtualDatabase(state, virtualDatabase)
  const l1Count = virtualDatabase.l1ObjectIds.length
  const namespaceCount = virtualDatabase.schemaNamespaceIds.length
  const blockingIssues = issuesForTarget(state, virtualDatabaseId)

  return {
    actions: buildVirtualDatabaseActions(state, virtualDatabase),
    description: `L1 mappings: ${l1Count} UI only. Schema namespaces: ${namespaceCount}. Compile: ${virtualDatabase.compileStatus}. Publish: ${virtualDatabase.publishStatus}.`,
    error: blockingIssues.map((issue) => issue.message).join('\n') || undefined,
    id: 'virtualDatabase.form',
    isReadOnly: readOnly,
    kind: 'form-details',
    model: {
      bindingId: 'virtualDatabase.form',
      blockingIssues,
      data: {
        avaticaUrl: virtualDatabase.avaticaUrl ?? '',
        compileStatus: virtualDatabase.compileStatus,
        description: virtualDatabase.description ?? '',
        name: virtualDatabase.name,
        publishStatus: virtualDatabase.publishStatus,
      },
      fields: [
        { id: 'name', label: 'Name', readOnly },
        { id: 'description', label: 'Description', readOnly },
        { id: 'compileStatus', label: 'Compile status', readOnly: true },
        { id: 'publishStatus', label: 'Publish status', readOnly: true },
        { id: 'avaticaUrl', label: 'Avatica URL preview', readOnly: true },
      ],
    },
    title: virtualDatabase.name,
  }
}

function buildL1FieldsDefinition(
  state: VirtualDatabaseState,
  l1ObjectId: string,
  filters: L1FieldTableFilters = {},
): EditorSurfaceDefinition<TableSurfaceModel<L1FieldTableRow>> {
  const l1Object = requireL1Object(state, l1ObjectId)
  const rows = l1Object.fields
    .filter((field) => l1FieldMatchesFilters(field, filters))
    .map(toL1FieldTableRow)

  return {
    actions: buildL1Actions(state, l1Object, l1Object.fields.slice(0, 1).map((field) => field.id)),
    description: `L1 mapping - source L0 object ${l1Object.sourceSqlName} - not exposed in Avatica`,
    error: issuesForTarget(state, l1ObjectId).map((issue) => issue.message).join('\n') || undefined,
    id: 'l1Object.fieldsTable',
    kind: 'table',
    model: {
      columns: l1FieldColumns,
      emptyState: 'No source columns are mapped yet.',
      filters: buildL1FieldTableFilters(filters),
      getRowId: (row) => row.id,
      rows,
    },
    title: l1Object.displayName,
  }
}

function buildL1PreviewSqlDefinition(
  state: VirtualDatabaseState,
  l1ObjectId: string,
): EditorSurfaceDefinition<CodeSurfaceModel> {
  const l1Object = requireL1Object(state, l1ObjectId)

  return {
    actions: [previewAction(state, 'l1Object', l1Object.id)],
    description: `Rendered projection for ${l1Object.sourceSqlName}.`,
    id: 'l1Object.previewSql',
    isReadOnly: true,
    kind: 'code',
    model: {
      document: l1Object.previewSql,
      languageId: 'sql',
      languages: [{ id: 'sql', label: 'SQL' }],
    },
    title: `${l1Object.displayName} Preview SQL`,
  }
}

function buildNamespaceObjectsDefinition(
  state: VirtualDatabaseState,
  namespaceId: string,
): EditorSurfaceDefinition<TableSurfaceModel<VdbObjectTableRow>> {
  const namespace = requireNamespace(state, namespaceId)

  return {
    actions: buildNamespaceActions(state, namespace),
    description: 'Augmented schema - L2/L3 - exposed after publish',
    id: 'vdbSchemaNamespace.objectsTable',
    kind: 'table',
    model: {
      columns: namespaceObjectColumns,
      emptyState: 'No L2 objects or L3 saved queries in this schema namespace.',
      getRowId: (row) => row.id,
      rows: buildNamespaceObjectRows(state, namespace),
    },
    title: `Schema namespace ${namespace.name}`,
  }
}

function buildNamespaceFieldsDefinition(
  state: VirtualDatabaseState,
  namespaceId: string,
): EditorSurfaceDefinition<TableSurfaceModel<VdbNamespaceFieldRow>> {
  const namespace = requireNamespace(state, namespaceId)

  return {
    actions: [previewAction(state, 'vdbSchemaNamespace', namespace.id)],
    description: 'Dense field review across L2/L3 objects.',
    id: 'vdbSchemaNamespace.fieldsTable',
    kind: 'table',
    model: {
      columns: namespaceFieldColumns,
      emptyState: 'No fields are available in this namespace.',
      filters: buildNamespaceFieldFilters(),
      getRowId: (row) => row.id,
      rows: buildNamespaceFieldRows(state, namespace.id),
    },
    title: `${namespace.name} Fields`,
  }
}

function buildNamespaceGraphDefinition(
  state: VirtualDatabaseState,
  namespaceId: string,
): EditorSurfaceDefinition<GraphSurfaceModel> {
  const namespace = requireNamespace(state, namespaceId)

  return {
    actions: [
      surfaceAction('commands.ibmi.graph.saveLayout', 'Save layout', 'secondary', 'Move a graph node before saving layout.', {
        databaseId: namespace.virtualDatabaseId,
        graphId: `namespace:${namespace.id}`,
        schemaId: namespace.id,
      }),
      surfaceAction('commands.ibmi.graph.resetLayout', 'Reset layout', 'secondary', 'No graph layout changes are pending.', {
        databaseId: namespace.virtualDatabaseId,
        graphId: `namespace:${namespace.id}`,
        schemaId: namespace.id,
      }),
      surfaceAction('commands.ibmi.graph.validate', 'Validate graph', 'secondary', undefined, {
        databaseId: namespace.virtualDatabaseId,
        graphId: `namespace:${namespace.id}`,
        schemaId: namespace.id,
      }),
      previewAction(state, 'vdbSchemaNamespace', namespace.id),
    ],
    description: 'Relationship review for L2/L3 objects. Use table variants for dense field editing.',
    id: 'vdbSchemaNamespace.graph',
    kind: 'graph',
    model: {
      ...buildNamespaceGraphModel(state, namespace.id),
      commandPayload: {
        databaseId: namespace.virtualDatabaseId,
        graphId: `namespace:${namespace.id}`,
        schemaId: namespace.id,
      },
    },
    title: `${namespace.name} Graph`,
  }
}

function buildL2FieldsDefinition(
  state: VirtualDatabaseState,
  l2ObjectId: string,
): EditorSurfaceDefinition<TableSurfaceModel<L2FieldTableRow>> {
  const l2Object = requireL2Object(state, l2ObjectId)
  const namespace = requireNamespace(state, l2Object.namespaceId)

  return {
    actions: [
      surfaceAction('addL2Field', 'Add field', 'secondary'),
      surfaceAction('deleteL2Field', 'Delete selected', 'destructive'),
      previewAction(state, 'l2Object', l2Object.id),
      surfaceAction('commands.ibmi.graph.open', 'Open graph', 'secondary', undefined, {
        databaseId: namespace.virtualDatabaseId,
        graphId: `l2Object:${l2Object.id}`,
        schemaId: namespace.id,
      }),
      surfaceAction('commands.ibmi.sqlView.openDefinition', 'Open SQL', 'secondary', undefined, {
        databaseId: namespace.virtualDatabaseId,
        schemaName: namespace.name,
        sql: l2Object.sql ?? '',
        viewName: l2Object.name,
      }),
    ],
    description: `L2 object - namespace ${namespace.name} - exposed after publish`,
    id: 'l2Object.fieldsTable',
    kind: 'table',
    model: {
      columns: l2FieldColumns,
      emptyState: 'No output fields are defined yet.',
      getRowId: (row) => row.id,
      rows: l2Object.fields.map(toL2FieldTableRow),
    },
    title: l2Object.name,
  }
}

function buildL2GraphDefinition(
  state: VirtualDatabaseState,
  l2ObjectId: string,
): EditorSurfaceDefinition<GraphSurfaceModel> {
  const l2Object = requireL2Object(state, l2ObjectId)
  const namespace = requireNamespace(state, l2Object.namespaceId)

  return {
    actions: [
      surfaceAction('addL2Input', 'Add input', 'secondary'),
      surfaceAction('commands.ibmi.graph.saveLayout', 'Save layout', 'secondary', 'Move a graph node before saving layout.', {
        databaseId: namespace.virtualDatabaseId,
        graphId: `l2Object:${l2Object.id}`,
        schemaId: namespace.id,
      }),
      surfaceAction('commands.ibmi.graph.resetLayout', 'Reset layout', 'secondary', 'No graph layout changes are pending.', {
        databaseId: namespace.virtualDatabaseId,
        graphId: `l2Object:${l2Object.id}`,
        schemaId: namespace.id,
      }),
      surfaceAction('commands.ibmi.graph.validate', 'Validate graph', 'secondary', undefined, {
        databaseId: namespace.virtualDatabaseId,
        graphId: `l2Object:${l2Object.id}`,
        schemaId: namespace.id,
      }),
      surfaceAction(
        'commands.ibmi.relationship.create',
        'Create join edge',
        'secondary',
        'Select source and target graph nodes before creating a relationship.',
      ),
      previewAction(state, 'l2Object', l2Object.id),
    ],
    description: 'Join and projection authoring over L1/L2 inputs.',
    id: 'l2Object.graph',
    kind: 'graph',
    model: {
      ...buildL2GraphModel(l2Object),
      commandPayload: {
        databaseId: namespace.virtualDatabaseId,
        graphId: `l2Object:${l2Object.id}`,
        schemaId: namespace.id,
      },
    },
    title: `${l2Object.name} Graph`,
  }
}

function buildL2SqlDefinition(
  state: VirtualDatabaseState,
  l2ObjectId: string,
): EditorSurfaceDefinition<CodeSurfaceModel> {
  const l2Object = requireL2Object(state, l2ObjectId)
  const namespace = requireNamespace(state, l2Object.namespaceId)

  return {
    actions: [
      surfaceAction('commands.ibmi.sqlView.save', 'Save', 'primary', undefined, {
        databaseId: namespace.virtualDatabaseId,
        model: toVirtualDatabaseModelRequest(state, namespace.virtualDatabaseId),
        schemaName: namespace.name,
        sql: l2Object.sql ?? '',
        viewName: l2Object.name,
      }),
      surfaceAction('formatL2Sql', 'Format SQL', 'secondary'),
      surfaceAction('commands.ibmi.vdb.compileSnapshot', 'Compile', 'secondary'),
      previewAction(state, 'l2Object', l2Object.id),
    ],
    description: 'SQL-backed L2 definition.',
    id: 'l2Object.sql',
    kind: 'code',
    model: {
      document: l2Object.sql ?? '',
      languageId: 'sql',
      languages: [{ id: 'sql', label: 'SQL' }],
      placeholder: 'select ...',
    },
    title: `${l2Object.name} SQL`,
  }
}

function buildL3SqlDefinition(
  state: VirtualDatabaseState,
  l3SavedQueryId: string,
): EditorSurfaceDefinition<CodeSurfaceModel> {
  const savedQuery = requireL3SavedQuery(state, l3SavedQueryId)
  const namespace = requireNamespace(state, savedQuery.namespaceId)

  return {
    actions: [
      surfaceAction('commands.ibmi.sqlView.save', 'Save', 'primary', undefined, {
        databaseId: namespace.virtualDatabaseId,
        model: toVirtualDatabaseModelRequest(state, namespace.virtualDatabaseId),
        schemaName: namespace.name,
        sql: savedQuery.sql,
        viewName: savedQuery.name,
      }),
      previewAction(state, 'l3SavedQuery', savedQuery.id),
      surfaceAction('formatL3Sql', 'Format SQL', 'secondary'),
      surfaceAction('commands.ibmi.vdb.compileSnapshot', 'Compile', 'secondary'),
    ],
    description: `L3 saved query - namespace ${namespace.name} - exposed after publish`,
    id: 'l3SavedQuery.sql',
    kind: 'code',
    model: {
      document: savedQuery.sql,
      languageId: 'sql',
      languages: [{ id: 'sql', label: 'SQL' }],
      placeholder: 'select ...',
    },
    title: savedQuery.name,
  }
}

function buildPreviewDefinition(
  state: VirtualDatabaseState,
  id: 'l2Object.preview' | 'l3SavedQuery.preview',
  targetKind: PreviewTargetKind,
  targetId: string,
  preview: PreviewResult | undefined,
): EditorSurfaceDefinition<TableSurfaceModel<PreviewTableRow>> {
  return {
    actions: [previewAction(state, targetKind, targetId, 'Refresh Preview 200')],
    description: preview?.sqlSummary,
    error: preview?.status === 'error' ? preview.errorMessage : undefined,
    id,
    kind: 'table',
    model: buildPreviewTableModel(preview),
    status: preview?.status === 'error' ? 'error' : 'ready',
    title: 'Preview Results',
  }
}

function buildL1FieldTableFilters(filters: L1FieldTableFilters): TableSurfaceFilter[] {
  return [
    tableFilter('searchField', 'sourceColumn', filters.query ?? ''),
    tableFilter('included', 'includedLabel', filters.included ?? 'all'),
    tableFilter('type', 'sqlType', filters.type ?? 'all'),
    tableFilter('rangeStatus', 'enumRangeStatus', filters.rangeStatus ?? 'all'),
  ]
}

function buildNamespaceFieldFilters(): TableSurfaceFilter[] {
  return [
    tableFilter('fieldSearch', 'outputField', ''),
    tableFilter('layer', 'layer', 'all'),
    tableFilter('type', 'sqlType', 'all'),
  ]
}

function tableFilter(id: string, columnId: string, value: unknown): TableSurfaceFilter {
  return { columnId, id, value }
}

function toL1FieldTableRow(field: L1FieldMapping): L1FieldTableRow {
  return {
    ...field,
    includedLabel: field.included ? 'yes' : 'no',
    nullableLabel: field.nullable ? 'yes' : 'no',
    rowMenuLabel: '...',
    selection: '',
  }
}

function toL2FieldTableRow(field: L2ObjectField): L2FieldTableRow {
  return {
    ...field,
    includedLabel: field.included ? 'yes' : 'no',
    nullableLabel: field.nullable ? 'yes' : 'no',
    rowMenuLabel: '...',
    selection: '',
  }
}

function buildVirtualDatabaseNode(
  state: VirtualDatabaseState,
  virtualDatabase: VirtualDatabase,
  includeL1Mappings: boolean,
): TreeNode {
  const augmentedSchemasGroup: TreeNode = {
    children: namespacesForVirtualDatabase(state, virtualDatabase.id).map((namespace) => buildNamespaceNode(state, namespace)),
    disabled: true,
    id: `group:${virtualDatabase.id}:augmentedSchemas`,
    label: 'Augmented Schemas',
  }
  const children = includeL1Mappings
    ? [
        {
          children: l1ObjectsForVirtualDatabase(state, virtualDatabase.id).map((l1Object) => ({
            id: `l1Object:${virtualDatabase.id}:${l1Object.id}`,
            label: l1Object.displayName,
          })),
          disabled: true,
          id: `group:${virtualDatabase.id}:l1Mappings`,
          label: 'L1 Mappings',
        },
        augmentedSchemasGroup,
      ]
    : [augmentedSchemasGroup]

  return {
    children,
    id: toVirtualDatabaseNodeId(virtualDatabase.id),
    label: virtualDatabase.name,
  }
}

function buildNamespaceNode(state: VirtualDatabaseState, namespace: VdbSchemaNamespace): TreeNode {
  return {
    children: [
      ...l2ObjectsForNamespace(state, namespace.id).map((l2Object) => ({
        id: `l2Object:${namespace.virtualDatabaseId}:${namespace.id}:${l2Object.id}`,
        label: l2Object.name,
      })),
      ...l3SavedQueriesForNamespace(state, namespace.id).map((savedQuery) => ({
        id: `l3SavedQuery:${namespace.virtualDatabaseId}:${namespace.id}:${savedQuery.id}`,
        label: savedQuery.name,
      })),
    ],
    id: `vdbSchemaNamespace:${namespace.virtualDatabaseId}:${namespace.id}`,
    label: namespace.name,
  }
}

function toVirtualDatabaseNodeId(virtualDatabaseId: string) {
  return `virtualDatabase:${virtualDatabaseId}`
}

function buildVirtualDatabaseActions(
  state: VirtualDatabaseState,
  virtualDatabase: VirtualDatabase,
): EditorSurfaceAction[] {
  const readOnly = !canEditVirtualDatabase(state, virtualDatabase)
  const hasConnection = Boolean(state.activeRuntimeConnectionId)

  if (readOnly) {
    return [
      surfaceAction('cloneVirtualDatabase', 'Clone', 'primary'),
      surfaceAction('copyAvaticaUrl', 'Copy Avatica URL', 'secondary'),
    ]
  }

  return [
    surfaceAction('commands.ibmi.vdb.compileSnapshot', 'Compile', 'primary'),
    surfaceAction(
      'publishVirtualDatabase',
      'Publish',
      'secondary',
      !hasConnection || virtualDatabase.compileStatus !== 'compiled'
        ? !hasConnection
          ? 'Connect to a profile first'
          : 'Compile successfully before publishing.'
        : undefined,
    ),
    surfaceAction('commands.ibmi.vdb.saveState', 'Save state', 'secondary', undefined, {
        databaseId: virtualDatabase.id,
        model: toVirtualDatabaseModelRequest(state, virtualDatabase.id),
      }),
    surfaceAction('restoreState', 'Restore state', 'secondary'),
    surfaceAction('commands.ibmi.vdb.delete', 'Delete', 'destructive'),
  ]
}

function buildL1Actions(
  state: VirtualDatabaseState,
  l1Object: L1Object,
  selectedFieldIds: string[],
): EditorSurfaceAction[] {
  return [
    surfaceAction('saveL1Mapping', 'Save mapping', 'primary'),
    previewAction(state, 'l1Object', l1Object.id),
    surfaceAction(
      'discoverL1FieldRanges',
      'Discover ranges',
      'secondary',
      getDiscoverRangesDisabledReason(state, l1Object, selectedFieldIds),
      { fieldIds: selectedFieldIds, targetId: l1Object.id },
    ),
    surfaceAction('deleteL1Mapping', 'Delete mapping', 'destructive'),
  ]
}

function buildNamespaceActions(state: VirtualDatabaseState, namespace: VdbSchemaNamespace): EditorSurfaceAction[] {
  return [
    surfaceAction('createL2Object', 'Create L2 object', 'primary'),
    surfaceAction('createL3SavedQuery', 'Create L3 saved query', 'secondary'),
    previewAction(state, 'vdbSchemaNamespace', namespace.id, 'Preview selected 200'),
    surfaceAction('commands.ibmi.vdb.compileSnapshot', 'Compile', 'secondary'),
    surfaceAction('publishVirtualDatabase', 'Publish', 'secondary'),
  ]
}

function previewAction(
  state: VirtualDatabaseState,
  targetKind: PreviewTargetKind,
  targetId: string,
  label = 'Preview 200',
): EditorSurfaceAction {
  const payload = buildPreviewQueryPayload(state, targetKind, targetId)
  const disabledReason = !state.activeRuntimeConnectionId
    ? 'Connect to a profile first'
    : payload
      ? undefined
      : previewUnavailableReason(targetKind)

  return surfaceAction(
    'commands.ibmi.sqlView.previewQuery',
    label,
    'primary',
    disabledReason,
    payload,
  )
}

type PreviewTargetKind = 'l1Object' | 'l2Object' | 'l3SavedQuery' | 'vdbSchemaNamespace'

type PreviewQueryPayload = {
  databaseId: string
  rowLimit: 200
  schemaName?: string
  sql: string
  targetId: string
  targetKind: PreviewTargetKind
  viewName?: string
}

function buildPreviewQueryPayload(
  state: VirtualDatabaseState,
  targetKind: PreviewTargetKind,
  targetId: string,
): PreviewQueryPayload | undefined {
  switch (targetKind) {
    case 'l1Object': {
      const l1Object = state.l1Objects.find((candidate) => candidate.id === targetId)
      const sql = l1Object?.previewSql.trim()

      if (!l1Object || !sql) {
        return undefined
      }

      return {
        databaseId: l1Object.virtualDatabaseId,
        rowLimit: 200,
        sql,
        targetId,
        targetKind,
      }
    }
    case 'l2Object': {
      const l2Object = state.l2Objects.find((candidate) => candidate.id === targetId)
      const namespace = l2Object ? state.schemaNamespaces.find((candidate) => candidate.id === l2Object.namespaceId) : undefined
      const sql = l2Object?.sql?.trim()

      if (!l2Object || !namespace || !sql) {
        return undefined
      }

      return {
        databaseId: namespace.virtualDatabaseId,
        rowLimit: 200,
        schemaName: namespace.name,
        sql,
        targetId,
        targetKind,
        viewName: l2Object.name,
      }
    }
    case 'l3SavedQuery': {
      const savedQuery = state.l3SavedQueries.find((candidate) => candidate.id === targetId)
      const namespace = savedQuery ? state.schemaNamespaces.find((candidate) => candidate.id === savedQuery.namespaceId) : undefined
      const sql = savedQuery?.sql.trim()

      if (!savedQuery || !namespace || !sql) {
        return undefined
      }

      return {
        databaseId: namespace.virtualDatabaseId,
        rowLimit: 200,
        schemaName: namespace.name,
        sql,
        targetId,
        targetKind,
        viewName: savedQuery.name,
      }
    }
    case 'vdbSchemaNamespace':
      return undefined
  }
}

function previewUnavailableReason(targetKind: PreviewTargetKind) {
  return targetKind === 'vdbSchemaNamespace'
    ? 'Select an L2 object or L3 saved query before previewing.'
    : 'Preview requires a concrete SQL query.'
}

function surfaceAction(
  id: string,
  label: string,
  variant: NonNullable<EditorSurfaceAction['variant']>,
  disabledReason?: string,
  payload?: unknown,
): EditorSurfaceAction {
  const action: EditorSurfaceAction = { id, label }
  action.variant = variant

  if (disabledReason) {
    action.disabled = true
    action.disabledReason = disabledReason
  }

  if (payload !== undefined) {
    action.payload = payload
  }

  return action
}

function toVirtualDatabaseModelRequest(
  state: VirtualDatabaseState,
  virtualDatabaseId: string,
): VirtualDatabaseModelRequest {
  return {
    schemas: state.schemaNamespaces
      .filter((namespace) => namespace.virtualDatabaseId === virtualDatabaseId)
      .map((namespace) => ({
        description: null,
        displayName: namespace.name,
        name: namespace.name,
        objects: [
          ...state.l1Objects
            .filter((object) => object.virtualDatabaseId === virtualDatabaseId)
            .map((object) => ({
              calciteSql: object.previewSql || null,
              fields: object.fields.map((field) => ({
                expression: field.transform || null,
                name: field.exposedField,
                sourceColumnId: null,
              })),
              modelLayer: 'L1' as const,
              name: object.sourceSqlName,
              objectKind: 'TABLE',
              sourceRelationId: null,
            })),
          ...state.l2Objects
            .filter((object) => object.namespaceId === namespace.id)
            .map((object) => ({
              calciteSql: object.sql || null,
              fields: object.fields.map((field) => ({
                expression: field.expression || null,
                name: field.outputField,
                sourceColumnId: null,
              })),
              modelLayer: 'L2' as const,
              name: object.name,
              objectKind: object.kind.toUpperCase(),
              sourceRelationId: null,
            })),
          ...state.l3SavedQueries
            .filter((query) => query.namespaceId === namespace.id)
            .map((query) => ({
              calciteSql: query.sql,
              fields: [],
              modelLayer: 'L3' as const,
              name: query.name,
              objectKind: 'VIEW',
              sourceRelationId: null,
            })),
        ],
      })),
  }
}

function getDiscoverRangesDisabledReason(
  state: VirtualDatabaseState,
  l1Object: L1Object,
  selectedFieldIds: string[],
) {
  if (!state.activeRuntimeConnectionId) {
    return 'Connect to a profile first'
  }

  const selectedFields = l1Object.fields.filter((field) => selectedFieldIds.includes(field.id))

  if (selectedFields.length === 0) {
    return 'Select at least one non-text field.'
  }

  if (selectedFields.every(isTextField)) {
    return 'Text fields are not eligible for enum/range discovery.'
  }

  return undefined
}

function buildNamespaceObjectRows(state: VirtualDatabaseState, namespace: VdbSchemaNamespace): VdbObjectTableRow[] {
  const l3Rows = l3SavedQueriesForNamespace(state, namespace.id).map((query) => ({
    id: query.id,
    inputNames: query.inputNames.join(', '),
    kind: 'saved query',
    layer: 'L3' as const,
    name: query.name,
    outputFields: query.outputFieldCount,
    publishedName: `${namespace.name}.${query.name}`,
    rowMenuLabel: '...',
    selection: '',
  }))
  const l2Rows = l2ObjectsForNamespace(state, namespace.id).map((object) => ({
    id: object.id,
    inputNames: object.inputNames.join(', '),
    kind: object.kind,
    layer: 'L2' as const,
    name: object.name,
    outputFields: object.fields.length,
    publishedName: `${namespace.name}.${object.name}`,
    rowMenuLabel: '...',
    selection: '',
  }))

  return [...l2Rows, ...l3Rows].sort(
    (left, right) => left.layer.localeCompare(right.layer) || left.name.localeCompare(right.name),
  )
}

function buildNamespaceFieldRows(state: VirtualDatabaseState, namespaceId: string): VdbNamespaceFieldRow[] {
  const l2Rows = l2ObjectsForNamespace(state, namespaceId).flatMap((object) =>
    object.fields.map((field) => ({
      id: `${object.id}:${field.id}`,
      layer: 'L2' as const,
      objectName: object.name,
      outputField: field.outputField,
      source: field.inputObject ? `${field.inputObject}.${field.inputField ?? field.expression}` : field.expression,
      sqlType: field.sqlType,
    })),
  )
  const l3Rows = l3SavedQueriesForNamespace(state, namespaceId).map((query) => ({
    id: `${query.id}:sql`,
    layer: 'L3' as const,
    objectName: query.name,
    outputField: 'SQL result',
    source: query.inputNames.join(', '),
    sqlType: `${query.outputFieldCount} fields`,
  }))

  return [...l2Rows, ...l3Rows].sort((left, right) => left.objectName.localeCompare(right.objectName))
}

function buildNamespaceGraphModel(state: VirtualDatabaseState, namespaceId: string): GraphSurfaceModel {
  const objectRows = buildNamespaceObjectRows(state, requireNamespace(state, namespaceId))
  const nodes: GraphSurfaceNode[] = objectRows.map((row) => ({
    id: row.id,
    label: `${row.layer} ${row.name}`,
    payload: row,
  }))
  const knownNames = new Map(objectRows.map((row) => [row.name, row.id]))
  const edges: GraphSurfaceEdge[] = objectRows.flatMap((row) =>
    row.inputNames
      .split(', ')
      .filter((inputName) => knownNames.has(inputName))
      .map((inputName) => ({
        id: `${knownNames.get(inputName)}:${row.id}`,
        label: 'uses',
        source: knownNames.get(inputName) ?? inputName,
        target: row.id,
      })),
  )

  return { edges, nodes }
}

function buildL2GraphModel(l2Object: L2Object): GraphSurfaceModel {
  const inputNodes: GraphSurfaceNode[] = l2Object.inputNames.map((inputName) => ({
    id: `input:${inputName}`,
    label: inputName,
    payload: { kind: 'input', inputName },
  }))
  const outputNode: GraphSurfaceNode = {
    id: `l2:${l2Object.id}`,
    label: l2Object.name,
    payload: l2Object,
  }

  return {
    edges: inputNodes.map((node) => ({
      id: `${node.id}:${outputNode.id}`,
      label: 'projects',
      source: node.id,
      target: outputNode.id,
    })),
    nodes: [...inputNodes, outputNode],
  }
}

function buildPreviewTableModel(preview: PreviewResult | undefined): TableSurfaceModel<PreviewTableRow> {
  const columns = ['__rowNumber', ...(preview?.columns ?? [])]
  const rows = (preview?.rows ?? []).slice(0, 200).map((row, index) => ({
    __rowNumber: index + 1,
    ...row,
  }))

  return {
    columns: columns.map((column) => ({
      header: column === '__rowNumber' ? '#' : column,
      id: column,
      valuePath: column,
    })),
    emptyState: preview?.status === 'error' ? preview.errorMessage : 'No preview has run yet.',
    getRowId: (row) => String(row.__rowNumber),
    rows,
  }
}

function buildPreviewPanelTab(preview: PreviewResult | undefined): VirtualDatabasePanelTab {
  if (!preview || preview.status === 'empty') {
    return {
      columns: ['#'],
      id: 'panel.previewResults',
      label: 'Preview Results',
      rows: [],
      status: 'empty',
      statusLine: 'Preview has not run.',
    }
  }

  if (preview.status === 'error') {
    return {
      blocking: true,
      columns: ['Error'],
      errorMessage: preview.errorMessage ?? 'Preview failed.',
      id: 'panel.previewResults',
      label: 'Preview Results',
      rows: [],
      status: 'error',
      statusLine: 'Preview failed.',
    }
  }

  return {
    columns: ['#', ...(preview.columns ?? [])],
    id: 'panel.previewResults',
    label: 'Preview Results',
    rows: buildPreviewTableModel(preview).rows,
    status: 'success',
    statusLine: `Preview capped at ${preview.rowCap} rows - ${preview.returnedRowCount ?? preview.rows?.length ?? 0} returned - ${preview.ranAt ?? 'unknown time'}`,
  }
}

function buildFieldRangesPanelTab(fieldRanges: FieldRangeDiscovery | undefined): VirtualDatabasePanelTab {
  if (!fieldRanges || fieldRanges.status === 'empty') {
    return {
      columns: ['Field', 'SQL-visible type', 'distinct count', 'min', 'max', 'sample values', 'scanned rows/limit', 'last run'],
      id: 'panel.fieldRanges',
      label: 'Field Ranges',
      rows: [],
      status: 'empty',
      statusLine: 'Field range discovery has not run.',
    }
  }

  if (fieldRanges.status === 'error') {
    return {
      blocking: true,
      columns: ['Error'],
      errorMessage: fieldRanges.errorMessage ?? 'Field range discovery failed.',
      id: 'panel.fieldRanges',
      label: 'Field Ranges',
      rows: [],
      status: 'error',
      statusLine: 'Field range discovery failed.',
    }
  }

  const fields = fieldRanges.fields ?? []

  return {
    columns: ['Field', 'SQL-visible type', 'distinct count', 'min', 'max', 'sample values', 'scanned rows/limit', 'last run'],
    id: 'panel.fieldRanges',
    label: 'Field Ranges',
    rows: fields.map((field) => ({
      distinctCount: field.distinctCount,
      field: field.fieldName,
      lastRun: field.lastRunAt ?? '',
      max: field.max ?? '',
      min: field.min ?? '',
      sampleValues: field.sampleValues.join(', '),
      scannedRowsLimit: `${field.scannedRows}/${fieldRanges.scannedRowLimit}`,
      sqlType: field.sqlType,
    })),
    status: 'success',
    statusLine: `Discovery complete - ${fields.length} ${fields.length === 1 ? 'field' : 'fields'} - active profile ${fieldRanges.profileName ?? 'unknown'}`,
  }
}

function l1FieldMatchesFilters(field: L1FieldMapping, filters: L1FieldTableFilters) {
  const query = filters.query?.trim().toLocaleLowerCase()
  const included = filters.included ?? 'all'
  const type = filters.type ?? 'all'
  const rangeStatus = filters.rangeStatus ?? 'all'

  return (
    (!query ||
      field.sourceColumn.toLocaleLowerCase().includes(query) ||
      field.exposedField.toLocaleLowerCase().includes(query)) &&
    (included === 'all' || (included === 'included' ? field.included : !field.included)) &&
    (type === 'all' || (type === 'text' ? isTextField(field) : !isTextField(field))) &&
    (rangeStatus === 'all' || field.enumRangeStatus === rangeStatus)
  )
}

function isTextField(field: Pick<L1FieldMapping, 'sqlType'>) {
  return /char|clob|text|varchar/i.test(field.sqlType)
}

function visibleVirtualDatabases(state: VirtualDatabaseState, group: 'mine' | 'visible') {
  return state.virtualDatabases
    .filter((virtualDatabase) => (group === 'mine' ? canEditVirtualDatabase(state, virtualDatabase) : canViewVisibleVirtualDatabase(state, virtualDatabase)))
    .sort((left, right) => left.name.localeCompare(right.name))
}

function canEditVirtualDatabase(state: VirtualDatabaseState, virtualDatabase: VirtualDatabase) {
  return state.isCurrentUserAdmin === true || virtualDatabase.ownerUserId === state.currentUserId
}

function canViewVisibleVirtualDatabase(state: VirtualDatabaseState, virtualDatabase: VirtualDatabase) {
  return virtualDatabase.visibility === 'public' && !canEditVirtualDatabase(state, virtualDatabase)
}

function findDefaultVirtualDatabase(state: VirtualDatabaseState) {
  return visibleVirtualDatabases(state, 'mine')[0] ?? visibleVirtualDatabases(state, 'visible')[0]
}

function findDefaultVirtualDatabaseSelection(state: VirtualDatabaseState): VirtualDatabaseSelection {
  const virtualDatabase = findDefaultVirtualDatabase(state)

  return virtualDatabase ? { kind: 'virtualDatabase', virtualDatabaseId: virtualDatabase.id } : { kind: 'empty' }
}

function l1ObjectsForVirtualDatabase(state: VirtualDatabaseState, virtualDatabaseId: string) {
  const virtualDatabase = requireVirtualDatabase(state, virtualDatabaseId)
  const byId = new Map(state.l1Objects.map((l1Object) => [l1Object.id, l1Object]))

  return virtualDatabase.l1ObjectIds
    .map((l1ObjectId) => byId.get(l1ObjectId))
    .filter((l1Object): l1Object is L1Object => Boolean(l1Object))
}

function namespacesForVirtualDatabase(state: VirtualDatabaseState, virtualDatabaseId: string) {
  const virtualDatabase = requireVirtualDatabase(state, virtualDatabaseId)
  const byId = new Map(state.schemaNamespaces.map((namespace) => [namespace.id, namespace]))

  return virtualDatabase.schemaNamespaceIds
    .map((namespaceId) => byId.get(namespaceId))
    .filter((namespace): namespace is VdbSchemaNamespace => Boolean(namespace))
    .sort((left, right) => left.name.localeCompare(right.name))
}

function l2ObjectsForNamespace(state: VirtualDatabaseState, namespaceId: string) {
  return state.l2Objects
    .filter((object) => object.namespaceId === namespaceId)
    .sort((left, right) => left.name.localeCompare(right.name))
}

function l3SavedQueriesForNamespace(state: VirtualDatabaseState, namespaceId: string) {
  return state.l3SavedQueries
    .filter((query) => query.namespaceId === namespaceId)
    .sort((left, right) => left.name.localeCompare(right.name))
}

function issuesForTarget(state: VirtualDatabaseState, targetId: string) {
  return (state.blockingIssues ?? []).filter((issue) => issue.targetId === targetId)
}

function requireVirtualDatabase(state: VirtualDatabaseState, virtualDatabaseId: string) {
  const virtualDatabase = state.virtualDatabases.find((candidate) => candidate.id === virtualDatabaseId)

  if (!virtualDatabase) {
    throw new Error(`Virtual database "${virtualDatabaseId}" was not found.`)
  }

  return virtualDatabase
}

function requireL1Object(state: VirtualDatabaseState, l1ObjectId: string) {
  const l1Object = state.l1Objects.find((candidate) => candidate.id === l1ObjectId)

  if (!l1Object) {
    throw new Error(`L1 object "${l1ObjectId}" was not found.`)
  }

  return l1Object
}

function requireNamespace(state: VirtualDatabaseState, namespaceId: string) {
  const namespace = state.schemaNamespaces.find((candidate) => candidate.id === namespaceId)

  if (!namespace) {
    throw new Error(`Schema namespace "${namespaceId}" was not found.`)
  }

  return namespace
}

function requireL2Object(state: VirtualDatabaseState, l2ObjectId: string) {
  const l2Object = state.l2Objects.find((candidate) => candidate.id === l2ObjectId)

  if (!l2Object) {
    throw new Error(`L2 object "${l2ObjectId}" was not found.`)
  }

  return l2Object
}

function requireL3SavedQuery(state: VirtualDatabaseState, l3SavedQueryId: string) {
  const savedQuery = state.l3SavedQueries.find((candidate) => candidate.id === l3SavedQueryId)

  if (!savedQuery) {
    throw new Error(`L3 saved query "${l3SavedQueryId}" was not found.`)
  }

  return savedQuery
}

function capitalize(value: string) {
  return value.slice(0, 1).toLocaleUpperCase() + value.slice(1)
}
