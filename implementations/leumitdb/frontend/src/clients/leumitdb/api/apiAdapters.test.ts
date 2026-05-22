import { afterEach, describe, expect, it, vi } from 'vitest'
import { login, logout, restoreSession } from './auth'
import { listConnectionProfiles } from './connectionProfiles'
import { listMetadataSets } from './metadataCatalog'
import { listUsers } from './users'
import { listVirtualDatabases } from './virtualDatabases'

function jsonResponse(body: unknown, init: ResponseInit = {}) {
  return new Response(JSON.stringify(body), {
    headers: { 'content-type': 'application/json' },
    status: init.status ?? 200,
    ...init,
  })
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('LeumitDB frontend API adapters', () => {
  it('uses backend auth endpoints with credentials and JSON bodies', async () => {
    const fetchMock = vi.fn((input: RequestInfo | URL, _init?: RequestInit) => {
      if (String(input) === '/api/semantic-shell/csrf') {
        return jsonResponse({ headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'csrf-token' })
      }

      if (String(input) === '/api/leumitdb/commands') {
        const body = JSON.parse(String(_init?.body ?? '{}'))
        if (body.commandId === 'login') {
          return jsonResponse({
            status: 'applied',
            panel: { user: { admin: true, enabled: true, id: 'u1', username: 'admin' } },
          })
        }
        if (body.commandId === 'logout') {
          return jsonResponse({ status: 'applied' })
        }
      }

      if (String(input) === '/api/semantic-shell/me') {
        return jsonResponse({ admin: true, enabled: true, id: 'u1', username: 'admin' })
      }

      return new Response(null, { status: 204 })
    })
    vi.stubGlobal('fetch', fetchMock)

    await expect(login({ password: 'secret', username: 'admin' })).resolves.toMatchObject({
      admin: true,
      enabled: true,
      id: 'u1',
      username: 'admin',
    })
    await expect(restoreSession()).resolves.toMatchObject({ id: 'u1', username: 'admin' })
    await expect(logout()).resolves.toBeUndefined()

    expect(fetchMock).toHaveBeenCalledWith('/api/semantic-shell/csrf', expect.objectContaining({ credentials: 'include' }))
    expect(fetchMock).toHaveBeenCalledWith(
      '/api/leumitdb/commands',
      expect.objectContaining({
        body: JSON.stringify({
          commandId: 'login',
          kind: 'apply',
          payload: { password: 'secret', username: 'admin' },
          source: 'frontend.auth.login',
        }),
        credentials: 'include',
        method: 'POST',
      }),
    )
    const loginHeaders = fetchMock.mock.calls.find(([url]) => url === '/api/leumitdb/commands')?.[1]?.headers
    expect(loginHeaders).toBeInstanceOf(Headers)
    expect((loginHeaders as Headers).get('X-XSRF-TOKEN')).toBe('csrf-token')
    expect(fetchMock).toHaveBeenCalledWith('/api/semantic-shell/me', expect.objectContaining({ credentials: 'include' }))
    expect(fetchMock).toHaveBeenCalledWith(
      '/api/leumitdb/commands',
      expect.objectContaining({ credentials: 'include', method: 'POST' }),
    )
  })

  it('maps source backend user contract shape to user-management view models', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(() =>
        jsonResponse([
          { admin: true, enabled: true, id: 'admin-id', username: 'admin' },
          { admin: false, enabled: false, id: 'reader-id', username: 'reader' },
        ]),
      ),
    )

    await expect(listUsers()).resolves.toEqual([
      { admin: true, enabled: true, id: 'admin-id', username: 'admin' },
      { admin: false, enabled: false, id: 'reader-id', username: 'reader' },
    ])
  })

  it('calls typed product resource endpoints instead of generated placeholder DTOs', async () => {
    const fetchMock = vi.fn((input: RequestInfo | URL) => {
      switch (String(input)) {
        case '/api/leumitdb/connection-profiles':
          return jsonResponse([])
        case '/api/leumitdb/catalog/sets':
          return jsonResponse([])
        case '/api/leumitdb/vdb/databases':
          return jsonResponse([])
        default:
          throw new Error(`Unexpected request ${String(input)}`)
      }
    })
    vi.stubGlobal('fetch', fetchMock)

    await expect(listConnectionProfiles()).resolves.toEqual([])
    await expect(listMetadataSets()).resolves.toEqual([])
    await expect(listVirtualDatabases()).resolves.toEqual([])

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/leumitdb/connection-profiles',
      expect.objectContaining({ credentials: 'include' }),
    )
    expect(fetchMock).toHaveBeenCalledWith('/api/leumitdb/catalog/sets', expect.objectContaining({ credentials: 'include' }))
    expect(fetchMock).toHaveBeenCalledWith('/api/leumitdb/vdb/databases', expect.objectContaining({ credentials: 'include' }))
  })
})
