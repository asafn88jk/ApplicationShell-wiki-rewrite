import type { ShellUserManagementCreateRequest, ShellUserManagementUpdateRequest, ShellUserManagementUser } from '../../../shell/public-api'
import type { UserView } from '../../../generated/contracts/leumitdb'
import { dispatchLeumitCommand } from './commands'
import { fetchJson } from './http'

export async function listUsers(): Promise<ShellUserManagementUser[]> {
  return (await fetchJson<UserView[]>('/api/semantic-shell/users')).map(toShellUserManagementUser)
}

export async function createUser(input: ShellUserManagementCreateRequest): Promise<void> {
  await dispatchLeumitCommand({
    commandId: 'createUser',
    kind: 'apply',
    payload: input,
    source: 'frontend.users.create',
  })
}

export async function updateUser(userId: string, input: ShellUserManagementUpdateRequest): Promise<void> {
  await dispatchLeumitCommand({
    commandId: 'updateUser',
    kind: 'apply',
    payload: { userId, ...input },
    source: 'frontend.users.update',
  })
}

export async function deleteUser(userId: string): Promise<void> {
  await dispatchLeumitCommand({
    commandId: 'deleteUser',
    kind: 'apply',
    payload: { userId },
    source: 'frontend.users.delete',
  })
}

export const userAdminApi = {
  createUser,
  deleteUser,
  listUsers,
  updateUser,
}

function toShellUserManagementUser(user: UserView): ShellUserManagementUser {
  return {
    admin: user.admin,
    enabled: user.enabled,
    id: user.id,
    username: user.username,
  }
}
