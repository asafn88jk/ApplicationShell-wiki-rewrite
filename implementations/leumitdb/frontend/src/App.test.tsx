import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import React from 'react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { App } from './main'

const adminUser = {
  admin: true,
  enabled: true,
  id: 'admin-id',
  username: 'admin',
}

function jsonResponse(body: unknown, init: ResponseInit = {}) {
  return new Response(JSON.stringify(body), {
    headers: { 'content-type': 'application/json' },
    status: init.status ?? 200,
    ...init,
  })
}

function noContentResponse() {
  return new Response(null, { status: 204 })
}

function installFetchMock(resolver: (input: RequestInfo | URL, init?: RequestInit) => Response | Promise<Response>) {
  const fetchMock = vi.fn(resolver)
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

beforeEach(() => {
  vi.restoreAllMocks()
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('authenticated product shell', () => {
  it('restores session from /me and mounts registered product activities', async () => {
    const fetchMock = installFetchMock((input, _init) => {
      const url = String(input)

      if (url === '/api/semantic-shell/me') {
        return jsonResponse(adminUser)
      }

      if (url === '/api/semantic-shell/users') {
        return jsonResponse([adminUser])
      }

      if (url === '/api/leumitdb/connection-profiles') {
        return jsonResponse([])
      }

      if (url === '/api/leumitdb/catalog/sets') {
        return jsonResponse([])
      }

      if (url === '/api/leumitdb/vdb/databases') {
        return jsonResponse([])
      }

      throw new Error(`Unexpected request ${url}`)
    })

    render(<App />)

    expect(await screen.findByTestId('shell.app')).toBeInTheDocument()
    expect(screen.queryByTestId('product-blocked-root')).not.toBeInTheDocument()
    expect(screen.queryByText(/debug probe/i)).not.toBeInTheDocument()

    const navigation = screen.getByTestId('shell.activityBar')
    expect(within(navigation).getByRole('button', { name: 'Connections' })).toBeInTheDocument()
    expect(within(navigation).getByRole('button', { name: 'Metadata Catalog' })).toBeInTheDocument()
    expect(within(navigation).getByRole('button', { name: 'Virtual Databases' })).toBeInTheDocument()
    expect(within(navigation).queryByRole('button', { name: 'Management' })).not.toBeInTheDocument()

    expect(fetchMock).toHaveBeenCalledWith('/api/semantic-shell/me', expect.objectContaining({ credentials: 'include' }))
  })

  it('shows login for unauthenticated users and logs in through the backend adapter', async () => {
    const fetchMock = installFetchMock((input, init) => {
      const url = String(input)

      if (url === '/api/semantic-shell/me') {
        return jsonResponse({ errorCode: 'USER_INVALID_LOGIN', message: 'Missing session' }, { status: 401 })
      }

      if (url === '/api/semantic-shell/csrf') {
        return jsonResponse({ headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'csrf-token' })
      }

      if (url === '/api/leumitdb/commands') {
        const body = JSON.parse(String(init?.body ?? '{}'))
        if (body.commandId === 'login') {
          expect(init?.method).toBe('POST')
          expect(body.payload).toEqual({ password: 'secret', username: 'admin' })
          expect((init?.headers as Headers).get('X-XSRF-TOKEN')).toBe('csrf-token')
          return jsonResponse({ panel: { user: adminUser }, status: 'applied' })
        }
        if (body.commandId === 'logout') {
          return jsonResponse({ status: 'applied' })
        }
      }

      if (url === '/api/semantic-shell/login') {
        expect(init?.method).toBe('POST')
        expect(init?.body).toBe(JSON.stringify({ password: 'secret', username: 'admin' }))
        expect((init?.headers as Headers).get('X-XSRF-TOKEN')).toBe('csrf-token')
        return jsonResponse({ user: adminUser })
      }

      if (url === '/api/semantic-shell/users') {
        return jsonResponse([adminUser])
      }

      return jsonResponse([])
    })

    render(<App />)

    expect(await screen.findByRole('heading', { name: 'Sign in to LeumitDB' })).toBeInTheDocument()

    fireEvent.change(screen.getByLabelText('Username'), { target: { value: 'admin' } })
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'secret' } })
    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }))

    expect(await screen.findByTestId('shell.app')).toBeInTheDocument()
    expect(screen.getByText('admin')).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledWith('/api/leumitdb/commands', expect.objectContaining({ credentials: 'include' }))
  })

  it('logs out through /logout and clears protected UI', async () => {
    installFetchMock((input, init) => {
      const url = String(input)

      if (url === '/api/semantic-shell/me') {
        return jsonResponse(adminUser)
      }

      if (url === '/api/semantic-shell/csrf') {
        return jsonResponse({ headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'csrf-token' })
      }

      if (url === '/api/leumitdb/commands') {
        const body = JSON.parse(String(init?.body ?? '{}'))
        if (body.commandId === 'logout') {
          return jsonResponse({ status: 'applied' })
        }
      }

      if (url === '/api/semantic-shell/logout') {
        return noContentResponse()
      }

      if (url === '/api/semantic-shell/users') {
        return jsonResponse([adminUser])
      }

      return jsonResponse([])
    })

    render(<App />)

    expect(await screen.findByTestId('shell.app')).toBeInTheDocument()
    fireEvent.click(screen.getByTestId('shell.currentUserMenu.button'))
    fireEvent.click(screen.getByRole('menuitem', { name: 'Sign out' }))

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: 'Sign in to LeumitDB' })).toBeInTheDocument()
    })
    expect(screen.queryByTestId('shell.app')).not.toBeInTheDocument()
  })

  it('loads activity data through adapters and shows empty states without hardcoded fixtures', async () => {
    installFetchMock((input) => {
      const url = String(input)

      if (url === '/api/semantic-shell/me') {
        return jsonResponse(adminUser)
      }

      if (url === '/api/semantic-shell/users') {
        return jsonResponse([adminUser])
      }

      if (url === '/api/leumitdb/connection-profiles') {
        return jsonResponse([])
      }

      if (url === '/api/leumitdb/catalog/sets') {
        return jsonResponse([])
      }

      if (url === '/api/leumitdb/vdb/databases') {
        return jsonResponse([])
      }

      throw new Error(`Unexpected request ${url}`)
    })

    render(<App />)

    const navigation = await screen.findByTestId('shell.activityBar')

    fireEvent.click(within(navigation).getByRole('button', { name: 'Connections' }))
    expect(await screen.findByRole('heading', { name: 'Connections' })).toBeInTheDocument()
    expect(screen.getByTestId('shell.explorerPane')).toBeInTheDocument()

    fireEvent.click(within(navigation).getByRole('button', { name: 'Metadata Catalog' }))
    expect(await screen.findByRole('heading', { name: 'Metadata Catalog' })).toBeInTheDocument()

    fireEvent.click(within(navigation).getByRole('button', { name: 'Virtual Databases' }))
    expect(await screen.findByRole('heading', { name: 'Virtual Databases' })).toBeInTheDocument()
    expect(screen.queryByText('ClaimsMart')).not.toBeInTheDocument()
  })

  it('exposes backend-backed create actions instead of dead empty activity screens', async () => {
    let connectionProfileCreated = false
    let metadataSetCreated = false
    let virtualDatabaseCreated = false

    installFetchMock((input, init) => {
      const url = String(input)

      if (url === '/api/semantic-shell/me') {
        return jsonResponse(adminUser)
      }

      if (url === '/api/semantic-shell/users') {
        return jsonResponse([adminUser])
      }

      if (url === '/api/semantic-shell/csrf') {
        return jsonResponse({ headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'csrf-token' })
      }

      if (url === '/api/leumitdb/commands') {
        const command = JSON.parse(String(init?.body ?? '{}'))
        expect((init?.headers as Headers).get('X-XSRF-TOKEN')).toBe('csrf-token')
        switch (command.commandId) {
          case 'createConnectionProfile':
            expect(command.payload).toMatchObject({
              defaultSchema: 'LDBFIX',
              host: 'ibmi.example.test',
              ibmiPassword: 'secret',
              ibmiUsername: 'QPGMR',
              name: 'IBM i DEV',
              tlsEnabled: true,
            })
            connectionProfileCreated = true
            return jsonResponse({
              panel: {
                profile: {
                  activeRuntimeConnection: false,
                  defaultSchema: 'LDBFIX',
                  host: 'ibmi.example.test',
                  ibmiUsername: 'QPGMR',
                  id: 'profile-dev',
                  name: 'IBM i DEV',
                  passwordSet: true,
                  tlsEnabled: true,
                },
              },
              status: 'applied',
            })
          case 'createMetadataSet':
            expect(command.payload).toMatchObject({ displayName: 'Claims L0', name: 'claims_l0' })
            metadataSetCreated = true
            return jsonResponse({
              panel: {
                metadataSet: {
                  createdAt: '2026-05-21T00:00:00Z',
                  description: null,
                  displayName: 'Claims L0',
                  id: 'catalog-claims',
                  inputs: [],
                  members: [],
                  name: 'claims_l0',
                  setKind: 'DEFAULT',
                  updatedAt: '2026-05-21T00:00:00Z',
                },
              },
              status: 'applied',
            })
          case 'commands.ibmi.vdb.create':
            expect(command.payload).toMatchObject({ displayName: 'Claims VDB', name: 'claims_vdb' })
            virtualDatabaseCreated = true
            return jsonResponse({
              panel: {
                database: {
                  createdAt: '2026-05-21T00:00:00Z',
                  description: null,
                  displayName: 'Claims VDB',
                  id: 'vdb-claims',
                  modelVersion: 1,
                  name: 'claims_vdb',
                  schemas: [],
                  updatedAt: '2026-05-21T00:00:00Z',
                },
              },
              status: 'applied',
            })
          default:
            throw new Error(`Unexpected command ${command.commandId}`)
        }
      }

      if (url === '/api/leumitdb/connection-profiles' && init?.method === 'POST') {
        expect((init.headers as Headers).get('X-XSRF-TOKEN')).toBe('csrf-token')
        expect(JSON.parse(String(init.body))).toMatchObject({
          defaultSchema: 'LDBFIX',
          host: 'ibmi.example.test',
          ibmiPassword: 'secret',
          ibmiUsername: 'QPGMR',
          name: 'IBM i DEV',
          tlsEnabled: true,
        })
        connectionProfileCreated = true
        return jsonResponse(
          {
            activeRuntimeConnection: false,
            defaultSchema: 'LDBFIX',
            host: 'ibmi.example.test',
            ibmiUsername: 'QPGMR',
            id: 'profile-dev',
            name: 'IBM i DEV',
            passwordSet: true,
            tlsEnabled: true,
          },
          { status: 201 },
        )
      }

      if (url === '/api/leumitdb/connection-profiles') {
        return jsonResponse(
          connectionProfileCreated
            ? [
                {
                  activeRuntimeConnection: false,
                  defaultSchema: 'LDBFIX',
                  host: 'ibmi.example.test',
                  ibmiUsername: 'QPGMR',
                  id: 'profile-dev',
                  name: 'IBM i DEV',
                  passwordSet: true,
                  tlsEnabled: true,
                },
              ]
            : [],
        )
      }

      if (url === '/api/leumitdb/catalog/sets' && init?.method === 'POST') {
        expect((init.headers as Headers).get('X-XSRF-TOKEN')).toBe('csrf-token')
        expect(JSON.parse(String(init.body))).toMatchObject({ displayName: 'Claims L0', name: 'claims_l0' })
        metadataSetCreated = true
        return jsonResponse(
          {
            createdAt: '2026-05-21T00:00:00Z',
            description: null,
            displayName: 'Claims L0',
            id: 'catalog-claims',
            inputs: [],
            members: [],
            name: 'claims_l0',
            setKind: 'DEFAULT',
            updatedAt: '2026-05-21T00:00:00Z',
          },
          { status: 201 },
        )
      }

      if (url === '/api/leumitdb/catalog/sets') {
        return jsonResponse(
          metadataSetCreated
            ? [
                {
                  createdAt: '2026-05-21T00:00:00Z',
                  description: null,
                  displayName: 'Claims L0',
                  id: 'catalog-claims',
                  inputs: [],
                  members: [],
                  name: 'claims_l0',
                  setKind: 'DEFAULT',
                  updatedAt: '2026-05-21T00:00:00Z',
                },
              ]
            : [],
        )
      }

      if (url === '/api/leumitdb/vdb/databases' && init?.method === 'POST') {
        expect((init.headers as Headers).get('X-XSRF-TOKEN')).toBe('csrf-token')
        expect(JSON.parse(String(init.body))).toMatchObject({ displayName: 'Claims VDB', name: 'claims_vdb' })
        virtualDatabaseCreated = true
        return jsonResponse(
          {
            createdAt: '2026-05-21T00:00:00Z',
            description: null,
            displayName: 'Claims VDB',
            id: 'vdb-claims',
            modelVersion: 1,
            name: 'claims_vdb',
            schemas: [],
            updatedAt: '2026-05-21T00:00:00Z',
          },
          { status: 201 },
        )
      }

      if (url === '/api/leumitdb/vdb/databases') {
        return jsonResponse(
          virtualDatabaseCreated
            ? [
                {
                  createdAt: '2026-05-21T00:00:00Z',
                  description: null,
                  displayName: 'Claims VDB',
                  id: 'vdb-claims',
                  modelVersion: 1,
                  name: 'claims_vdb',
                  schemas: [],
                  updatedAt: '2026-05-21T00:00:00Z',
                },
              ]
            : [],
        )
      }

      throw new Error(`Unexpected request ${url}`)
    })

    render(<App />)

    const navigation = await screen.findByTestId('shell.activityBar')

    fireEvent.click(within(navigation).getByRole('button', { name: 'Connections' }))
    expect(await screen.findByRole('button', { name: /create profile/i })).toBeInTheDocument()
    fireEvent.change(screen.getByLabelText(/Name/), { target: { value: 'IBM i DEV' } })
    fireEvent.change(screen.getByLabelText(/Host/), { target: { value: 'ibmi.example.test' } })
    fireEvent.change(screen.getByLabelText('Default schema'), { target: { value: 'LDBFIX' } })
    fireEvent.change(screen.getByLabelText(/IBM i username/), { target: { value: 'QPGMR' } })
    fireEvent.change(screen.getByLabelText('IBM i password'), { target: { value: 'secret' } })
    fireEvent.click(screen.getByRole('button', { name: /create profile/i }))
    expect(await screen.findByText('IBM i DEV')).toBeInTheDocument()

    fireEvent.click(within(navigation).getByRole('button', { name: 'Metadata Catalog' }))
    expect(await screen.findByRole('button', { name: /create set/i })).toBeInTheDocument()
    fireEvent.change(screen.getByLabelText('Set name'), { target: { value: 'claims_l0' } })
    fireEvent.change(screen.getByLabelText('Display name'), { target: { value: 'Claims L0' } })
    fireEvent.click(screen.getByRole('button', { name: /create set/i }))
    await waitFor(() => expect(metadataSetCreated).toBe(true))

    fireEvent.click(within(navigation).getByRole('button', { name: 'Virtual Databases' }))
    expect(await screen.findByRole('button', { name: /create vdb/i })).toBeInTheDocument()
    fireEvent.change(screen.getByLabelText('Database name'), { target: { value: 'claims_vdb' } })
    fireEvent.change(screen.getByLabelText('Display name'), { target: { value: 'Claims VDB' } })
    fireEvent.click(screen.getByRole('button', { name: /create vdb/i }))
    await waitFor(() => expect(virtualDatabaseCreated).toBe(true))
  })
})
