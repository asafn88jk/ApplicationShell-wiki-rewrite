import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import React from 'react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { ProductShell } from './ProductShell'

const adminUser = {
  admin: true,
  enabled: true,
  id: 'admin-id',
  username: 'admin',
}

const nonAdminUser = {
  admin: false,
  enabled: true,
  id: 'analyst-id',
  username: 'analyst',
}

function jsonResponse(body: unknown, init: ResponseInit = {}) {
  return new Response(JSON.stringify(body), {
    headers: { 'content-type': 'application/json' },
    status: init.status ?? 200,
    ...init,
  })
}

function installProductFetchMock() {
  let connectionProfiles = [
    {
      activeRuntimeConnection: false,
      defaultSchema: 'CLAIMS',
      host: 'prod-as400.local',
      ibmiUsername: 'LEUMITAPP',
      id: 'profile-prod',
      name: 'PROD-AS400',
      passwordSet: true,
      tlsEnabled: true,
    },
  ]

  const fetchMock = vi.fn((input: RequestInfo | URL, init?: RequestInit) => {
    const method = (init?.method ?? 'GET').toUpperCase()
    const path = String(input)

    if (path === '/api/semantic-shell/csrf') {
      return jsonResponse({ headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'csrf-token' })
    }

    if (path === '/api/semantic-shell/users') {
      return jsonResponse([{ admin: true, enabled: true, id: 'admin-id', username: 'admin' }])
    }

    if (path === '/api/leumitdb/commands' && method === 'POST') {
      const command = JSON.parse(String(init?.body ?? '{}'))
      switch (command.commandId) {
        case 'updateConnectionProfile': {
          const { profileId, ...update } = command.payload ?? {}
          connectionProfiles = connectionProfiles.map((profile) =>
            profile.id === profileId
              ? {
                  ...profile,
                  ...update,
                  passwordSet: update.ibmiPassword ? true : profile.passwordSet,
                }
              : profile,
          )
          return jsonResponse({ panel: { profile: connectionProfiles.find((profile) => profile.id === profileId) }, status: 'applied' })
        }
        case 'commands.ibmi.connection.test':
          return jsonResponse({ panel: { operation: connectionOperation('TEST', 'Connection test passed for PROD-AS400.') }, status: 'applied' })
        case 'connectConnectionProfile':
          return jsonResponse({
            panel: {
              activeRuntimeConnection: { connectionProfileId: 'profile-prod', connectionProfileName: 'PROD-AS400', userId: 'admin-id', username: 'admin' },
              operation: connectionOperation('CONNECT', 'Runtime connection switched to PROD-AS400.'),
            },
            status: 'applied',
          })
        case 'deleteConnectionProfile':
          connectionProfiles = connectionProfiles.filter((profile) => profile.id !== command.payload?.profileId)
          return jsonResponse({ status: 'applied' })
        case 'disconnectConnectionProfile':
          return jsonResponse({ status: 'applied' })
        default:
          throw new Error(`Unexpected command ${command.commandId}`)
      }
    }

    if (path === '/api/leumitdb/connection-profiles' && method === 'GET') {
      return jsonResponse(connectionProfiles)
    }

    if (path === '/api/leumitdb/connection-profiles/profile-prod' && method === 'PUT') {
      const update = JSON.parse(String(init?.body ?? '{}'))
      connectionProfiles = connectionProfiles.map((profile) =>
        profile.id === 'profile-prod'
          ? {
              ...profile,
              ...update,
              passwordSet: update.ibmiPassword ? true : profile.passwordSet,
            }
          : profile,
      )
      return jsonResponse(connectionProfiles[0])
    }

    if (path === '/api/leumitdb/connection-profiles/profile-prod/test' && method === 'POST') {
      return jsonResponse({
        action: 'TEST',
        defaultSchema: 'CLAIMS',
        diagnosticsTarget: 'connections.diagnostics.profile-prod',
        elapsedMs: 25,
        errorCode: null,
        effectiveJdbcProperties: { access: 'read only', password: '<redacted>', secure: 'true' },
        effectiveJdbcUrl: 'jdbc:as400://prod-as400.local:9471/CLAIMS',
        finishedAt: '2026-05-21T08:00:00Z',
        host: 'prod-as400.local',
        ibmiUsername: 'LEUMITAPP',
        logs: [{ id: 'log-1', level: 'success', message: 'JT400 validation succeeded', source: 'jt400', timestamp: '2026-05-21T08:00:00Z' }],
        message: 'Connection test passed for PROD-AS400.',
        operationId: 'op-test-profile-prod',
        profileId: 'profile-prod',
        profileName: 'PROD-AS400',
        startedAt: '2026-05-21T08:00:00Z',
        status: 'SUCCEEDED',
        steps: [{ elapsedMs: 25, finishedAt: '2026-05-21T08:00:00Z', message: 'JDBC validation succeeded', phase: 'validation', startedAt: '2026-05-21T08:00:00Z', status: 'SUCCEEDED' }],
        success: true,
        tlsEnabled: true,
      })
    }

    if (path === '/api/leumitdb/connection-profiles/profile-prod/connect' && method === 'POST') {
      return jsonResponse({
        activeRuntimeConnection: { connectionProfileId: 'profile-prod', connectionProfileName: 'PROD-AS400', userId: 'admin-id', username: 'admin' },
        operation: {
          action: 'CONNECT',
          defaultSchema: 'CLAIMS',
          diagnosticsTarget: 'connections.diagnostics.profile-prod',
          elapsedMs: 25,
          errorCode: null,
          effectiveJdbcProperties: { access: 'read only', password: '<redacted>', secure: 'true' },
          effectiveJdbcUrl: 'jdbc:as400://prod-as400.local:9471/CLAIMS',
          finishedAt: '2026-05-21T08:00:00Z',
          host: 'prod-as400.local',
          ibmiUsername: 'LEUMITAPP',
          logs: [{ id: 'log-1', level: 'success', message: 'JT400 validation succeeded', source: 'jt400', timestamp: '2026-05-21T08:00:00Z' }],
          message: 'Runtime connection switched to PROD-AS400.',
          operationId: 'op-connect-profile-prod',
          profileId: 'profile-prod',
          profileName: 'PROD-AS400',
          startedAt: '2026-05-21T08:00:00Z',
          status: 'SUCCEEDED',
          steps: [{ elapsedMs: 25, finishedAt: '2026-05-21T08:00:00Z', message: 'JDBC validation succeeded', phase: 'validation', startedAt: '2026-05-21T08:00:00Z', status: 'SUCCEEDED' }],
          success: true,
          tlsEnabled: true,
        },
      })
    }

    if (path === '/api/leumitdb/catalog/sets') {
      return jsonResponse([])
    }

    if (path === '/api/leumitdb/vdb/databases') {
      return jsonResponse([])
    }

    throw new Error(`Unexpected ${method} request ${path}`)
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

function connectionOperation(action: 'TEST' | 'CONNECT', message: string) {
  return {
    action,
    defaultSchema: 'CLAIMS',
    diagnosticsTarget: 'connections.diagnostics.profile-prod',
    elapsedMs: 25,
    errorCode: null,
    effectiveJdbcProperties: { access: 'read only', password: '<redacted>', secure: 'true' },
    effectiveJdbcUrl: 'jdbc:as400://prod-as400.local:9471/CLAIMS',
    finishedAt: '2026-05-21T08:00:00Z',
    host: 'prod-as400.local',
    ibmiUsername: 'LEUMITAPP',
    logs: [{ id: 'log-1', level: 'success', message: 'JT400 validation succeeded', source: 'jt400', timestamp: '2026-05-21T08:00:00Z' }],
    message,
    operationId: `op-${action.toLowerCase()}-profile-prod`,
    profileId: 'profile-prod',
    profileName: 'PROD-AS400',
    startedAt: '2026-05-21T08:00:00Z',
    status: 'SUCCEEDED',
    steps: [{ elapsedMs: 25, finishedAt: '2026-05-21T08:00:00Z', message: 'JDBC validation succeeded', phase: 'validation', startedAt: '2026-05-21T08:00:00Z', status: 'SUCCEEDED' }],
    success: true,
    tlsEnabled: true,
  }
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('ProductShell SemanticWorkbench integration', () => {
  it('mounts semantic shell regions and three LeumitDB activities without production text navigation', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    expect(await screen.findByTestId('shell.app')).toBeInTheDocument()
    expect(screen.getByTestId('shell.topBar')).toHaveTextContent('LeumitDB')
    expect(screen.getByTestId('shell.activityBar')).toBeInTheDocument()
    expect(screen.getByTestId('shell.explorerPane')).toBeInTheDocument()
    expect(screen.getByTestId('shell.editorArea')).toBeInTheDocument()
    expect(screen.getByTestId('shell.panel')).toBeInTheDocument()
    expect(screen.getByTestId('shell.overlayHost')).toBeInTheDocument()
    expect(screen.queryByRole('navigation', { name: 'Product activities' })).not.toBeInTheDocument()

    await waitFor(() => {
      expect(screen.getAllByTestId('shell.activity.button').map((button) => button.getAttribute('data-activity-id'))).toEqual([
        'connections.activity',
        'metadataCatalog.activity',
        'virtualDatabases.activity',
      ])
    })
  })

  it('opens shell-owned user management from the admin-only top-bar icon', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    expect(await screen.findByTestId('shell.currentUserMenu.button')).toHaveTextContent('admin')
    expect(screen.queryByRole('button', { name: 'Management' })).not.toBeInTheDocument()

    fireEvent.click(screen.getByTestId('shell.userManagement.button'))

    expect(await screen.findByTestId('shell.userManagement.overlay')).toBeInTheDocument()
    expect(await screen.findByTestId('userManagement.root')).toBeInTheDocument()
    expect(screen.getByTestId('shell.editorArea')).not.toHaveTextContent('User management')
  })

  it('hides shell-owned user management for non-administrators', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={nonAdminUser} onLogout={vi.fn()} />)

    expect(await screen.findByTestId('shell.currentUserMenu.button')).toHaveTextContent('analyst')
    expect(screen.queryByTestId('shell.userManagement.button')).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Management' })).not.toBeInTheDocument()
  })

  it('defaults Connections to the first profile shell surface and scopes panel tabs', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    fireEvent.click(await screen.findByRole('button', { name: 'Connections' }))

    const editor = await screen.findByTestId('shell.editorArea')
    await waitFor(() => {
      expect(within(editor).getByTestId('editor-surface')).toHaveAttribute(
        'data-surface-id',
        'connectionProfile.form:profile-prod',
      )
    })
    expect(editor).toHaveTextContent('Connection profile: PROD-AS400')
    expect(within(editor).getByRole('group', { name: 'Profile' })).toBeInTheDocument()
    expect(within(editor).getByLabelText('Name *')).toHaveValue('PROD-AS400')
    expect(within(editor).getByLabelText('Default schema')).toHaveValue('CLAIMS')
    expect(editor).toHaveTextContent('Effective JDBC URL')
    expect(editor).toHaveTextContent('jdbc:as400://prod-as400.local:9471/CLAIMS')
    expect(editor).not.toHaveTextContent('Create IBM i connection profiles')

    const explorer = screen.getByTestId('shell.explorerPane')
    expect(within(explorer).getByRole('treeitem', { name: 'Connection profiles' })).toBeInTheDocument()
    expect(within(explorer).getByRole('treeitem', { name: /PROD-AS400/ })).toHaveAttribute('aria-selected', 'true')

    const panel = screen.getByTestId('shell.panel')
    expect(within(panel).getByRole('tab', { name: 'Connection Log' })).toBeInTheDocument()
    expect(within(panel).queryByRole('tab', { name: 'Preview Results' })).not.toBeInTheDocument()
    expect(within(panel).queryByRole('tab', { name: 'Field Ranges' })).not.toBeInTheDocument()
  })

  it('routes connection profile context menu and editor command bar through shared command IDs', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    fireEvent.click(await screen.findByRole('button', { name: 'Connections' }))
    const profileNode = await screen.findByRole('treeitem', { name: /PROD-AS400/ })
    fireEvent.click(profileNode)

    const editor = screen.getByTestId('shell.editorArea')
    expect(within(editor).getByRole('button', { name: 'Test' })).toHaveAttribute('data-command-id', 'commands.ibmi.connection.test')
    expect(within(editor).getByRole('button', { name: 'Connect' })).toHaveAttribute('data-command-id', 'connectConnectionProfile')
    expect(within(editor).getByRole('button', { name: 'Disconnect' })).toHaveAttribute(
      'data-command-id',
      'disconnectConnectionProfile',
    )
    expect(within(editor).getByRole('button', { name: 'Delete' })).toHaveAttribute('data-command-id', 'deleteConnectionProfile')

    fireEvent.contextMenu(profileNode, { clientX: 42, clientY: 64 })

    const menu = await screen.findByRole('menu')
    expect(within(menu).getByRole('menuitem', { name: 'Test' })).toHaveAttribute('data-command-id', 'commands.ibmi.connection.test')
    expect(within(menu).getByRole('menuitem', { name: 'Connect' })).toHaveAttribute(
      'data-command-id',
      'connectConnectionProfile',
    )
    expect(within(menu).getByRole('menuitem', { name: /Disconnect/ })).toHaveAttribute(
      'data-command-id',
      'disconnectConnectionProfile',
    )
    expect(within(menu).getByRole('menuitem', { name: 'Delete' })).toHaveAttribute('data-command-id', 'deleteConnectionProfile')
  })

  it('allows selected connection profiles to be edited and saved without forcing password re-entry', async () => {
    const fetchMock = installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    fireEvent.click(await screen.findByRole('button', { name: 'Connections' }))
    fireEvent.click(await screen.findByRole('treeitem', { name: /PROD-AS400/ }))

    const editor = screen.getByTestId('shell.editorArea')
    expect(within(editor).getByLabelText(/Name/)).toHaveValue('PROD-AS400')
    expect(within(editor).getByLabelText(/Host/)).toHaveValue('prod-as400.local')
    expect(within(editor).getByLabelText('Default schema')).toHaveValue('CLAIMS')
    expect(within(editor).getByLabelText(/IBM i username/)).toHaveValue('LEUMITAPP')
    expect(within(editor).getByLabelText('IBM i password')).toHaveValue('')
    expect(editor).toHaveTextContent('Connection profile: PROD-AS400')
    expect(editor).toHaveTextContent('Effective JDBC URL')
    expect(editor).toHaveTextContent('jdbc:as400://prod-as400.local:9471/CLAIMS')
    expect(editor).toHaveTextContent('Uses port 9471; unchecked uses 8471')

    const saveButton = within(editor).getByRole('button', { name: 'Save' })
    expect(saveButton).toBeDisabled()

    fireEvent.change(within(editor).getByLabelText(/Host/), { target: { value: 'pub400.com' } })
    expect(saveButton).not.toBeDisabled()
    fireEvent.click(saveButton)

    await waitFor(() => {
      expect(fetchMock).toHaveBeenCalledWith(
        '/api/leumitdb/commands',
        expect.objectContaining({ method: 'POST' }),
      )
    })

    const updateCall = fetchMock.mock.calls.find(
      ([path, init]) => {
        if (String(path) !== '/api/leumitdb/commands' || init?.method !== 'POST') {
          return false
        }
        return JSON.parse(String(init.body ?? '{}')).commandId === 'updateConnectionProfile'
      },
    )
    expect(JSON.parse(String(updateCall?.[1]?.body)).payload).toEqual({ host: 'pub400.com', profileId: 'profile-prod' })
    expect(JSON.parse(String(updateCall?.[1]?.body)).payload).not.toHaveProperty('ibmiPassword')

    await waitFor(() => {
      expect(within(editor).getByLabelText(/Host/)).toHaveValue('pub400.com')
    })
  })


  it('opens a connection operation dialog for Test and preserves JT400 output in the panel', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    fireEvent.click(await screen.findByRole('button', { name: 'Connections' }))
    fireEvent.click(await screen.findByRole('treeitem', { name: /PROD-AS400/ }))

    const editor = screen.getByTestId('shell.editorArea')
    fireEvent.click(within(editor).getByRole('button', { name: 'Test' }))

    const dialog = await screen.findByTestId('shell.operationDialog')
    expect(dialog).toHaveAttribute('role', 'dialog')
    expect(dialog).toHaveTextContent('TEST')
    expect(dialog).toHaveTextContent('PROD-AS400')
    expect(dialog).toHaveTextContent('JT400 validation succeeded')
    expect(dialog).toHaveTextContent('password: <redacted>')
    expect(dialog).not.toHaveTextContent('plain-secret')

    const panel = screen.getByTestId('shell.panel')
    expect(within(panel).getByText('Connection Log')).toBeInTheDocument()
    expect(within(panel).getByText(/Connection test passed for PROD-AS400/)).toBeInTheDocument()
  })

  it('opens a connection operation dialog for Connect and records the runtime switch', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    fireEvent.click(await screen.findByRole('button', { name: 'Connections' }))
    fireEvent.click(await screen.findByRole('treeitem', { name: /PROD-AS400/ }))

    const editor = screen.getByTestId('shell.editorArea')
    fireEvent.click(within(editor).getByRole('button', { name: 'Connect' }))

    const dialog = await screen.findByTestId('shell.operationDialog')
    expect(dialog).toHaveTextContent('CONNECT')
    expect(dialog).toHaveTextContent('Runtime connection switched to PROD-AS400')
    expect(screen.getByTestId('shell.panel')).toHaveTextContent('Runtime connection switched to PROD-AS400')
  })

  it('hides unavailable Function Packs and does not expose Management users as an activity', async () => {
    installProductFetchMock()

    render(<ProductShell currentUser={adminUser} onLogout={vi.fn()} />)

    expect(screen.queryByRole('button', { name: 'Function Packs' })).not.toBeInTheDocument()

    expect(screen.queryByRole('button', { name: 'Management' })).not.toBeInTheDocument()
    expect(screen.queryByRole('treeitem', { name: 'Users' })).not.toBeInTheDocument()

    fireEvent.click(await screen.findByTestId('shell.userManagement.button'))
    expect(await screen.findByTestId('userManagement.root')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Refresh' })).toHaveAttribute('data-command-id', 'shell.users.refresh')
    expect(screen.getByRole('button', { name: 'New user' })).toHaveAttribute('data-command-id', 'shell.users.new')
  })
})
