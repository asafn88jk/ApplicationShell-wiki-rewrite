import { fetchJson, LeumitApiError, type BackendErrorBody } from './http'

export type LeumitCommandStatus = 'previewed' | 'applied' | 'rejected' | 'operationStarted'

export type LeumitCommandResult = {
  changed?: string[]
  changedResources?: string[]
  dialog?: Record<string, unknown>
  focus?: Record<string, unknown>
  issues?: Array<{ code?: string; message?: string; target?: Record<string, unknown>; type?: string }>
  jobId?: string
  message?: string
  operationId?: string
  operationOverlay?: Record<string, unknown>
  panel?: Record<string, unknown>
  snapshotId?: string
  status: LeumitCommandStatus
  toast?: unknown
}

type CommandEnvelope<P> = {
  commandId: string
  kind?: 'apply' | 'preview' | 'operation' | 'shell'
  payload?: P
  requestId?: string
  source: string
}

export async function dispatchLeumitCommand<P>(envelope: CommandEnvelope<P>): Promise<LeumitCommandResult> {
  const result = await fetchJson<LeumitCommandResult>('/api/leumitdb/commands', {
    body: envelope,
    method: 'POST',
  })
  if (result.status === 'rejected') {
    throw commandRejectedError(result)
  }
  return result
}

export function panelValue<T>(result: LeumitCommandResult, key: string): T {
  const value = result.panel?.[key]
  if (value === undefined) {
    throw new Error(`Command result did not include panel.${key}`)
  }
  return value as T
}

function commandRejectedError(result: LeumitCommandResult): LeumitApiError {
  const firstIssue = result.issues?.[0]
  const body: BackendErrorBody = {
    code: firstIssue?.code,
    message: firstIssue?.message ?? result.message ?? 'Command was rejected',
  }
  return new LeumitApiError(400, body)
}
