import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'

export type ThemeColorMode = 'light' | 'dark' | 'system'
export type ResolvedThemeColorMode = 'light' | 'dark'
export type ThemeDensity = 'regular' | 'compact'
export type ThemeAccent = 'blue' | 'green' | 'amber' | 'red' | 'neutral'

export type ShellAppearanceSettings = {
  accent: ThemeAccent
  colorMode: ThemeColorMode
  density: ThemeDensity
  editorFontSize: number
  highContrastBorders: boolean
  reducedMotion: boolean
  uiFontSize: number
}

export type ThemeState = ShellAppearanceSettings & {
  resolvedColorMode: ResolvedThemeColorMode
}

export type SurfaceThemeContext = {
  cssVariables: Record<string, string>
  density: ThemeDensity
  setAccent: (accent: ThemeAccent) => void
  setColorMode: (colorMode: ThemeColorMode) => void
  setDensity: (density: ThemeDensity) => void
  setEditorFontSize: (fontSize: number) => void
  setHighContrastBorders: (enabled: boolean) => void
  setReducedMotion: (enabled: boolean) => void
  setUiFontSize: (fontSize: number) => void
  theme: ThemeState
  updateAppearance: (nextSettings: Partial<ShellAppearanceSettings>) => void
}

type ThemeProviderProps = {
  children: ReactNode
  rootElement?: HTMLElement | null
}

const DARK_MEDIA_QUERY = '(prefers-color-scheme: dark)'
const APPEARANCE_STORAGE_KEY = 'semantic-shell.appearance.v1'

const DEFAULT_APPEARANCE_SETTINGS: ShellAppearanceSettings = {
  accent: 'blue',
  colorMode: 'system',
  density: 'compact',
  editorFontSize: 13,
  highContrastBorders: false,
  reducedMotion: false,
  uiFontSize: 13,
}

const CSS_VARIABLES: Record<string, string> = {
  '--accent': 'var(--shell-focus)',
  '--accent-foreground': 'var(--shell-text)',
  '--background': 'var(--shell-bg)',
  '--border': 'var(--shell-border)',
  '--destructive': 'var(--shell-danger)',
  '--destructive-foreground': 'var(--shell-danger-foreground)',
  '--foreground': 'var(--shell-text)',
  '--input': 'var(--shell-border-strong)',
  '--muted': 'var(--shell-surface-muted)',
  '--muted-foreground': 'var(--shell-muted)',
  '--panel': 'var(--shell-surface)',
  '--panel-foreground': 'var(--shell-text)',
  '--primary': 'var(--shell-primary)',
  '--primary-foreground': 'var(--shell-primary-foreground)',
  '--ring': 'var(--shell-focus)',
  '--secondary': 'var(--shell-surface-muted)',
  '--secondary-foreground': 'var(--shell-text)',
  '--selection': 'var(--shell-selection)',
  '--selection-foreground': 'var(--shell-text)',
  '--surface': 'var(--shell-surface)',
  '--surface-foreground': 'var(--shell-text)',
}

function getSystemColorMode(): ResolvedThemeColorMode {
  if (typeof window === 'undefined' || !window.matchMedia) {
    return 'dark'
  }

  return window.matchMedia(DARK_MEDIA_QUERY).matches ? 'dark' : 'light'
}

function resolveColorMode(colorMode: ThemeColorMode, systemColorMode: ResolvedThemeColorMode) {
  return colorMode === 'system' ? systemColorMode : colorMode
}

function readStoredAppearance(): ShellAppearanceSettings {
  if (typeof window === 'undefined' || !window.localStorage) {
    return DEFAULT_APPEARANCE_SETTINGS
  }

  try {
    const stored = window.localStorage.getItem(APPEARANCE_STORAGE_KEY)
    if (!stored) {
      return DEFAULT_APPEARANCE_SETTINGS
    }

    return normalizeAppearance(JSON.parse(stored) as Partial<ShellAppearanceSettings>)
  } catch {
    return DEFAULT_APPEARANCE_SETTINGS
  }
}

function normalizeAppearance(settings: Partial<ShellAppearanceSettings>): ShellAppearanceSettings {
  return {
    accent: isThemeAccent(settings.accent) ? settings.accent : DEFAULT_APPEARANCE_SETTINGS.accent,
    colorMode: isThemeColorMode(settings.colorMode) ? settings.colorMode : DEFAULT_APPEARANCE_SETTINGS.colorMode,
    density: isThemeDensity(settings.density) ? settings.density : DEFAULT_APPEARANCE_SETTINGS.density,
    editorFontSize: clampFontSize(settings.editorFontSize, DEFAULT_APPEARANCE_SETTINGS.editorFontSize),
    highContrastBorders: normalizeBoolean(settings.highContrastBorders, DEFAULT_APPEARANCE_SETTINGS.highContrastBorders),
    reducedMotion: normalizeBoolean(settings.reducedMotion, DEFAULT_APPEARANCE_SETTINGS.reducedMotion),
    uiFontSize: clampFontSize(settings.uiFontSize, DEFAULT_APPEARANCE_SETTINGS.uiFontSize),
  }
}

function isThemeColorMode(value: unknown): value is ThemeColorMode {
  return value === 'light' || value === 'dark' || value === 'system'
}

function isThemeAccent(value: unknown): value is ThemeAccent {
  return value === 'blue' || value === 'green' || value === 'amber' || value === 'red' || value === 'neutral'
}

function isThemeDensity(value: unknown): value is ThemeDensity {
  return value === 'compact' || value === 'regular'
}

function clampFontSize(value: unknown, fallback: number) {
  return typeof value === 'number' && Number.isFinite(value) ? Math.min(20, Math.max(11, value)) : fallback
}

function normalizeBoolean(value: unknown, fallback: boolean) {
  return typeof value === 'boolean' ? value : fallback
}

const ThemeContext = createContext<SurfaceThemeContext | null>(null)

export function ThemeProvider({ children, rootElement }: ThemeProviderProps) {
  const [appearance, setAppearance] = useState<ShellAppearanceSettings>(readStoredAppearance)
  const [systemColorMode, setSystemColorMode] = useState<ResolvedThemeColorMode>(getSystemColorMode)

  useEffect(() => {
    if (typeof window === 'undefined' || !window.matchMedia) {
      return undefined
    }

    const mediaQuery = window.matchMedia(DARK_MEDIA_QUERY)
    const onChange = () => setSystemColorMode(mediaQuery.matches ? 'dark' : 'light')

    mediaQuery.addEventListener('change', onChange)
    return () => mediaQuery.removeEventListener('change', onChange)
  }, [])

  const resolvedColorMode = resolveColorMode(appearance.colorMode, systemColorMode)

  useEffect(() => {
    if (typeof window === 'undefined' || !window.localStorage) {
      return
    }

    window.localStorage.setItem(APPEARANCE_STORAGE_KEY, JSON.stringify(appearance))
  }, [appearance])

  useEffect(() => {
    const target = rootElement ?? document.documentElement

    target.dataset.theme = resolvedColorMode
    target.dataset.colorMode = appearance.colorMode
    target.dataset.density = appearance.density
    target.dataset.accent = appearance.accent
    target.dataset.reducedMotion = String(appearance.reducedMotion)
    target.dataset.highContrastBorders = String(appearance.highContrastBorders)
    target.style.colorScheme = resolvedColorMode
    target.style.setProperty('--shell-ui-font-size', `${appearance.uiFontSize}px`)
    target.style.setProperty('--shell-editor-font-size', `${appearance.editorFontSize}px`)
  }, [appearance, resolvedColorMode, rootElement])

  const updateAppearance = useCallback((nextSettings: Partial<ShellAppearanceSettings>) => {
    setAppearance((current) => normalizeAppearance({ ...current, ...nextSettings }))
  }, [])

  const value = useMemo<SurfaceThemeContext>(
    () => ({
      cssVariables: CSS_VARIABLES,
      density: appearance.density,
      setAccent: (accent) => updateAppearance({ accent }),
      setColorMode: (colorMode) => updateAppearance({ colorMode }),
      setDensity: (density) => updateAppearance({ density }),
      setEditorFontSize: (editorFontSize) => updateAppearance({ editorFontSize }),
      setHighContrastBorders: (highContrastBorders) => updateAppearance({ highContrastBorders }),
      setReducedMotion: (reducedMotion) => updateAppearance({ reducedMotion }),
      setUiFontSize: (uiFontSize) => updateAppearance({ uiFontSize }),
      theme: {
        ...appearance,
        resolvedColorMode,
      },
      updateAppearance,
    }),
    [appearance, resolvedColorMode, updateAppearance],
  )

  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>
}

export function useTheme() {
  const context = useContext(ThemeContext)

  if (!context) {
    throw new Error('useTheme must be used inside ThemeProvider')
  }

  return context
}
