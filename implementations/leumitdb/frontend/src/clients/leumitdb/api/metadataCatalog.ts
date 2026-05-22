import type {
  MetadataCatalogState,
  MetadataObject,
  MetadataObjectKind,
  MetadataSet,
  MetadataSetStatus,
  SchemaNamespace,
} from '../contributions/metadata-catalog'
import type {
  CreateMetadataSetRequest,
  MetadataSetInputRequest,
  MetadataSetView,
} from '../../../generated/contracts/leumitdb'
import type { AuthenticatedUser } from './auth'
import { dispatchLeumitCommand, panelValue } from './commands'
import { fetchJson } from './http'

export async function listMetadataSets(): Promise<MetadataSetView[]> {
  return fetchJson<MetadataSetView[]>('/api/leumitdb/catalog/sets')
}

export async function createMetadataSet(input: CreateMetadataSetRequest): Promise<MetadataSetView> {
  const result = await dispatchLeumitCommand({
    commandId: 'createMetadataSet',
    kind: 'apply',
    payload: input,
    source: 'frontend.metadataCatalog.createSet',
  })
  return panelValue<MetadataSetView>(result, 'metadataSet')
}

export async function replaceMetadataSetInputs(
  setId: string,
  inputs: MetadataSetInputRequest[],
): Promise<MetadataSetView> {
  const result = await dispatchLeumitCommand({
    commandId: 'updateMetadataSet',
    kind: 'apply',
    payload: { setId, inputs },
    source: 'frontend.metadataCatalog.replaceInputs',
  })
  return panelValue<MetadataSetView>(result, 'metadataSet')
}

export async function importMetadataSet(setId: string): Promise<void> {
  await dispatchLeumitCommand({
    commandId: 'commands.ibmi.metadata.import',
    kind: 'operation',
    payload: { setId },
    source: 'frontend.metadataCatalog.import',
  })
}

export function toMetadataCatalogState(
  sets: MetadataSetView[],
  currentUser: AuthenticatedUser,
): MetadataCatalogState {
  const metadataSets: MetadataSet[] = sets.map((set) => ({
    id: set.id,
    inputSqlNames: set.inputs.map((input) => `${input.sqlSchema}.${input.sqlName}`),
    objectIds: set.members.map((member) => member.id),
    ownerUserId: currentUser.id,
    status: toMetadataSetStatus(set.setKind),
    title: set.displayName ?? set.name,
  }))

  const schemaNamespaces = toSchemaNamespaces(sets)
  const objects = toMetadataObjects(sets, schemaNamespaces)

  return {
    activeConnectionId: null,
    currentUserId: currentUser.id,
    isCurrentUserAdmin: currentUser.admin,
    metadataSets,
    objects,
    relationships: [],
    schemaNamespaces,
  }
}

function toMetadataSetStatus(kind: string): MetadataSetStatus {
  switch (kind.toLowerCase()) {
    case 'draft':
      return 'draft'
    case 'published':
      return 'published'
    default:
      return 'default'
  }
}

function toSchemaNamespaces(sets: MetadataSetView[]): SchemaNamespace[] {
  const namespaces = new Map<string, SchemaNamespace>()

  for (const set of sets) {
    for (const member of set.members) {
      const key = `${set.id}:${member.sqlSchema}`
      if (!namespaces.has(key)) {
        namespaces.set(key, {
          id: key,
          name: member.sqlSchema,
          setId: set.id,
        })
      }
    }
  }

  return [...namespaces.values()]
}

function toMetadataObjects(sets: MetadataSetView[], namespaces: SchemaNamespace[]): MetadataObject[] {
  const namespaceBySetAndName = new Map(namespaces.map((namespace) => [`${namespace.setId}:${namespace.name}`, namespace.id]))

  return sets.flatMap((set) =>
    set.members.map((member) => ({
      columnCount: 0,
      description: member.sourceKind,
      id: member.id,
      kind: toMetadataObjectKind(member.relationKind),
      namespaceId: namespaceBySetAndName.get(`${set.id}:${member.sqlSchema}`),
      sqlName: member.sqlName,
      status: 'ready',
    })),
  )
}

function toMetadataObjectKind(kind: string): MetadataObjectKind {
  const normalized = kind.toLowerCase()
  if (normalized.includes('view')) {
    return 'view'
  }
  if (normalized.includes('index') || normalized.includes('access')) {
    return 'index'
  }
  return 'table'
}
