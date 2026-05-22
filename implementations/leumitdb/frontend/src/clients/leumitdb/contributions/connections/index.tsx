import type { TreeNode } from '../../../../shell/public-api'
import type {
  EditorSurfaceAction,
  EditorSurfaceDefinition,
  FormSurfaceField,
  FormSurfaceModel as ShellFormSurfaceModel,
} from '../../../../shell/public-api'

export const CONNECTIONS_ACTIVITY_ID = 'connections.activity'
export const CONNECTIONS_EXPLORER_ID = 'connections.explorer'
export const CONNECTION_PROFILE_BINDING_ID = 'connectionProfile.form'

export const CONNECTION_PROFILE_COMMANDS = [
  'updateConnectionProfile',
  'commands.ibmi.connection.test',
  'connectConnectionProfile',
  'disconnectConnectionProfile',
  'deleteConnectionProfile',
] as const

export const CONNECTION_OPERATION_COMMANDS = [
  'commands.ibmi.connection.test',
  'connectConnectionProfile',
  'disconnectConnectionProfile',
] as const

export type ConnectionProfileCommandId = (typeof CONNECTION_PROFILE_COMMANDS)[number]
export type ConnectionOperationCommandId = (typeof CONNECTION_OPERATION_COMMANDS)[number]

export type ConnectionProfileFieldId =
  | 'name'
  | 'host'
  | 'defaultSchema'
  | 'tlsEnabled'
  | 'ibmiUsername'
  | 'ibmiPassword'

export type ConnectionProfileView = {
  activeRuntimeConnection: boolean
  defaultSchema: string
  host: string
  ibmiUsername: string
  id: string
  name: string
  ownerUserId?: string
  ownerUsername?: string
  passwordSet: boolean
  tlsEnabled: boolean
}

export type ConnectionProfileDraft = ConnectionProfileView & {
  ibmiPassword?: string
}

export type ConnectionProfileValidationIssue = {
  fieldId: ConnectionProfileFieldId
  message: string
  severity: 'error'
  targetTestId: string
}

export type ConnectionProfileFormSection = {
  fieldIds: ConnectionProfileFieldId[]
  id: string
  title: string
}

export type ConnectionProfileFormModel = ShellFormSurfaceModel & {
  bindingId: typeof CONNECTION_PROFILE_BINDING_ID
  fieldIssues: Partial<Record<ConnectionProfileFieldId, ConnectionProfileValidationIssue[]>>
  runtime: {
    activeRuntimeConnection: boolean
    derivedJdbcPort: 8471 | 9471
    effectiveJdbcUrl: string
    lastResult?: string
    statusLabel: string
  }
  sections: ConnectionProfileFormSection[]
  validationIssues: ConnectionProfileValidationIssue[]
}

export type ConnectionsActivityDescriptor = {
  activityId: typeof CONNECTIONS_ACTIVITY_ID
  defaultSurfaceBindingId: typeof CONNECTION_PROFILE_BINDING_ID
  explorerId: typeof CONNECTIONS_EXPLORER_ID
  icon: 'database'
  label: 'Connections'
}

export type ConnectionProfileTreeNode = TreeNode & {
  commandIds: ConnectionProfileCommandId[]
  kind: 'connectionProfile'
  labelText: string
  profileId: string
  status: 'active' | 'inactive'
  testId: string
}

export type ConnectionsTreeModel = {
  emptyState: {
    description: string
    title: string
  }
  header: 'Connections'
  nodes: ConnectionProfileTreeNode[]
  selectedNodeId: string | null
}

export type ConnectionOperationProgress = {
  label: string
  max?: number
  value: number | null
}

export type ConnectionOperationLogEntry = {
  id: string
  level: 'info' | 'success' | 'error'
  message: string
  timestamp?: string
}

export type ConnectionOperationOverlay = {
  actions: Array<{
    enabledWhen: 'terminal'
    id: string
    label: string
    variant: 'secondary'
  }>
  activityId: typeof CONNECTIONS_ACTIVITY_ID
  allowedElements: Array<'description' | 'progress' | 'output-log' | 'error-message' | 'actions'>
  closePolicy: 'blocked-while-running'
  commandId: ConnectionOperationCommandId
  description: string
  errorMessage?: string | null
  logs: ConnectionOperationLogEntry[]
  operationId: string
  primarySelection: {
    kind: 'connectionProfile'
    profileId: string
  }
  progress: ConnectionOperationProgress
  running: boolean
  title: string
}

type BuildConnectionProfileEditorOptions = {
  apiErrorMessage?: string
  draft: ConnectionProfileDraft
  isDirty: boolean
  lastResult?: string
  profile: ConnectionProfileView
}

type BuildConnectionProfileCreateEditorOptions = {
  canCreate: boolean
  draft: ConnectionProfileCreateDraft
}

type BuildConnectionOperationOverlayOptions = {
  commandId: ConnectionOperationCommandId
  errorMessage?: string | null
  operationId?: string
  profile: ConnectionProfileView
  progressLabel?: string
  running?: boolean
}

export type ConnectionProfileCreateDraft = {
  defaultSchema: string
  host: string
  ibmiPassword: string
  ibmiUsername: string
  name: string
  tlsEnabled: boolean
}

const fieldLabels: Record<ConnectionProfileFieldId, string> = {
  defaultSchema: 'Default schema',
  host: 'Host',
  ibmiPassword: 'IBM i password',
  ibmiUsername: 'IBM i username',
  name: 'Name',
  tlsEnabled: 'TLS enabled',
}

const requiredFieldMessages: Partial<Record<ConnectionProfileFieldId, string>> = {
  host: 'Host is required.',
  ibmiPassword: 'IBM i password is required.',
  ibmiUsername: 'IBM i username is required.',
  name: 'Name is required.',
}

export function buildConnectionsActivity(): ConnectionsActivityDescriptor {
  return {
    activityId: CONNECTIONS_ACTIVITY_ID,
    defaultSurfaceBindingId: CONNECTION_PROFILE_BINDING_ID,
    explorerId: CONNECTIONS_EXPLORER_ID,
    icon: 'database',
    label: 'Connections',
  }
}

export function buildConnectionsTree(
  profiles: ConnectionProfileView[],
  selectedProfileId: string | null = profiles[0]?.id ?? null,
): ConnectionsTreeModel {
  return {
    emptyState: {
      description: 'Create a profile from the root/context command or empty editor action.',
      title: 'No connection profiles',
    },
    header: 'Connections',
    nodes: profiles.map((profile) => ({
      commandIds: [...CONNECTION_PROFILE_COMMANDS],
      id: toConnectionProfileNodeId(profile.id),
      kind: 'connectionProfile',
      label: renderConnectionProfileNodeLabel(profile),
      labelText: profile.name,
      profileId: profile.id,
      status: profile.activeRuntimeConnection ? 'active' : 'inactive',
      testId: `connections.explorer.profile.${profile.name}`,
    })),
    selectedNodeId: selectedProfileId ? toConnectionProfileNodeId(selectedProfileId) : null,
  }
}

export function buildConnectionProfileEditor({
  apiErrorMessage,
  draft,
  isDirty,
  lastResult,
  profile,
}: BuildConnectionProfileEditorOptions): EditorSurfaceDefinition<ConnectionProfileFormModel> {
  const validationIssues = validateConnectionProfileDraft(draft)
  const fieldIssues = groupIssuesByField(validationIssues)
  const model: ConnectionProfileFormModel = {
    bindingId: CONNECTION_PROFILE_BINDING_ID,
    data: buildConnectionProfileFormData(draft),
    facts: buildConnectionRuntimeFacts(profile, draft, lastResult),
    fieldIssues,
    fields: buildConnectionProfileFields(fieldIssues, {
      passwordPlaceholder: profile.passwordSet ? 'Leave blank to keep stored password' : 'Enter IBM i password',
      passwordTrailingAction: {
        disabled: !draft.ibmiPassword,
        disabledReason: draft.ibmiPassword ? undefined : 'No entered password to clear.',
        id: 'connectionProfile.clearEnteredPassword',
        label: 'Clear entered password',
        variant: 'secondary',
      },
      tlsHelp: `Uses port ${deriveConnectionProfilePort(draft.tlsEnabled)}; unchecked uses 8471`,
    }),
    hints: [
      'Passwords are saved through the backend secret store and are never echoed in logs.',
      'TLS toggles the fixed IBM i host-server port rule only; no custom port is exposed.',
    ],
    runtime: {
      activeRuntimeConnection: profile.activeRuntimeConnection,
      derivedJdbcPort: deriveConnectionProfilePort(draft.tlsEnabled),
      effectiveJdbcUrl: buildEffectiveJdbcUrl(draft),
      lastResult,
      statusLabel: profile.activeRuntimeConnection ? 'Connected' : 'Not connected',
    },
    sections: [
      { fieldIds: ['name', 'host', 'defaultSchema', 'tlsEnabled'], id: 'profile', title: 'Profile' },
      { fieldIds: ['ibmiUsername', 'ibmiPassword'], id: 'credentials', title: 'IBM i credentials' },
    ],
    validationIssues,
  }
  const hasValidationErrors = validationIssues.length > 0

  return {
    actions: buildConnectionProfileActions({
      hasValidationErrors,
      isActive: profile.activeRuntimeConnection,
      isDirty,
      profileId: profile.id,
    }),
    description: buildConnectionProfileEditorDescription(profile, draft),
    error: apiErrorMessage,
    id: `${CONNECTION_PROFILE_BINDING_ID}:${profile.id}`,
    isDirty,
    kind: 'form-details',
    model,
    status: apiErrorMessage ? 'error' : 'ready',
    title: `Connection profile: ${profile.name || 'Connection profile'}`,
  }
}

export function buildConnectionProfileCreateEditor({
  canCreate,
  draft,
}: BuildConnectionProfileCreateEditorOptions): EditorSurfaceDefinition<ShellFormSurfaceModel> {
  const effectiveJdbcUrl = buildEffectiveJdbcUrl(draft)

  return {
    actions: [
      {
        disabled: !canCreate,
        disabledReason: canCreate ? undefined : 'Complete required connection profile fields before creating.',
        id: 'createConnectionProfile',
        label: 'Create profile',
        variant: 'primary',
      },
    ],
    description: 'Create IBM i connection profiles, validate credentials, and choose the active runtime profile.',
    id: `${CONNECTION_PROFILE_BINDING_ID}:new`,
    kind: 'form-details',
    model: {
      data: {
        defaultSchema: draft.defaultSchema,
        host: draft.host,
        ibmiPassword: draft.ibmiPassword,
        ibmiUsername: draft.ibmiUsername,
        name: draft.name,
        tlsEnabled: draft.tlsEnabled,
      },
      facts: [
        { id: 'effectiveJdbcUrl', label: 'Effective JDBC URL', monospace: true, value: effectiveJdbcUrl },
      ],
      fields: buildConnectionProfileFields({}, {
        passwordPlaceholder: 'Required for new profile',
        passwordRequired: true,
        tlsHelp: `Uses port ${deriveConnectionProfilePort(draft.tlsEnabled)}; unchecked uses 8471`,
      }),
      hints: [
        'Default schema is optional. Blank input omits the schema path segment from the effective JDBC URL.',
        'TLS enabled uses port 9471; unchecked uses 8471. No custom port field is shown.',
      ],
      sections: [
        {
          fieldIds: ['name', 'host', 'defaultSchema', 'tlsEnabled', 'ibmiUsername', 'ibmiPassword'],
          id: 'profile',
          title: 'Profile',
        },
      ],
    },
    status: 'ready',
    title: 'Connections',
  }
}

export function buildConnectionOperationOverlay({
  commandId,
  errorMessage = null,
  operationId,
  profile,
  progressLabel = 'Starting',
  running = true,
}: BuildConnectionOperationOverlayOptions): ConnectionOperationOverlay {
  return {
    actions: [
      {
        enabledWhen: 'terminal',
        id: 'close',
        label: 'Close',
        variant: 'secondary',
      },
    ],
    activityId: CONNECTIONS_ACTIVITY_ID,
    allowedElements: ['description', 'progress', 'output-log', 'error-message', 'actions'],
    closePolicy: 'blocked-while-running',
    commandId,
    description: buildConnectionOperationDescription(profile),
    errorMessage,
    logs: [
      {
        id: 'operation-started',
        level: 'info',
        message: safeOperationLogLine(`Starting ${operationVerb(commandId).toLowerCase()} for ${profile.name} on ${profile.host}`),
      },
    ],
    operationId: operationId ?? `${commandId}:${profile.id}`,
    primarySelection: {
      kind: 'connectionProfile',
      profileId: profile.id,
    },
    progress: {
      label: progressLabel,
      value: null,
    },
    running,
    title: `${operationVerb(commandId)} ${profile.name}`,
  }
}

export function canCloseConnectionOperationOverlay(overlay: Pick<ConnectionOperationOverlay, 'running'>): boolean {
  return !overlay.running
}

export function deriveConnectionProfilePort(tlsEnabled: boolean): 8471 | 9471 {
  return tlsEnabled ? 9471 : 8471
}

export function buildEffectiveJdbcUrl(profile: Pick<ConnectionProfileView, 'defaultSchema' | 'host' | 'tlsEnabled'>): string {
  const host = bracketIpv6(profile.host.trim())
  const schema = profile.defaultSchema.trim()
  const base = `jdbc:as400://${host}:${deriveConnectionProfilePort(profile.tlsEnabled)}`
  return schema ? `${base}/${schema}` : base
}

export function toConnectionProfileNodeId(profileId: string): string {
  return `connectionProfile:${profileId}`
}

export function validateConnectionProfileDraft(draft: ConnectionProfileDraft): ConnectionProfileValidationIssue[] {
  const issues: ConnectionProfileValidationIssue[] = []

  for (const fieldId of ['name', 'host', 'ibmiUsername'] as const) {
    if (isBlank(draft[fieldId])) {
      issues.push(createFieldIssue(fieldId))
    }
  }

  if (!draft.passwordSet && isBlank(draft.ibmiPassword)) {
    issues.push(createFieldIssue('ibmiPassword'))
  }

  return issues
}

function buildConnectionProfileActions({
  hasValidationErrors,
  isActive,
  isDirty,
  profileId,
}: {
  hasValidationErrors: boolean
  isActive: boolean
  isDirty: boolean
  profileId: string
}): EditorSurfaceAction[] {
  return [
    {
      disabled: !isDirty || hasValidationErrors,
      disabledReason: !isDirty
        ? 'No profile changes to save.'
        : hasValidationErrors
          ? 'Fix profile validation errors before saving.'
          : undefined,
      id: 'updateConnectionProfile',
      label: 'Save',
      payload: { profileId },
      variant: 'primary',
    },
    {
      disabled: hasValidationErrors,
      disabledReason: hasValidationErrors ? 'Complete required profile fields before testing.' : undefined,
      id: 'commands.ibmi.connection.test',
      label: 'Test',
      payload: { profileId },
      variant: 'secondary',
    },
    {
      disabled: isActive || isDirty || hasValidationErrors,
      disabledReason: isActive
        ? 'Profile is already active.'
        : isDirty
          ? 'Save the profile before connecting.'
          : hasValidationErrors
            ? 'Complete required profile fields before connecting.'
            : undefined,
      id: 'connectConnectionProfile',
      label: 'Connect',
      payload: { profileId },
      variant: 'secondary',
    },
    {
      disabled: !isActive,
      disabledReason: isActive ? undefined : 'Profile is not active.',
      id: 'disconnectConnectionProfile',
      label: 'Disconnect',
      payload: { profileId },
      variant: 'secondary',
    },
    {
      id: 'deleteConnectionProfile',
      label: 'Delete',
      payload: { profileId },
      variant: 'destructive',
    },
  ]
}

function buildConnectionProfileFields(
  fieldIssues: Partial<Record<ConnectionProfileFieldId, ConnectionProfileValidationIssue[]>>,
  options: {
    passwordPlaceholder?: string
    passwordRequired?: boolean
    passwordTrailingAction?: EditorSurfaceAction
    tlsHelp: string
  },
): FormSurfaceField[] {
  return [
    createTextField('name', fieldIssues),
    createTextField('host', fieldIssues),
    createTextField('defaultSchema', fieldIssues),
    createBooleanField('tlsEnabled', fieldIssues, options.tlsHelp),
    createTextField('ibmiUsername', fieldIssues),
    createPasswordField(fieldIssues, options),
  ]
}

function buildConnectionProfileFormData(draft: ConnectionProfileDraft): Record<string, unknown> {
  return {
    defaultSchema: draft.defaultSchema,
    host: draft.host,
    ibmiPassword: draft.ibmiPassword ?? '',
    ibmiUsername: draft.ibmiUsername,
    name: draft.name,
    tlsEnabled: draft.tlsEnabled,
  }
}

function createTextField(
  fieldId: Exclude<ConnectionProfileFieldId, 'tlsEnabled' | 'ibmiPassword'>,
  fieldIssues: Partial<Record<ConnectionProfileFieldId, ConnectionProfileValidationIssue[]>>,
): FormSurfaceField {
  const required = fieldId !== 'defaultSchema'
  const label = `${fieldLabels[fieldId]}${required ? ' *' : ''}`
  return {
    errors: fieldIssues[fieldId]?.map((issue) => issue.message),
    id: fieldId,
    label,
    placeholder: fieldId === 'defaultSchema' ? 'Optional' : undefined,
    required,
    type: 'text',
  }
}

function createPasswordField(
  fieldIssues: Partial<Record<ConnectionProfileFieldId, ConnectionProfileValidationIssue[]>>,
  options: {
    passwordPlaceholder?: string
    passwordRequired?: boolean
    passwordTrailingAction?: EditorSurfaceAction
  },
): FormSurfaceField {
  const fieldId = 'ibmiPassword'

  return {
    autoComplete: 'new-password',
    errors: fieldIssues[fieldId]?.map((issue) => issue.message),
    id: fieldId,
    label: fieldLabels[fieldId],
    placeholder: options.passwordPlaceholder,
    required: options.passwordRequired,
    trailingAction: options.passwordTrailingAction,
    type: 'password',
  }
}

function createBooleanField(
  fieldId: Extract<ConnectionProfileFieldId, 'tlsEnabled'>,
  fieldIssues: Partial<Record<ConnectionProfileFieldId, ConnectionProfileValidationIssue[]>>,
  tlsHelp: string,
): FormSurfaceField {
  return {
    booleanLabel: tlsHelp,
    errors: fieldIssues[fieldId]?.map((issue) => issue.message),
    id: fieldId,
    label: fieldLabels[fieldId],
    type: 'boolean',
  }
}

function buildConnectionRuntimeFacts(
  profile: ConnectionProfileView,
  draft: ConnectionProfileDraft,
  lastResult?: string,
) {
  return [
    { id: 'status', label: 'Status', value: profile.activeRuntimeConnection ? 'active runtime connection' : 'inactive' },
    { id: 'ibmiUser', label: 'IBM i user', value: draft.ibmiUsername || profile.ibmiUsername },
    { id: 'password', label: 'Password', value: profile.passwordSet ? 'stored' : 'missing' },
    { id: 'effectiveJdbcUrl', label: 'Effective JDBC URL', monospace: true, value: buildEffectiveJdbcUrl(draft) },
    ...(lastResult ? [{ id: 'lastResult', label: 'Last result', value: lastResult }] : []),
  ]
}

function buildConnectionProfileEditorDescription(profile: ConnectionProfileView, draft: ConnectionProfileDraft): string {
  const activeState = profile.activeRuntimeConnection ? 'active runtime connection' : 'inactive runtime connection'
  const tlsState = draft.tlsEnabled ? 'TLS' : 'standard'

  return `Connection profile - ${activeState} - ${draft.host || 'host missing'} - ${draft.defaultSchema || 'no default schema'} - ${tlsState} - ${buildEffectiveJdbcUrl(draft)}`
}

function buildConnectionOperationDescription(profile: ConnectionProfileView): string {
  return `${profile.host} - ${profile.defaultSchema || 'no default schema'} - ${profile.tlsEnabled ? 'TLS' : 'standard'} - ${buildEffectiveJdbcUrl(profile)}`
}

function renderConnectionProfileNodeLabel(profile: ConnectionProfileView): string {
  const statusDot = profile.activeRuntimeConnection ? '●' : '○'

  return `${statusDot} ${profile.name}`
}

function groupIssuesByField(
  issues: ConnectionProfileValidationIssue[],
): Partial<Record<ConnectionProfileFieldId, ConnectionProfileValidationIssue[]>> {
  return issues.reduce<Partial<Record<ConnectionProfileFieldId, ConnectionProfileValidationIssue[]>>>((result, issue) => {
    result[issue.fieldId] = [...(result[issue.fieldId] ?? []), issue]
    return result
  }, {})
}

function createFieldIssue(fieldId: ConnectionProfileFieldId): ConnectionProfileValidationIssue {
  return {
    fieldId,
    message: requiredFieldMessages[fieldId] ?? `${fieldLabels[fieldId]} is required.`,
    severity: 'error',
    targetTestId: `connectionProfile.${fieldId}.error`,
  }
}

function operationVerb(commandId: ConnectionOperationCommandId): 'Test' | 'Connect' | 'Disconnect' {
  switch (commandId) {
    case 'commands.ibmi.connection.test':
      return 'Test'
    case 'connectConnectionProfile':
      return 'Connect'
    case 'disconnectConnectionProfile':
      return 'Disconnect'
  }
}

function bracketIpv6(host: string): string {
  return host.includes(':') && !host.startsWith('[') && !host.endsWith(']') ? `[${host}]` : host
}

function safeOperationLogLine(message: string): string {
  return message.replace(/\b(password|pwd)\s*[:=]\s*\S+/gi, '$1=[redacted]')
}

function isBlank(value: string | undefined): boolean {
  return value == null || value.trim().length === 0
}
