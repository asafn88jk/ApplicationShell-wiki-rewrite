import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import React from 'react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { App } from '../main'
import { SettingsModal } from './settings'
import { ThemeProvider, useTheme } from './theme'

const APPEARANCE_STORAGE_KEY = 'semantic-shell.appearance.v1'

function createMemoryStorage(): Storage {
  const values = new Map<string, string>()

  return {
    clear: () => values.clear(),
    getItem: (key) => values.get(key) ?? null,
    key: (index) => Array.from(values.keys())[index] ?? null,
    get length() {
      return values.size
    },
    removeItem: (key) => {
      values.delete(key)
    },
    setItem: (key, value) => {
      values.set(key, value)
    },
  }
}

function jsonResponse(body: unknown) {
  return new Response(JSON.stringify(body), { headers: { 'content-type': 'application/json' }, status: 200 })
}

beforeEach(() => {
  Object.defineProperty(window, 'localStorage', {
    configurable: true,
    value: createMemoryStorage(),
  })
})

afterEach(() => {
  window.localStorage.clear()
  document.documentElement.removeAttribute('data-theme')
  document.documentElement.removeAttribute('data-color-mode')
  document.documentElement.removeAttribute('data-density')
  document.documentElement.removeAttribute('data-accent')
  document.documentElement.removeAttribute('data-reduced-motion')
  document.documentElement.removeAttribute('data-high-contrast-borders')
  vi.unstubAllGlobals()
})

function ThemeProbe() {
  const { theme } = useTheme()

  return <output data-testid="theme-state">{JSON.stringify(theme)}</output>
}

describe('product root theme safety', () => {
  it('does not show legacy debug probe text or settings overlay by default', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn((input: RequestInfo | URL) => {
        if (String(input) === '/api/semantic-shell/me') {
          return jsonResponse({ admin: true, enabled: true, id: 'admin-id', username: 'admin' })
        }
        return jsonResponse([])
      }),
    )

    render(<App />)

    expect(await screen.findByTestId('shell.app')).toBeInTheDocument()
    expect(screen.queryByText('No secondary selection')).not.toBeInTheDocument()
    expect(screen.queryByText('No surface change')).not.toBeInTheDocument()
    expect(screen.queryByRole('dialog', { name: 'Settings' })).not.toBeInTheDocument()
    expect(screen.queryByTestId('shell.settingsOverlay.backdrop')).not.toBeInTheDocument()
  })
})

describe('SemanticShell appearance provider', () => {
  it('applies default appearance to the shell root and persists the complete v1 contract', async () => {
    const rootElement = document.createElement('div')

    render(
      <ThemeProvider rootElement={rootElement}>
        <ThemeProbe />
      </ThemeProvider>,
    )

    await waitFor(() => expect(rootElement).toHaveAttribute('data-density', 'compact'))

    expect(rootElement).toHaveAttribute('data-color-mode', 'system')
    expect(rootElement).toHaveAttribute('data-accent', 'blue')
    expect(rootElement).toHaveAttribute('data-reduced-motion', 'false')
    expect(rootElement).toHaveAttribute('data-high-contrast-borders', 'false')
    expect(rootElement.style.getPropertyValue('--shell-ui-font-size')).toBe('13px')
    expect(rootElement.style.getPropertyValue('--shell-editor-font-size')).toBe('13px')
    expect(JSON.parse(screen.getByTestId('theme-state').textContent ?? '{}')).toMatchObject({
      accent: 'blue',
      colorMode: 'system',
      density: 'compact',
      editorFontSize: 13,
      highContrastBorders: false,
      reducedMotion: false,
      uiFontSize: 13,
    })
    expect(JSON.parse(window.localStorage.getItem(APPEARANCE_STORAGE_KEY) ?? '{}')).toMatchObject({
      accent: 'blue',
      colorMode: 'system',
      density: 'compact',
      editorFontSize: 13,
      highContrastBorders: false,
      reducedMotion: false,
      uiFontSize: 13,
    })
  })

  it('ignores malformed or unknown stored appearance values', async () => {
    window.localStorage.setItem(
      APPEARANCE_STORAGE_KEY,
      JSON.stringify({
        accent: 'purple',
        colorMode: 'sepia',
        density: 'spacious',
        editorFontSize: 'large',
        highContrastBorders: 1,
        reducedMotion: 'yes',
        uiFontSize: 100,
      }),
    )

    const rootElement = document.createElement('div')

    render(
      <ThemeProvider rootElement={rootElement}>
        <ThemeProbe />
      </ThemeProvider>,
    )

    await waitFor(() => expect(rootElement).toHaveAttribute('data-density', 'compact'))
    expect(JSON.parse(screen.getByTestId('theme-state').textContent ?? '{}')).toMatchObject({
      accent: 'blue',
      colorMode: 'system',
      density: 'compact',
      editorFontSize: 13,
      highContrastBorders: false,
      reducedMotion: false,
      uiFontSize: 20,
    })
  })

  it('settings dialog exposes every required appearance control and updates runtime attributes', async () => {
    const rootElement = document.createElement('div')
    const onClose = vi.fn()

    render(
      <ThemeProvider rootElement={rootElement}>
        <SettingsModal onClose={onClose} />
      </ThemeProvider>,
    )

    fireEvent.change(screen.getByTestId('shell.settings.appearance.colorMode'), { target: { value: 'light' } })
    fireEvent.change(screen.getByTestId('shell.settings.appearance.density'), { target: { value: 'regular' } })
    fireEvent.change(screen.getByTestId('shell.settings.appearance.accent'), { target: { value: 'red' } })
    fireEvent.change(screen.getByTestId('shell.settings.appearance.uiFontSize'), { target: { value: '16' } })
    fireEvent.change(screen.getByTestId('shell.settings.appearance.editorFontSize'), { target: { value: '15' } })
    fireEvent.click(screen.getByTestId('shell.settings.appearance.reducedMotion'))
    fireEvent.click(screen.getByTestId('shell.settings.appearance.highContrastBorders'))

    await waitFor(() => expect(rootElement).toHaveAttribute('data-density', 'regular'))
    expect(rootElement).toHaveAttribute('data-theme', 'light')
    expect(rootElement).toHaveAttribute('data-color-mode', 'light')
    expect(rootElement).toHaveAttribute('data-density', 'regular')
    expect(rootElement).toHaveAttribute('data-accent', 'red')
    expect(rootElement).toHaveAttribute('data-reduced-motion', 'true')
    expect(rootElement).toHaveAttribute('data-high-contrast-borders', 'true')
    expect(rootElement.style.getPropertyValue('--shell-ui-font-size')).toBe('16px')
    expect(rootElement.style.getPropertyValue('--shell-editor-font-size')).toBe('15px')
    expect(JSON.parse(window.localStorage.getItem(APPEARANCE_STORAGE_KEY) ?? '{}')).toMatchObject({
      accent: 'red',
      colorMode: 'light',
      density: 'regular',
      editorFontSize: 15,
      highContrastBorders: true,
      reducedMotion: true,
      uiFontSize: 16,
    })
  })
})
