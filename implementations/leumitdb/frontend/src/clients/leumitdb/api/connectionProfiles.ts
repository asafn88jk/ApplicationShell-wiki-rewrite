import type { ConnectionProfileDraft, ConnectionProfileView } from '../contributions/connections'
import type {
  ActiveRuntimeConnectionView as GeneratedActiveRuntimeConnectionView,
  ConnectionProfileView as GeneratedConnectionProfileView,
  ConnectionCheckResult,
  ConnectionTestResult,
  CreateConnectionProfileRequest,
} from '../../../generated/contracts/leumitdb'
import { dispatchLeumitCommand, panelValue } from './commands'
import { fetchJson } from './http'

export type { ConnectionCheckResult, ConnectionTestResult }

type ActiveRuntimeConnection = GeneratedActiveRuntimeConnectionView | null

export async function listConnectionProfiles(): Promise<ConnectionProfileView[]> {
  return fetchJson<GeneratedConnectionProfileView[]>('/api/leumitdb/connection-profiles')
}

export async function createConnectionProfile(
  profile: CreateConnectionProfileRequest | ConnectionProfileDraft,
): Promise<ConnectionProfileView> {
  const result = await dispatchLeumitCommand({
    commandId: 'createConnectionProfile',
    kind: 'apply',
    payload: profile,
    source: 'frontend.connectionProfiles.create',
  })
  return panelValue<GeneratedConnectionProfileView>(result, 'profile')
}

export async function updateConnectionProfile(profileId: string, profile: Partial<ConnectionProfileDraft>): Promise<ConnectionProfileView> {
  const result = await dispatchLeumitCommand({
    commandId: 'updateConnectionProfile',
    kind: 'apply',
    payload: { profileId, ...profile },
    source: 'frontend.connectionProfiles.update',
  })
  return panelValue<GeneratedConnectionProfileView>(result, 'profile')
}

export async function deleteConnectionProfile(profileId: string): Promise<void> {
  await dispatchLeumitCommand({
    commandId: 'deleteConnectionProfile',
    kind: 'apply',
    payload: { profileId },
    source: 'frontend.connectionProfiles.delete',
  })
}

export async function testConnectionProfile(profileId: string): Promise<ConnectionCheckResult> {
  const result = await dispatchLeumitCommand({
    commandId: 'commands.ibmi.connection.test',
    kind: 'operation',
    payload: { profileId },
    source: 'frontend.connectionProfiles.test',
  })
  return panelValue<ConnectionCheckResult>(result, 'operation')
}

export type ConnectConnectionProfileResult = {
  activeRuntimeConnection: ActiveRuntimeConnection
  operation: ConnectionCheckResult
}

export async function connectConnectionProfile(profileId: string): Promise<ConnectConnectionProfileResult> {
  const result = await dispatchLeumitCommand({
    commandId: 'connectConnectionProfile',
    kind: 'apply',
    payload: { profileId },
    source: 'frontend.connectionProfiles.connect',
  })
  return {
    activeRuntimeConnection: panelValue<ActiveRuntimeConnection>(result, 'activeRuntimeConnection'),
    operation: panelValue<ConnectionCheckResult>(result, 'operation'),
  }
}

export async function getCurrentActiveConnection(): Promise<ActiveRuntimeConnection> {
  return fetchJson<ActiveRuntimeConnection>('/api/leumitdb/connection-profiles/current-active')
}

export async function disconnectConnectionProfile(): Promise<void> {
  await dispatchLeumitCommand({
    commandId: 'disconnectConnectionProfile',
    kind: 'apply',
    source: 'frontend.connectionProfiles.disconnect',
  })
}
