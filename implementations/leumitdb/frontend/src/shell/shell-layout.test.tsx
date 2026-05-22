import { render, screen, within } from '@testing-library/react'
import { describe, expect, it, vi, afterEach } from 'vitest'
import React from 'react'
import { App } from '../main'

function jsonResponse(body: unknown) {
  return new Response(JSON.stringify(body), { headers: { 'content-type': 'application/json' }, status: 200 })
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('product shell layout', () => {
  it('mounts the authenticated shell instead of the blocked root', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn((input: RequestInfo | URL) => {
        if (String(input) === '/api/semantic-shell/me') {
          return jsonResponse({ admin: true, enabled: true, id: 'admin-id', username: 'admin' })
        }
        if (String(input) === '/api/semantic-shell/users') {
          return jsonResponse([])
        }
        return jsonResponse([])
      }),
    )

    render(<App />)

    const shell = await screen.findByTestId('shell.app')
    const navigation = within(shell).getByTestId('shell.activityBar')

    expect(screen.queryByTestId('product-blocked-root')).not.toBeInTheDocument()
    expect(within(navigation).getByRole('button', { name: 'Virtual Databases' })).toBeInTheDocument()
    expect(within(navigation).getByRole('button', { name: 'Virtual Databases' })).not.toHaveAttribute('aria-current', 'page')
  })
})
