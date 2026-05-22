export type LeumitCommandSourceRegion =
  | 'activityBar'
  | 'explorer.contextMenu'
  | 'editor.commandBar'
  | 'editor.form'
  | 'panel'
  | 'overlay'

export const CONNECTION_PROFILE_RUNTIME_COMMAND_IDS = [
  'commands.ibmi.connection.test',
  'connectConnectionProfile',
  'disconnectConnectionProfile',
  'deleteConnectionProfile',
] as const

export type ConnectionProfileRuntimeCommandId = (typeof CONNECTION_PROFILE_RUNTIME_COMMAND_IDS)[number]

export const COMMAND_REGISTRY = {
  addInputSqlName: { label: 'Add input SQL name' },
  'commands.ibmi.graph.autoArrange': { label: 'Auto arrange graph' },
  'commands.ibmi.graph.autoArrangeSchema': { label: 'Auto arrange schema' },
  'commands.ibmi.graph.focusObject': { label: 'Focus object' },
  'commands.ibmi.graph.open': { label: 'Open graph' },
  'commands.ibmi.graph.resetLayout': { label: 'Reset layout' },
  'commands.ibmi.graph.saveLayout': { label: 'Save layout' },
  'commands.ibmi.graph.validate': { label: 'Validate graph' },
  'commands.ibmi.relationship.create': { label: 'Create relationship' },
  'commands.ibmi.relationship.delete': { label: 'Delete relationship' },
  'commands.ibmi.relationship.open': { label: 'Open relationship' },
  'commands.ibmi.relationship.update': { label: 'Update relationship' },
  'commands.ibmi.relationship.validate': { label: 'Validate relationship' },
  'commands.ibmi.sqlView.create': { label: 'Create SQL view' },
  'commands.ibmi.sqlView.delete': { label: 'Delete SQL view' },
  'commands.ibmi.sqlView.explain': { label: 'Explain SQL' },
  'commands.ibmi.sqlView.moveToSchema': { label: 'Move to schema' },
  'commands.ibmi.sqlView.openDefinition': { label: 'Open SQL definition' },
  'commands.ibmi.sqlView.previewQuery': { label: 'Preview query' },
  'commands.ibmi.sqlView.rename': { label: 'Rename SQL view' },
  'commands.ibmi.sqlView.save': { label: 'Save SQL view' },
  'commands.ibmi.sqlView.validate': { label: 'Validate SQL view' },
  addL2Field: { label: 'Add field' },
  addL2Input: { label: 'Add input' },
  cloneVirtualDatabase: { label: 'Clone' },
  'commands.ibmi.vdb.compileSnapshot': { label: 'Compile' },
  connectConnectionProfile: { label: 'Connect' },
  connectionProfile: { label: 'Connection profile operation' },
  'connectionProfile.clearEnteredPassword': { label: 'Clear entered password' },
  copyAvaticaUrl: { label: 'Copy Avatica URL' },
  createConnectionProfile: { label: 'Create profile' },
  createL2JoinEdge: { label: 'Create join edge' },
  createL2Object: { label: 'Create L2 object' },
  createL3SavedQuery: { label: 'Create L3 saved query' },
  createMetadataObject: { label: 'New object' },
  createMetadataSet: { label: 'Create metadata set' },
  createSchemaNamespace: { label: 'New namespace' },
  'commands.ibmi.vdb.create': { label: 'Create virtual database' },
  deleteConnectionProfile: { label: 'Delete' },
  deleteL1Mapping: { label: 'Delete mapping' },
  deleteL2Field: { label: 'Delete selected' },
  'commands.ibmi.vdb.delete': { label: 'Delete' },
  discoverL1FieldRanges: { label: 'Discover ranges' },
  disconnectConnectionProfile: { label: 'Disconnect' },
  formatL2Sql: { label: 'Format SQL' },
  formatL3Sql: { label: 'Format SQL' },
  'functionPacks.install': { label: 'Install function pack' },
  'functionPacks.refresh': { label: 'Refresh' },
  'commands.ibmi.metadata.import': { label: 'Import metadata' },
  'leumitdb.connect.cancel': { label: 'Cancel connection operation' },
  openL2Graph: { label: 'Open graph' },
  openL2Sql: { label: 'Open SQL' },
  previewVirtualDatabaseObject200: { label: 'Preview 200' },
  publishVirtualDatabase: { label: 'Publish' },
  refreshConnectionProfiles: { label: 'Refresh' },
  refreshMetadata: { label: 'Refresh metadata' },
  refreshMetadataSets: { label: 'Refresh' },
  refreshVirtualDatabases: { label: 'Refresh' },
  restoreState: { label: 'Restore state' },
  saveL1Mapping: { label: 'Save mapping' },
  saveL2Object: { label: 'Save' },
  saveL3SavedQuery: { label: 'Save' },
  'commands.ibmi.vdb.saveState': { label: 'Save state' },
  'commands.ibmi.connection.test': { label: 'Test' },
  updateConnectionProfile: { label: 'Save' },
} as const satisfies Record<string, { label: string }>

export type RegisteredCommandId = keyof typeof COMMAND_REGISTRY

const REGISTERED_COMMAND_IDS = new Set<string>(Object.keys(COMMAND_REGISTRY))

export function isRegisteredCommandId(commandId: string): commandId is RegisteredCommandId {
  return REGISTERED_COMMAND_IDS.has(commandId)
}

export function assertRegisteredCommandId(commandId: string): asserts commandId is RegisteredCommandId {
  if (!isRegisteredCommandId(commandId)) {
    throw new Error(`Unregistered LeumitDB command id: ${commandId}`)
  }
}

export type LeumitCommandFeedback = {
  commandId: string
  message: string
  tone: 'error' | 'success' | 'warning'
}

export type LeumitCommandDescriptor = {
  disabledReason?: string
  id: string
  label: string
  run?: () => Promise<string | void> | string | void
  sourceRegion: LeumitCommandSourceRegion
  tone?: 'danger' | 'default' | 'primary'
}

export type LeumitCommandDescriptorInput = Omit<LeumitCommandDescriptor, 'id'> & {
  id: string
}

export function createLeumitCommandDescriptor(input: LeumitCommandDescriptorInput): LeumitCommandDescriptor {
  assertRegisteredCommandId(input.id)
  return input
}

export type LeumitCommandDispatcher = (command: LeumitCommandDescriptor) => Promise<void>

export type ConnectionCommandProfile = {
  activeRuntimeConnection: boolean
  id: string
  name: string
}

type CreateDispatcherOptions = {
  onFeedback?: (feedback: LeumitCommandFeedback) => void
}

type BuildConnectionProfileCommandOptions = {
  handlers?: Partial<Record<ConnectionProfileRuntimeCommandId, () => Promise<string | void> | string | void>>
  profile: ConnectionCommandProfile
  sourceRegion: Extract<LeumitCommandSourceRegion, 'editor.commandBar' | 'explorer.contextMenu'>
}

export function createLeumitCommandDispatcher({ onFeedback }: CreateDispatcherOptions = {}): LeumitCommandDispatcher {
  return async (command) => {
    assertRegisteredCommandId(command.id)

    if (command.disabledReason) {
      onFeedback?.({
        commandId: command.id,
        message: command.disabledReason,
        tone: 'warning',
      })
      return
    }

    if (!command.run) {
      throw new Error(`Registered LeumitDB command "${command.id}" has no executable binding.`)
    }

    try {
      const message = await command.run()
      onFeedback?.({
        commandId: command.id,
        message: message || `${command.label} completed.`,
        tone: 'success',
      })
    } catch (error) {
      onFeedback?.({
        commandId: command.id,
        message: error instanceof Error ? error.message : `${command.label} failed.`,
        tone: 'error',
      })
    }
  }
}

export function buildConnectionProfileCommands({
  handlers = {},
  profile,
  sourceRegion,
}: BuildConnectionProfileCommandOptions): LeumitCommandDescriptor[] {
  const commands: LeumitCommandDescriptor[] = [
    {
      id: 'commands.ibmi.connection.test',
      label: 'Test',
      run: handlers['commands.ibmi.connection.test'],
      sourceRegion,
    },
    {
      disabledReason: profile.activeRuntimeConnection ? 'Profile is already active.' : undefined,
      id: 'connectConnectionProfile',
      label: 'Connect',
      run: handlers.connectConnectionProfile,
      sourceRegion,
      tone: 'primary',
    },
    {
      disabledReason: profile.activeRuntimeConnection ? undefined : 'Profile is not active.',
      id: 'disconnectConnectionProfile',
      label: 'Disconnect',
      run: handlers.disconnectConnectionProfile,
      sourceRegion,
    },
    {
      disabledReason: profile.activeRuntimeConnection ? 'Disconnect the runtime profile before deleting it.' : undefined,
      id: 'deleteConnectionProfile',
      label: 'Delete',
      run: handlers.deleteConnectionProfile,
      sourceRegion,
      tone: 'danger',
    },
  ]

  commands.forEach((command) => assertRegisteredCommandId(command.id))
  return commands
}
