import type {
  L1Object,
  L2Object,
  VirtualDatabase,
  VirtualDatabaseState,
  VdbSchemaNamespace,
} from '../contributions/virtual-databases'
import type {
  CreateVirtualDatabaseRequest,
  VirtualDatabaseSnapshot,
} from '../../../generated/contracts/leumitdb'
import type { AuthenticatedUser } from './auth'
import { dispatchLeumitCommand, panelValue } from './commands'
import { fetchJson } from './http'

export async function listVirtualDatabases(): Promise<VirtualDatabaseSnapshot[]> {
  return fetchJson<VirtualDatabaseSnapshot[]>('/api/leumitdb/vdb/databases')
}

export async function createVirtualDatabase(input: CreateVirtualDatabaseRequest): Promise<VirtualDatabaseSnapshot> {
  const result = await dispatchLeumitCommand({
    commandId: 'commands.ibmi.vdb.create',
    kind: 'apply',
    payload: input,
    source: 'frontend.virtualDatabases.create',
  })
  return panelValue<VirtualDatabaseSnapshot>(result, 'database')
}

export function toVirtualDatabaseState(
  databases: VirtualDatabaseSnapshot[],
  currentUser: AuthenticatedUser,
): VirtualDatabaseState {
  const virtualDatabases: VirtualDatabase[] = databases.map((database) => ({
    compileStatus: 'draft',
    description: database.description ?? undefined,
    id: database.id,
    l1ObjectIds: (database.schemas ?? [])
      .flatMap((schema) => schema.objects ?? [])
      .filter((object) => object.modelLayer === 'L1')
      .map((object) => object.id),
    name: database.displayName ?? database.name,
    ownerUserId: currentUser.id,
    ownerUsername: currentUser.username,
    publishStatus: 'unpublished',
    schemaNamespaceIds: (database.schemas ?? []).map((schema) => schema.id),
    visibility: 'private',
  }))

  const schemaNamespaces: VdbSchemaNamespace[] = databases.flatMap((database) =>
    (database.schemas ?? []).map((schema) => ({
      id: schema.id,
      name: schema.name,
      virtualDatabaseId: database.id,
    })),
  )

  return {
    activeRuntimeConnectionId: null,
    currentUserId: currentUser.id,
    isCurrentUserAdmin: currentUser.admin,
    l1Objects: toL1Objects(databases),
    l2Objects: toL2Objects(databases),
    l3SavedQueries: [],
    schemaNamespaces,
    virtualDatabases,
  }
}

function toL1Objects(databases: VirtualDatabaseSnapshot[]): L1Object[] {
  return databases.flatMap((database) =>
    (database.schemas ?? []).flatMap((schema) =>
      (schema.objects ?? [])
        .filter((object) => object.modelLayer === 'L1')
        .map((object) => ({
          displayName: object.name,
          fields: (object.fields ?? []).map((field) => ({
            enumRangeStatus: 'ready',
            exposedField: field.name,
            id: field.id,
            included: true,
            nullable: true,
            sourceColumn: field.sourceColumnId ?? field.name,
            sqlType: 'unknown',
            transform: field.expression ?? '',
          })),
          id: object.id,
          previewSql: object.calciteSql ?? '',
          sourceSqlName: object.name,
          virtualDatabaseId: database.id,
        })),
    ),
  )
}

function toL2Objects(databases: VirtualDatabaseSnapshot[]): L2Object[] {
  return databases.flatMap((database) =>
    (database.schemas ?? []).flatMap((schema) =>
      (schema.objects ?? [])
        .filter((object) => object.modelLayer !== 'L1')
        .map((object) => ({
          fields: (object.fields ?? []).map((field) => ({
            expression: field.expression ?? '',
            id: field.id,
            included: true,
            nullable: true,
            outputField: field.name,
            sqlType: 'unknown',
          })),
          id: object.id,
          inputNames: [],
          kind: object.objectKind.toLowerCase().includes('table') ? 'table' : 'view',
          name: object.name,
          namespaceId: schema.id,
          sql: object.calciteSql ?? '',
        })),
    ),
  )
}
