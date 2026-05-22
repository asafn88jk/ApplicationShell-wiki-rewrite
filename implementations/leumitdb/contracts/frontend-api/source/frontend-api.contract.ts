/**
 * LeumitDB frontend API source contract declarations.
 *
 * These types are handwritten source artifacts, not generated DTOs. They mirror
 * currently committed backend controller/record shapes closely enough for
 * frontend API adapters to share one truthful boundary until OpenAPI/codegen is
 * implemented with stale-output checks.
 */

export type UUID = string
export type IsoInstant = string

export interface FieldErrorView {
  field: string
  message: string
}

export interface ApiErrorEnvelope {
  errorCode: string
  message: string
  fieldErrors?: FieldErrorView[] | null
}

export interface CurrentUserView {
  id: UUID
  username: string
  enabled: boolean
  admin: boolean
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  user: CurrentUserView
}

export interface CreateUserRequest {
  username: string
  password: string
  enabled: boolean
  admin: boolean
}

export interface UpdateUserRequest {
  password?: string | null
  enabled?: boolean | null
  admin?: boolean | null
}

export type UserView = CurrentUserView

export interface ConnectionProfileView {
  id: UUID
  ownerUserId: UUID
  ownerUsername: string
  name: string
  host: string
  defaultSchema: string
  tlsEnabled: boolean
  ibmiUsername: string
  passwordSet: boolean
  activeRuntimeConnection: boolean
}

export interface CreateConnectionProfileRequest {
  name: string
  host: string
  defaultSchema?: string | null
  tlsEnabled: boolean
  ibmiUsername: string
  ibmiPassword: string
}

export interface UpdateConnectionProfileRequest {
  name?: string | null
  host?: string | null
  defaultSchema?: string | null
  tlsEnabled?: boolean | null
  ibmiUsername?: string | null
  ibmiPassword?: string | null
}

export interface ActiveRuntimeConnectionView {
  userId: UUID
  username: string
  connectionProfileId: UUID
  connectionProfileName: string
}

export interface ConnectConnectionProfileResponse {
  activeRuntimeConnection: ActiveRuntimeConnectionView | null
}

export type ConnectionCheckStatus = 'STARTED' | 'RUNNING' | 'SUCCEEDED' | 'FAILED' | 'CANCELLED'
export type ConnectionCheckAction = 'TEST' | 'CONNECT'

export interface ConnectionCheckStep {
  elapsedMs: number
  finishedAt: IsoInstant
  message: string
  phase: string
  startedAt: IsoInstant
  status: ConnectionCheckStatus
}

export interface ConnectionCheckLogEntry {
  id: string
  level: 'info' | 'success' | 'error' | 'warning'
  message: string
  redacted?: boolean
  source: string
  timestamp: IsoInstant
}

export interface ConnectionCheckResult {
  action: ConnectionCheckAction
  defaultSchema: string
  diagnosticsTarget?: string | null
  elapsedMs: number
  effectiveJdbcProperties: Record<string, string>
  effectiveJdbcUrl: string
  errorCode?: string | null
  finishedAt: IsoInstant
  host: string
  ibmiUsername: string
  logs: ConnectionCheckLogEntry[]
  message: string
  operationId: string
  profileId: UUID
  profileName: string
  startedAt: IsoInstant
  status: ConnectionCheckStatus
  steps: ConnectionCheckStep[]
  success: boolean
  tlsEnabled: boolean
}

export type ConnectionTestResult = ConnectionCheckResult

export interface CatalogErrorResponse {
  errorCode: string
  message: string
}

export interface CreateMetadataSetRequest {
  name?: string | null
  displayName?: string | null
  description?: string | null
}

export interface MetadataSetInputRequest {
  sqlSchema?: string | null
  sqlName?: string | null
  includeRelatedAccessPaths?: boolean | null
  includeRelatedDerivedRelations?: boolean | null
}

export interface ReplaceMetadataSetInputsRequest {
  inputs: MetadataSetInputRequest[]
}

export interface MetadataSetInputView {
  id: UUID
  ordinalPosition: number
  sqlSchema: string
  sqlName: string
  includeRelatedAccessPaths: boolean
  includeRelatedDerivedRelations: boolean
  lastStatus?: string | null
  lastDiagnosticCode?: string | null
  lastTargetRelationId?: UUID | null
  lastTargetAccessPathId?: UUID | null
  lastImportedAt?: IsoInstant | null
}

export interface MetadataSetMemberView {
  id: UUID
  relationId?: UUID | null
  accessPathId?: UUID | null
  memberRole: string
  memberTargetKey: string
  stableKey: string
  sqlSchema: string
  sqlName: string
  relationKind: string
  sourceKind: string
}

export interface MetadataSetView {
  id: UUID
  setKind: string
  name: string
  displayName?: string | null
  description?: string | null
  createdAt: IsoInstant
  updatedAt: IsoInstant
  inputs: MetadataSetInputView[]
  members: MetadataSetMemberView[]
}

export interface MetadataImportResponse {
  setId: UUID
  status: string
  importedCount: number
  diagnosticCode?: string | null
  message?: string | null
  activeRuntimeConnectionName?: string | null
}

export interface VirtualDatabaseErrorResponse {
  code: string
  message: string
}

export interface CreateVirtualDatabaseRequest {
  name?: string | null
  displayName?: string | null
  description?: string | null
}

export interface VirtualDatabaseModelRequest {
  schemas: VirtualSchemaRequest[]
}

export interface VirtualSchemaRequest {
  name?: string | null
  displayName?: string | null
  description?: string | null
  objects: VirtualObjectRequest[]
}

export interface VirtualObjectRequest {
  modelLayer?: string | null
  name?: string | null
  objectKind?: string | null
  sourceRelationId?: UUID | null
  calciteSql?: string | null
  fields: VirtualFieldRequest[]
}

export interface VirtualFieldRequest {
  name?: string | null
  sourceColumnId?: UUID | null
  expression?: string | null
}

export interface VirtualDatabaseSnapshot {
  id: UUID
  name: string
  displayName?: string | null
  description?: string | null
  modelVersion: number
  createdAt: IsoInstant
  updatedAt: IsoInstant
  schemas?: VirtualSchemaSnapshot[] | null
}

export interface VirtualSchemaSnapshot {
  id: UUID
  name: string
  displayName?: string | null
  description?: string | null
  ordinalPosition: number
  objects?: VirtualObjectSnapshot[] | null
}

export interface VirtualObjectSnapshot {
  id: UUID
  modelLayer: string
  name: string
  objectKind: string
  sourceRelationId?: UUID | null
  calciteSql?: string | null
  avaticaExposed: boolean
  ordinalPosition: number
  fields?: VirtualFieldSnapshot[] | null
}

export interface VirtualFieldSnapshot {
  id: UUID
  name: string
  sourceColumnId?: UUID | null
  expression?: string | null
  ordinalPosition: number
}

export interface VdbValidationIssue {
  severity: string
  code: string
  message: string
  target?: Record<string, unknown> | null
  source?: string | null
}

export interface VirtualDatabaseSaveResult {
  status: string
  issues: VdbValidationIssue[]
  database: VirtualDatabaseSnapshot
}

export interface VirtualDatabaseValidationResult {
  status: string
  issues: VdbValidationIssue[]
}
