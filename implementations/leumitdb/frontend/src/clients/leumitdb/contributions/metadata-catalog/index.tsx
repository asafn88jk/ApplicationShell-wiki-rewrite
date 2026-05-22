import type {
  EditorSurfaceAction,
  EditorSurfaceDefinition,
  FormSurfaceModel,
  GraphSurfaceModel,
  TableSurfaceColumn,
  TableSurfaceModel,
} from '../../../../shell/public-api'
import type { TreeNode } from '../../../../shell/public-api'

export const METADATA_CATALOG_ACTIVITY_ID = 'metadataCatalog.activity'

export const METADATA_SET_EDITOR_VARIANTS = [
  { id: 'metadataSet.graph', kind: 'graph', label: 'Graph' },
  { id: 'metadataSet.objectsTable', kind: 'table', label: 'Objects' },
] as const

export type MetadataSetEditorVariantId = (typeof METADATA_SET_EDITOR_VARIANTS)[number]['id']
export type MetadataObjectKind = 'table' | 'view' | 'index'
export type MetadataSetStatus = 'default' | 'draft' | 'published'
export type MetadataObjectStatus = 'ready' | 'stale' | 'blocked' | 'importing' | 'refreshing'

export type MetadataSet = {
  id: string
  inputSqlNames: string[]
  objectIds: string[]
  ownerUserId?: string
  status: MetadataSetStatus
  title: string
}

export type MetadataObject = {
  columnCount: number
  description?: string
  id: string
  kind: MetadataObjectKind
  namespaceId?: string
  sqlName: string
  status: MetadataObjectStatus
}

export type SchemaNamespace = {
  id: string
  name: string
  setId: string
}

export type MetadataRelationship = {
  id: string
  label?: string
  sourceObjectId: string
  targetObjectId: string
}

export type MetadataCatalogState = {
  activeConnectionId?: string | null
  currentUserId?: string
  isCurrentUserAdmin?: boolean
  metadataSets: MetadataSet[]
  objects: MetadataObject[]
  relationships?: MetadataRelationship[]
  schemaNamespaces: SchemaNamespace[]
}

export type MetadataObjectTableFilters = {
  kind?: 'all' | Extract<MetadataObjectKind, 'table' | 'view'>
  namespaceId?: 'all' | string
  query?: string
  sort?: 'name' | 'kind' | 'namespace' | 'status'
  status?: 'all' | MetadataObjectStatus
}

export type MetadataObjectTableRow = MetadataObject & {
  namespaceName: string
}

type TableSurfaceFilter = NonNullable<TableSurfaceModel['filters']>[number]

export type MetadataSetCreateDraft = {
  description: string
  displayName: string
  includeRelatedAccessPaths: boolean
  includeRelatedDerivedRelations: boolean
  name: string
  sqlName: string
  sqlSchema: string
}

const metadataObjectColumns: Array<TableSurfaceColumn<MetadataObjectTableRow>> = [
  { id: 'sqlName', header: 'SQL name', valuePath: 'sqlName' },
  { id: 'kind', header: 'Kind', valuePath: 'kind' },
  { id: 'namespaceName', header: 'Namespace', valuePath: 'namespaceName' },
  { id: 'status', header: 'Status', valuePath: 'status' },
  { id: 'columnCount', header: 'Columns', valuePath: 'columnCount' },
  { id: 'description', header: 'Description', valuePath: 'description' },
]

export function buildMetadataCatalogTree(state: MetadataCatalogState): TreeNode[] {
  return [
    buildGroupNode('group:default', 'Default', visibleMetadataSets(state, 'default'), state),
    buildGroupNode('group:drafts', 'My Drafts', visibleMetadataSets(state, 'draft'), state),
    buildGroupNode('group:published', 'Published Catalogs', visibleMetadataSets(state, 'published'), state),
  ]
}

export function flattenMetadataCatalogTreeIds(nodes: TreeNode[]): string[] {
  return nodes.flatMap((node) => [node.id, ...flattenMetadataCatalogTreeIds(node.children ?? [])])
}

export function createMetadataCatalogSurfaceDefinitions(
  state: MetadataCatalogState,
  selectedSetId = findDefaultMetadataSet(state)?.id,
  tableFilters: MetadataObjectTableFilters = {},
): Array<EditorSurfaceDefinition<GraphSurfaceModel | TableSurfaceModel<MetadataObjectTableRow>>> {
  if (!selectedSetId) {
    return []
  }

  return [
    createMetadataSetSurfaceDefinition(state, selectedSetId, 'metadataSet.graph'),
    createMetadataSetSurfaceDefinition(
      state,
      selectedSetId,
      'metadataSet.objectsTable',
      tableFilters,
    ),
  ]
}

export function buildMetadataSetCreateEditor({
  canCreate,
  draft,
  hasInitialInput,
}: {
  canCreate: boolean
  draft: MetadataSetCreateDraft
  hasInitialInput: boolean
}): EditorSurfaceDefinition<FormSurfaceModel> {
  return {
    actions: [
      surfaceAction(
        'createMetadataSet',
        'Create set',
        'primary',
        canCreate ? undefined : 'Metadata set name is required.',
      ),
    ],
    description: hasInitialInput
      ? 'Create a catalog set and seed one IBM i relation input before importing metadata.'
      : 'Create a catalog set. Input SQL names can be added after the set exists.',
    id: 'metadataCatalog.create',
    kind: 'form-details',
    model: {
      data: draft,
      fields: [
        { id: 'name', label: 'Set name', required: true },
        { id: 'displayName', label: 'Display name' },
        { id: 'sqlSchema', label: 'Input schema' },
        { id: 'sqlName', label: 'Input table/view' },
        { id: 'description', label: 'Description' },
        {
          booleanLabel: 'Access paths',
          id: 'includeRelatedAccessPaths',
          label: 'Access paths',
          type: 'boolean',
        },
        {
          booleanLabel: 'Derived relations',
          id: 'includeRelatedDerivedRelations',
          label: 'Derived relations',
          type: 'boolean',
        },
      ],
      hints: [
        'Only the set name is required. Input schema and table/view seed the first import input when both are present.',
      ],
      sections: [
        {
          fieldIds: [
            'name',
            'displayName',
            'sqlSchema',
            'sqlName',
            'description',
            'includeRelatedAccessPaths',
            'includeRelatedDerivedRelations',
          ],
          id: 'metadataSet',
          title: 'Metadata set',
        },
      ],
    },
    title: 'Metadata Catalog',
  }
}

export function createMetadataSetSurfaceDefinition(
  state: MetadataCatalogState,
  setId: string,
  variantId: MetadataSetEditorVariantId,
  tableFilters: MetadataObjectTableFilters = {},
): EditorSurfaceDefinition<GraphSurfaceModel | TableSurfaceModel<MetadataObjectTableRow>> {
  const metadataSet = requireMetadataSet(state, setId)

  if (variantId === 'metadataSet.objectsTable') {
    return {
      actions: buildMetadataSetActions(state, metadataSet),
      description: describeMetadataSet(metadataSet, state),
      id: variantId,
      kind: 'table',
      model: buildMetadataObjectsTableModel(state, setId, tableFilters),
      title: `${metadataSet.title} Objects`,
    }
  }

  return {
    actions: buildMetadataSetActions(state, metadataSet),
    description: describeMetadataSet(metadataSet, state),
    id: variantId,
    kind: 'graph',
    model: buildMetadataSetGraphModel(state, setId),
    title: `${metadataSet.title} Graph`,
  }
}

export function buildMetadataObjectsTableModel(
  state: MetadataCatalogState,
  setId: string,
  filters: MetadataObjectTableFilters = {},
): TableSurfaceModel<MetadataObjectTableRow> {
  const namespaces = namespacesForSet(state, setId)
  const rows = displayableObjectsForSet(state, setId)
    .map((metadataObject) => ({
      ...metadataObject,
      namespaceName: namespaces.find((namespace) => namespace.id === metadataObject.namespaceId)?.name ?? 'Unassigned',
    }))
    .filter((row) => rowMatchesFilters(row, filters))
    .sort((left, right) => compareRows(left, right, filters.sort ?? 'name'))

  return {
    columns: metadataObjectColumns,
    emptyState: 'No imported tables or views match the current filters.',
    filters: buildMetadataObjectTableFilters(filters, namespaces),
    getRowId: (row) => row.id,
    rows,
  }
}

function buildMetadataSetGraphModel(state: MetadataCatalogState, setId: string): GraphSurfaceModel {
  const namespaces = namespacesForSet(state, setId)
  const objects = displayableObjectsForSet(state, setId)
  const namespaceNodes = namespaces.map((namespace) => ({
    id: `schemaNamespace:${setId}:${namespace.id}`,
    label: namespace.name,
    payload: { kind: 'schemaNamespace', namespace },
  }))
  const objectNodes = objects.map((metadataObject) => ({
    id: `importedObject:${setId}:${metadataObject.id}`,
    label: metadataObject.sqlName,
    namespaceId: metadataObject.namespaceId,
    payload: { kind: metadataObject.kind, object: metadataObject },
  }))
  const objectIds = new Set(objects.map((metadataObject) => metadataObject.id))
  const relationshipEdges = (state.relationships ?? [])
    .filter(
      (relationship) =>
        objectIds.has(relationship.sourceObjectId) && objectIds.has(relationship.targetObjectId),
    )
    .map((relationship) => ({
      id: `relationship:${relationship.id}`,
      label: relationship.label ?? 'relationship',
      payload: relationship,
      source: `importedObject:${setId}:${relationship.sourceObjectId}`,
      target: `importedObject:${setId}:${relationship.targetObjectId}`,
    }))

  return {
    edges: relationshipEdges,
    nodes: [...namespaceNodes, ...objectNodes],
  }
}

function buildMetadataObjectTableFilters(
  filters: MetadataObjectTableFilters,
  namespaces: SchemaNamespace[],
): TableSurfaceFilter[] {
  return [
    tableFilter('searchObjects', 'sqlName', filters.query ?? ''),
    tableFilter('kind', 'kind', filters.kind ?? 'all'),
    tableFilter('namespace', 'namespaceName', filters.namespaceId ?? 'all'),
    tableFilter('status', 'status', filters.status ?? 'all'),
    tableFilter(
      'namespaceOptions',
      'namespaceName',
      ['all', 'unassigned', ...namespaces.map((namespace) => namespace.id)],
    ),
  ]
}

function tableFilter(id: string, columnId: string, value: unknown): TableSurfaceFilter {
  return { columnId, id, value }
}

function buildGroupNode(id: string, label: string, metadataSets: MetadataSet[], state: MetadataCatalogState): TreeNode {
  return {
    id,
    label,
    children: metadataSets.map((metadataSet) => buildSetNode(metadataSet, state)),
  }
}

function buildSetNode(metadataSet: MetadataSet, state: MetadataCatalogState): TreeNode {
  const setId = metadataSet.id
  const namespaces = namespacesForSet(state, setId)
  const objects = displayableObjectsForSet(state, setId)
  const namespacedObjectIds = new Set(namespaces.flatMap((namespace) => objectsForNamespace(objects, namespace.id).map((object) => object.id)))
  const namespaceNodes = namespaces.map((namespace) => ({
    id: `schemaNamespace:${setId}:${namespace.id}`,
    label: namespace.name,
    children: objectsForNamespace(objects, namespace.id).map((metadataObject) => buildObjectNode(setId, metadataObject)),
  }))
  const unnestedObjectNodes = objects
    .filter((metadataObject) => !namespacedObjectIds.has(metadataObject.id))
    .map((metadataObject) => buildObjectNode(setId, metadataObject))

  return {
    id: `metadataSet:${setId}`,
    label: metadataSet.title,
    children: [...namespaceNodes, ...unnestedObjectNodes],
  }
}

function buildObjectNode(setId: string, metadataObject: MetadataObject): TreeNode {
  return {
    id: `importedObject:${setId}:${metadataObject.id}`,
    label: metadataObject.sqlName,
  }
}

function buildMetadataSetActions(state: MetadataCatalogState, metadataSet: MetadataSet): EditorSurfaceAction[] {
  const hasConnection = Boolean(state.activeConnectionId)
  const inputCount = metadataSet.inputSqlNames.length
  const objectCount = displayableObjectsForSet(state, metadataSet.id).length
  const importDisabledReason = getImportDisabledReason(hasConnection, inputCount)
  const refreshDisabledReason = getRefreshDisabledReason(hasConnection, objectCount)

  return [
    surfaceAction('addInputSqlName', 'Add input SQL name', 'secondary'),
    surfaceAction('createSchemaNamespace', 'New namespace', 'secondary'),
    surfaceAction('commands.ibmi.metadata.import', 'Import metadata', 'primary', importDisabledReason),
    surfaceAction('refreshMetadata', 'Refresh metadata', 'secondary', refreshDisabledReason),
  ]
}

function surfaceAction(
  id: string,
  label: string,
  variant: NonNullable<EditorSurfaceAction['variant']>,
  disabledReason?: string,
): EditorSurfaceAction {
  const action: EditorSurfaceAction = { id, label }
  action.variant = variant

  if (disabledReason) {
    action.disabled = true
    action.disabledReason = disabledReason
  }

  return action
}

function getImportDisabledReason(hasConnection: boolean, inputCount: number) {
  if (!hasConnection) {
    return 'Connect to an active runtime connection before importing metadata.'
  }

  if (inputCount === 0) {
    return 'Add at least one input SQL name before importing metadata.'
  }

  return undefined
}

function getRefreshDisabledReason(hasConnection: boolean, objectCount: number) {
  if (!hasConnection) {
    return 'Connect to an active runtime connection before refreshing metadata.'
  }

  if (objectCount === 0) {
    return 'Import metadata objects before refreshing metadata.'
  }

  return undefined
}

function visibleMetadataSets(state: MetadataCatalogState, status: MetadataSetStatus) {
  return state.metadataSets
    .filter((metadataSet) => metadataSet.status === status)
    .filter((metadataSet) => canViewMetadataSet(state, metadataSet))
    .sort((left, right) => left.title.localeCompare(right.title))
}

function canViewMetadataSet(state: MetadataCatalogState, metadataSet: MetadataSet) {
  if (metadataSet.status !== 'draft' || !state.currentUserId) {
    return true
  }

  return state.isCurrentUserAdmin === true || metadataSet.ownerUserId === state.currentUserId
}

function displayableObjectsForSet(state: MetadataCatalogState, setId: string) {
  const metadataSet = requireMetadataSet(state, setId)
  const objectById = new Map(state.objects.map((metadataObject) => [metadataObject.id, metadataObject]))

  return metadataSet.objectIds
    .map((objectId) => objectById.get(objectId))
    .filter((metadataObject): metadataObject is MetadataObject => Boolean(metadataObject))
    .filter((metadataObject) => metadataObject.kind === 'table' || metadataObject.kind === 'view')
    .sort((left, right) => left.sqlName.localeCompare(right.sqlName))
}

function namespacesForSet(state: MetadataCatalogState, setId: string) {
  return state.schemaNamespaces
    .filter((namespace) => namespace.setId === setId)
    .sort((left, right) => left.name.localeCompare(right.name))
}

function objectsForNamespace(objects: MetadataObject[], namespaceId: string) {
  return objects.filter((metadataObject) => metadataObject.namespaceId === namespaceId)
}

function rowMatchesFilters(row: MetadataObjectTableRow, filters: MetadataObjectTableFilters) {
  const query = filters.query?.trim().toLocaleLowerCase()
  const kind = filters.kind ?? 'all'
  const namespaceId = filters.namespaceId ?? 'all'
  const status = filters.status ?? 'all'

  return (
    (kind === 'all' || row.kind === kind) &&
    (status === 'all' || row.status === status) &&
    (namespaceId === 'all' ||
      (namespaceId === 'unassigned' ? !row.namespaceId : row.namespaceId === namespaceId)) &&
    (!query ||
      row.sqlName.toLocaleLowerCase().includes(query) ||
      row.description?.toLocaleLowerCase().includes(query))
  )
}

function compareRows(left: MetadataObjectTableRow, right: MetadataObjectTableRow, sort: NonNullable<MetadataObjectTableFilters['sort']>) {
  switch (sort) {
    case 'kind':
      return left.kind.localeCompare(right.kind) || left.sqlName.localeCompare(right.sqlName)
    case 'namespace':
      return left.namespaceName.localeCompare(right.namespaceName) || left.sqlName.localeCompare(right.sqlName)
    case 'status':
      return left.status.localeCompare(right.status) || left.sqlName.localeCompare(right.sqlName)
    case 'name':
      return left.sqlName.localeCompare(right.sqlName)
  }
}

function describeMetadataSet(metadataSet: MetadataSet, state: MetadataCatalogState) {
  const objectCount = displayableObjectsForSet(state, metadataSet.id).length
  const inputs =
    metadataSet.inputSqlNames.length > 0 ? metadataSet.inputSqlNames.join(', ') : 'No input SQL names yet'

  return `Inputs: ${inputs}. Objects: ${objectCount}.`
}

function findDefaultMetadataSet(state: MetadataCatalogState) {
  return state.metadataSets.find((metadataSet) => metadataSet.status === 'default') ?? state.metadataSets[0]
}

function requireMetadataSet(state: MetadataCatalogState, setId: string) {
  const metadataSet = state.metadataSets.find((candidate) => candidate.id === setId)

  if (!metadataSet) {
    throw new Error(`Metadata set "${setId}" was not found.`)
  }

  return metadataSet
}
