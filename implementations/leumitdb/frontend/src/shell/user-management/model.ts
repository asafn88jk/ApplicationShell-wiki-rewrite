import type {
  ShellUserManagementListModel,
  ShellUserManagementPrincipal,
  ShellUserManagementUser,
} from './UserManagementSurfaceHost'

export const SHELL_USER_MANAGEMENT_COMMANDS = {
  createUser: 'shell.users.create',
  deleteUser: 'shell.users.delete',
  disableUser: 'shell.users.disable',
  enableUser: 'shell.users.enable',
  grantAdmin: 'shell.users.grantAdmin',
  newUser: 'shell.users.new',
  refreshUsers: 'shell.users.refresh',
  resetPassword: 'shell.users.resetPassword',
  revokeAdmin: 'shell.users.revokeAdmin',
} as const

export type ShellUserManagementCommandId = (typeof SHELL_USER_MANAGEMENT_COMMANDS)[keyof typeof SHELL_USER_MANAGEMENT_COMMANDS]

export const SHELL_USER_MANAGEMENT_NON_ADMIN_REASON = 'Only administrators can manage users.'

export class ShellUserManagementApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ShellUserManagementApiError'
    this.status = status
  }
}

export type ShellUserManagementContractErrorModel = {
  isForbidden: boolean
  message: string
  status?: number
}

export function isShellUserManagementAdmin(principal: ShellUserManagementPrincipal | null | undefined) {
  return Boolean(principal?.admin)
}

export function toShellUserManagementErrorModel(error: unknown): ShellUserManagementContractErrorModel {
  if (error instanceof ShellUserManagementApiError) {
    return {
      isForbidden: error.status === 403,
      message:
        error.status === 403
          ? 'User administration is disabled because the server rejected access for this administrator (403).'
          : error.message,
      status: error.status,
    }
  }

  if (error instanceof Error) {
    return {
      isForbidden: false,
      message: error.message,
    }
  }

  return {
    isForbidden: false,
    message: 'User administration failed.',
  }
}

export function createShellUserManagementListModel(
  users: readonly ShellUserManagementUser[],
  canManageUsers: boolean,
): ShellUserManagementListModel {
  const disabledReason = canManageUsers ? undefined : SHELL_USER_MANAGEMENT_NON_ADMIN_REASON
  const administratorCount = users.filter((user) => user.admin).length

  return {
    commands: [
      {
        disabled: !canManageUsers,
        disabledReason,
        id: SHELL_USER_MANAGEMENT_COMMANDS.createUser,
        label: 'Create user',
      },
    ],
    rows: users.map((user) => {
      const identityLabel = user.username
      const accessAction = user.enabled
        ? {
            id: SHELL_USER_MANAGEMENT_COMMANDS.disableUser,
            label: `Disable ${identityLabel}`,
          }
        : {
            id: SHELL_USER_MANAGEMENT_COMMANDS.enableUser,
            label: `Enable ${identityLabel}`,
          }
      const adminAction = user.admin
        ? {
            id: SHELL_USER_MANAGEMENT_COMMANDS.revokeAdmin,
            label: `Remove admin from ${identityLabel}`,
          }
        : {
            id: SHELL_USER_MANAGEMENT_COMMANDS.grantAdmin,
            label: `Make ${identityLabel} admin`,
          }
      const lastAdministratorReason =
        user.admin && administratorCount <= 1 ? 'At least one administrator must remain.' : undefined

      return {
        admin: user.admin,
        commands: [
          {
            disabled: !canManageUsers,
            disabledReason,
            ...accessAction,
            userId: user.id,
          },
          {
            disabled: !canManageUsers || Boolean(lastAdministratorReason),
            disabledReason: lastAdministratorReason ?? disabledReason,
            ...adminAction,
            userId: user.id,
          },
          {
            disabled: !canManageUsers,
            disabledReason,
            id: SHELL_USER_MANAGEMENT_COMMANDS.resetPassword,
            label: `Reset password for ${identityLabel}`,
            userId: user.id,
          },
          {
            disabled: !canManageUsers,
            disabledReason,
            id: SHELL_USER_MANAGEMENT_COMMANDS.deleteUser,
            label: `Delete ${identityLabel}`,
            userId: user.id,
          },
        ],
        enabled: user.enabled,
        id: user.id,
        roleLabel: user.admin ? 'Administrator' : 'User',
        stateLabel: user.enabled ? 'Enabled' : 'Disabled',
        username: user.username,
      }
    }),
  }
}
