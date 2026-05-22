import type { CurrentUserView, LoginRequest } from '../../../generated/contracts/leumitdb'
import { dispatchLeumitCommand, panelValue } from './commands'
import { fetchJson } from './http'

export type AuthenticatedUser = CurrentUserView

export async function login(credentials: LoginRequest): Promise<AuthenticatedUser> {
  const result = await dispatchLeumitCommand({
    commandId: 'login',
    kind: 'apply',
    payload: credentials,
    source: 'frontend.auth.login',
  })

  return toAuthenticatedUser(panelValue<CurrentUserView>(result, 'user'))
}

export async function restoreSession(): Promise<AuthenticatedUser> {
  return toAuthenticatedUser(await fetchJson<CurrentUserView>('/api/semantic-shell/me'))
}

export async function logout(): Promise<void> {
  await dispatchLeumitCommand({
    commandId: 'logout',
    kind: 'apply',
    source: 'frontend.auth.logout',
  })
}

export function toAuthenticatedUser(user: CurrentUserView): AuthenticatedUser {
  return user
}
