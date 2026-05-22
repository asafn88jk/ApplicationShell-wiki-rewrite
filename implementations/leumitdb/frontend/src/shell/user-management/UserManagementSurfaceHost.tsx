import { useCallback, useEffect, useMemo, useState } from 'react'
import { Button, Checkbox, DataTable, Dialog, DropdownMenu, Input, Select, Toolbar, type TableColumn } from '../ui'
import './styles.css'

export type ShellUserManagementPrincipal = {
  admin: boolean
  username: string
}

export type ShellUserManagementUser = {
  admin: boolean
  enabled: boolean
  id: string
  username: string
}

export type ShellUserManagementCreateRequest = {
  admin: boolean
  enabled: boolean
  password: string
  username: string
}

export type ShellUserManagementUpdateRequest = {
  admin?: boolean
  enabled?: boolean
  password?: string
}

export type ShellUserManagementApiClient<TUser extends ShellUserManagementUser = ShellUserManagementUser> = {
  createUser: (input: ShellUserManagementCreateRequest) => Promise<void>
  deleteUser: (userId: string) => Promise<void>
  listUsers: () => Promise<TUser[]>
  updateUser: (userId: string, input: ShellUserManagementUpdateRequest) => Promise<void>
}

export type ShellUserManagementCommandIds = {
  createUser: string
  deleteUser: string
  disableUser: string
  enableUser: string
  grantAdmin: string
  newUser: string
  refreshUsers: string
  resetPassword: string
  revokeAdmin: string
}

export type ShellUserManagementListCommand = {
  disabled: boolean
  disabledReason?: string
  id: string
  label: string
  userId?: string
}

export type ShellUserManagementListRow = {
  admin: boolean
  commands: ShellUserManagementListCommand[]
  enabled: boolean
  id: string
  roleLabel: string
  stateLabel: string
  username: string
}

export type ShellUserManagementListModel = {
  commands: ShellUserManagementListCommand[]
  rows: ShellUserManagementListRow[]
}

export type ShellUserManagementErrorModel = {
  isForbidden?: boolean
  message: string
}

export type UserManagementSurfaceHostProps<TUser extends ShellUserManagementUser = ShellUserManagementUser> = {
  api: ShellUserManagementApiClient<TUser>
  commandIds: ShellUserManagementCommandIds
  createListModel: (users: readonly TUser[], canManageUsers: boolean) => ShellUserManagementListModel
  currentUser: ShellUserManagementPrincipal
  description?: string
  isCurrentUserAdmin: (principal: ShellUserManagementPrincipal | null | undefined) => boolean
  nonAdminReason: string
  title?: string
  toErrorModel: (error: unknown) => ShellUserManagementErrorModel
}

type DraftUser = {
  admin: boolean
  enabled: boolean
  password: string
  username: string
}

const emptyDraft: DraftUser = {
  admin: false,
  enabled: true,
  password: '',
  username: '',
}

const stateFilterOptions = [
  { label: 'All states', value: 'all' },
  { label: 'Enabled', value: 'enabled' },
  { label: 'Disabled', value: 'disabled' },
]

const roleFilterOptions = [
  { label: 'All access levels', value: 'all' },
  { label: 'Administrators', value: 'admin' },
  { label: 'Users', value: 'user' },
]

export function UserManagementSurfaceHost<TUser extends ShellUserManagementUser>({
  api,
  commandIds,
  createListModel,
  currentUser,
  description = 'Manage user access without exposing password values after entry.',
  isCurrentUserAdmin,
  nonAdminReason,
  title = 'User management',
  toErrorModel,
}: UserManagementSurfaceHostProps<TUser>) {
  const currentUserIsAdmin = isCurrentUserAdmin(currentUser)
  const [draft, setDraft] = useState<DraftUser>(emptyDraft)
  const [error, setError] = useState<ShellUserManagementErrorModel | null>(
    currentUserIsAdmin
      ? null
      : {
          isForbidden: true,
          message: nonAdminReason,
        },
  )
  const [isLoading, setIsLoading] = useState(false)
  const [pendingCommand, setPendingCommand] = useState<string | null>(null)
  const [searchText, setSearchText] = useState('')
  const [stateFilter, setStateFilter] = useState('all')
  const [roleFilter, setRoleFilter] = useState('all')
  const [isCreateDialogOpen, setIsCreateDialogOpen] = useState(false)
  const [pendingDeleteUser, setPendingDeleteUser] = useState<ShellUserManagementListRow | null>(null)
  const [pendingResetUser, setPendingResetUser] = useState<ShellUserManagementListRow | null>(null)
  const [resetPasswordDraft, setResetPasswordDraft] = useState('')
  const [users, setUsers] = useState<TUser[]>([])

  const canManageUsers = currentUserIsAdmin && !error?.isForbidden
  const filteredUsers = useMemo(() => filterUsers(users, searchText, stateFilter, roleFilter), [roleFilter, searchText, stateFilter, users])
  const model = useMemo(() => createListModel(filteredUsers, canManageUsers), [canManageUsers, createListModel, filteredUsers])

  const loadUsers = useCallback(async () => {
    if (!currentUserIsAdmin) {
      setUsers([])
      return
    }

    setIsLoading(true)
    try {
      const nextUsers = await api.listUsers()
      setUsers(nextUsers)
      setError(null)
    } catch (loadError) {
      setError(toErrorModel(loadError))
      setUsers([])
    } finally {
      setIsLoading(false)
    }
  }, [api, currentUserIsAdmin, toErrorModel])

  useEffect(() => {
    void loadUsers()
  }, [loadUsers])

  async function runCommand(commandName: string, command: () => Promise<void>) {
    if (!canManageUsers) {
      return
    }

    setPendingCommand(commandName)
    try {
      await command()
      setError(null)
      await loadUsers()
    } catch (commandError) {
      setError(toErrorModel(commandError))
    } finally {
      setPendingCommand(null)
    }
  }

  async function handleCreateUser() {
    const input: ShellUserManagementCreateRequest = {
      admin: draft.admin,
      enabled: draft.enabled,
      password: draft.password,
      username: draft.username.trim(),
    }

    await runCommand(commandIds.createUser, async () => {
      await api.createUser(input)
      setDraft(emptyDraft)
      setIsCreateDialogOpen(false)
    })
  }

  async function handleToggleEnabled(row: ShellUserManagementListRow) {
    const commandId = row.enabled ? commandIds.disableUser : commandIds.enableUser
    await runCommand(`${commandId}:${row.id}`, () => api.updateUser(row.id, { enabled: !row.enabled }))
  }

  async function handleToggleAdmin(row: ShellUserManagementListRow) {
    const commandId = row.admin ? commandIds.revokeAdmin : commandIds.grantAdmin
    await runCommand(`${commandId}:${row.id}`, () => api.updateUser(row.id, { admin: !row.admin }))
  }

  async function handleResetPassword(row: ShellUserManagementListRow) {
    const password = resetPasswordDraft

    await runCommand(`${commandIds.resetPassword}:${row.id}`, async () => {
      await api.updateUser(row.id, { password })
      setResetPasswordDraft('')
      setPendingResetUser(null)
    })
  }

  async function confirmDeleteUser() {
    const userToDelete = pendingDeleteUser
    if (!userToDelete) {
      return
    }

    await runCommand(`${commandIds.deleteUser}:${userToDelete.id}`, async () => {
      await api.deleteUser(userToDelete.id)
      setPendingDeleteUser(null)
    })
  }

  const columns = useMemo<Array<TableColumn<ShellUserManagementListRow>>>(
    () => [
      {
        header: 'Username',
        id: 'username',
        render: (row) => (
          <div className="userAdminCellIdentity">
            <strong>{row.username}</strong>
            <span>{row.id}</span>
          </div>
        ),
      },
      { header: 'Role', id: 'roleLabel', value: 'roleLabel' },
      { header: 'Status', id: 'stateLabel', value: 'stateLabel' },
      {
        header: 'Actions',
        id: 'actions',
        render: (row) => {
          const accessCommand = row.commands.find((command) => command.id === (row.enabled ? commandIds.disableUser : commandIds.enableUser))
          const adminCommand = row.commands.find((command) => command.id === (row.admin ? commandIds.revokeAdmin : commandIds.grantAdmin))
          const resetCommand = row.commands.find((command) => command.id === commandIds.resetPassword)
          const deleteCommand = row.commands.find((command) => command.id === commandIds.deleteUser)

          return (
            <div className="userAdminRowCommands" data-row-id={row.id} data-testid="users.row.actions">
              <DropdownMenu
                label="Actions"
                items={[
                  {
                    disabled: !canManageUsers || accessCommand?.disabled || pendingCommand === `${accessCommand?.id}:${row.id}`,
                    id: accessCommand?.id ?? commandIds.disableUser,
                    label: row.enabled ? 'Disable user' : 'Enable user',
                    onSelect: () => void handleToggleEnabled(row),
                    title: accessCommand?.disabledReason,
                    variant: row.enabled ? 'destructive' : 'default',
                  },
                  {
                    disabled: !canManageUsers || adminCommand?.disabled || pendingCommand === `${adminCommand?.id}:${row.id}`,
                    id: adminCommand?.id ?? commandIds.grantAdmin,
                    label: row.admin ? 'Remove admin' : 'Make admin',
                    onSelect: () => void handleToggleAdmin(row),
                    title: adminCommand?.disabledReason,
                  },
                  {
                    disabled: !canManageUsers || resetCommand?.disabled,
                    id: resetCommand?.id ?? commandIds.resetPassword,
                    label: 'Reset password',
                    onSelect: () => {
                      setPendingResetUser(row)
                      setResetPasswordDraft('')
                    },
                    title: resetCommand?.disabledReason,
                  },
                  {
                    disabled: !canManageUsers || deleteCommand?.disabled || pendingCommand === `${commandIds.deleteUser}:${row.id}`,
                    id: deleteCommand?.id ?? commandIds.deleteUser,
                    label: 'Delete user',
                    onSelect: () => setPendingDeleteUser(row),
                    title: deleteCommand?.disabledReason,
                    variant: 'destructive',
                  },
                ]}
              />
            </div>
          )
        },
      },
    ],
    [canManageUsers, commandIds, pendingCommand],
  )

  if (!currentUserIsAdmin) {
    return (
      <section className="userAdminSurface" aria-labelledby="user-management-title" data-testid="userManagement.root">
        <header className="userAdminSurface__header">
          <div>
            <h2 id="user-management-title">{title}</h2>
            <p>{description}</p>
          </div>
        </header>
        <div className="userAdminSurface__alert" data-testid="userManagement.forbidden" role="alert">
          {nonAdminReason}
        </div>
      </section>
    )
  }

  return (
    <section className="userAdminSurface" aria-labelledby="user-management-title" data-testid="userManagement.root">
      <header className="userAdminSurface__header">
        <div>
          <h2 id="user-management-title">{title}</h2>
          <p>{description}</p>
        </div>
        <Toolbar aria-label="User management commands" density="compact">
          <span data-testid="users.refresh">
            <Button
              commandId={commandIds.refreshUsers}
              data-testid="shell.command.button"
              disabled={isLoading}
              onClick={loadUsers}
              size="sm"
              variant="secondary"
            >
              Refresh
            </Button>
          </span>
          <span data-testid="users.newUser">
            <Button
              commandId={commandIds.newUser}
              data-testid="shell.command.button"
              disabled={!canManageUsers}
              onClick={() => setIsCreateDialogOpen(true)}
              size="sm"
              variant="primary"
            >
              New user
            </Button>
          </span>
        </Toolbar>
      </header>

      {error ? (
        <div className="userAdminSurface__alert" role="alert">
          {error.message}
        </div>
      ) : null}

      <Dialog
        closeLabel="Close new-user dialog"
        data-testid="users.createDialog"
        description="Create a user using the configured user contract."
        onOpenChange={setIsCreateDialogOpen}
        open={isCreateDialogOpen}
        title="New user"
      >
        <div className="userAdminCreate" data-testid="users.newUser.form">
          <Input
            data-testid="users.newUser.username"
            disabled={!canManageUsers}
            label="Username"
            onChange={(event) => setDraft((current) => ({ ...current, username: event.target.value }))}
            required
            value={draft.username}
          />
          <Input
            data-testid="users.newUser.password"
            disabled={!canManageUsers}
            label="Initial password"
            onChange={(event) => setDraft((current) => ({ ...current, password: event.target.value }))}
            required
            type="password"
            value={draft.password}
          />
          <Checkbox
            checked={draft.enabled}
            disabled={!canManageUsers}
            label="Enabled"
            onChange={(event) => setDraft((current) => ({ ...current, enabled: event.target.checked }))}
          />
          <Checkbox
            checked={draft.admin}
            disabled={!canManageUsers}
            label="Administrator"
            onChange={(event) => setDraft((current) => ({ ...current, admin: event.target.checked }))}
          />
          <Button
            commandId={commandIds.createUser}
            data-testid="shell.command.button"
            disabled={!canManageUsers || !draft.username.trim() || !draft.password || pendingCommand === commandIds.createUser}
            onClick={() => void handleCreateUser()}
            size="sm"
            variant="primary"
          >
            Create user
          </Button>
        </div>
      </Dialog>

      <Dialog
        closeLabel="Cancel reset password"
        data-testid="users.resetDialog"
        description={
          pendingResetUser
            ? `Set a new password for ${pendingResetUser.username}. The value is submitted once and then cleared.`
            : 'Set a new password. The value is submitted once and then cleared.'
        }
        footer={
          <>
            <Button
              onClick={() => {
                setPendingResetUser(null)
                setResetPasswordDraft('')
              }}
              size="sm"
              variant="secondary"
            >
              Cancel
            </Button>
            <Button
              commandId={commandIds.resetPassword}
              data-testid="shell.command.button"
              disabled={!pendingResetUser || !resetPasswordDraft || pendingCommand === `${commandIds.resetPassword}:${pendingResetUser.id}`}
              onClick={() => pendingResetUser ? void handleResetPassword(pendingResetUser) : undefined}
              size="sm"
              variant="primary"
            >
              Reset password
            </Button>
          </>
        }
        onOpenChange={(open) => {
          if (!open) {
            setPendingResetUser(null)
            setResetPasswordDraft('')
          }
        }}
        open={Boolean(pendingResetUser)}
        title="Reset password"
      >
        <Input
          aria-label={pendingResetUser ? `New password for ${pendingResetUser.username}` : 'New password'}
          autoComplete="new-password"
          label="New password"
          onChange={(event) => setResetPasswordDraft(event.currentTarget.value)}
          type="password"
          value={resetPasswordDraft}
        />
      </Dialog>

      <Dialog
        closeLabel="Cancel delete user"
        data-testid="users.deleteDialog"
        description={
          pendingDeleteUser
            ? `Delete user ${pendingDeleteUser.username}? This cannot be undone.`
            : 'Delete user? This cannot be undone.'
        }
        footer={
          <>
            <Button
              disabled={pendingCommand === `${commandIds.deleteUser}:${pendingDeleteUser?.id}`}
              onClick={() => setPendingDeleteUser(null)}
              size="sm"
              variant="secondary"
            >
              Cancel
            </Button>
            <Button
              commandId={commandIds.deleteUser}
              data-testid="shell.command.button"
              disabled={!pendingDeleteUser || pendingCommand === `${commandIds.deleteUser}:${pendingDeleteUser.id}`}
              onClick={() => void confirmDeleteUser()}
              size="sm"
              variant="destructive"
            >
              Delete user
            </Button>
          </>
        }
        onOpenChange={(open) => {
          if (!open) {
            setPendingDeleteUser(null)
          }
        }}
        open={Boolean(pendingDeleteUser)}
        title="Delete user"
      />

      <Toolbar aria-label="User filters" className="userAdminFilters" density="compact">
        <Input
          data-testid="users.search"
          label="Search"
          onChange={(event) => setSearchText(event.currentTarget.value)}
          placeholder="Search users"
          value={searchText}
        />
        <Select
          data-testid="users.statusFilter"
          label="Status"
          onChange={(event) => setStateFilter(event.currentTarget.value)}
          options={stateFilterOptions}
          value={stateFilter}
        />
        <Select
          data-testid="users.roleFilter"
          label="Role"
          onChange={(event) => setRoleFilter(event.currentTarget.value)}
          options={roleFilterOptions}
          value={roleFilter}
        />
      </Toolbar>

      <div data-testid="users.table">
        <DataTable
          aria-label="Users"
          columns={columns}
          emptyState={isLoading ? 'Loading users...' : 'No users found.'}
          getRowId={(row) => row.id}
          rows={model.rows}
        />
      </div>
    </section>
  )
}

function filterUsers<TUser extends ShellUserManagementUser>(users: TUser[], searchText: string, stateFilter: string, roleFilter: string) {
  const normalizedSearch = searchText.trim().toLowerCase()

  return users.filter((user) => {
    if (normalizedSearch && !user.username.toLowerCase().includes(normalizedSearch)) {
      return false
    }
    if (stateFilter === 'enabled' && !user.enabled) {
      return false
    }
    if (stateFilter === 'disabled' && user.enabled) {
      return false
    }
    if (roleFilter === 'admin' && !user.admin) {
      return false
    }
    if (roleFilter === 'user' && user.admin) {
      return false
    }
    return true
  })
}
