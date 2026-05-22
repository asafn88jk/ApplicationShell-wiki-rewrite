---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 02 — ThemeProvider, Settings Theme UI, and Token Table

## Mission

Implement shell-owned theme state, theme CSS variables, ThemeProvider, surface theme hook, and SettingsModal theme tab.

## Dependencies

```text
Requires: LANE 01
Unblocks: LANE 03, LANE 04, LANE 05, LANE 06
```

## Allowed files

```text
ApplicationShell/frontend/src/semantic-shell/theme/themeTypes.ts
ApplicationShell/frontend/src/semantic-shell/theme/themeTokens.ts
ApplicationShell/frontend/src/semantic-shell/theme/theme.css
ApplicationShell/frontend/src/semantic-shell/theme/ThemeProvider.tsx
ApplicationShell/frontend/src/semantic-shell/theme/useTheme.ts
ApplicationShell/frontend/src/semantic-shell/theme/useSurfaceTheme.ts
ApplicationShell/frontend/src/semantic-shell/theme/themeStorage.ts
ApplicationShell/frontend/src/semantic-shell/theme/ThemeProvider.test.tsx
ApplicationShell/frontend/src/semantic-shell/settings/SettingsModal.tsx
ApplicationShell/frontend/src/semantic-shell/settings/ThemeSettingsTab.tsx
ApplicationShell/frontend/src/semantic-shell/settings/SettingsModal.test.tsx
ApplicationShell/SemanticShell/04-contracts/theme-contract/open-gaps.md
ApplicationShell/SemanticShell/05-frontend/theme-system.md
ApplicationShell/SemanticShell/05-frontend/settings-modal.md
ApplicationShell/SemanticShell/05-frontend/resources/theme/token-table.md
```

## Required type model

Implement exact runtime types:

```ts
export type ThemeColorMode = 'light' | 'dark' | 'system'
export type ResolvedColorMode = 'light' | 'dark'
export type ThemeDensity = 'regular' | 'compact'

export type ThemeState = {
  colorMode: ThemeColorMode
  resolvedColorMode: ResolvedColorMode
  density: ThemeDensity
}

export type SurfaceThemeContext = {
  theme: ThemeState
  cssVariables: Record<string, string>
  density: ThemeDensity
}
```

## Required token table

Define these token groups in `themeTokens.ts` and `theme.css`:

```text
base: --background, --foreground, --muted, --muted-foreground, --border, --input, --ring
semantic: --primary, --primary-foreground, --secondary, --secondary-foreground, --destructive, --destructive-foreground, --accent, --accent-foreground
surface: --panel, --panel-foreground, --surface, --surface-foreground, --selection, --selection-foreground
layout: --shell-topbar-height, --shell-activitybar-width, --shell-explorer-width-default, --shell-secondary-width-default, --shell-panel-height-default
control: --control-height-xs, --control-height-sm, --control-height-md, --control-padding-x-sm, --control-padding-x-md
text: --shell-font-family, --shell-font-size, --shell-line-height, --shell-font-size-small, --shell-line-height-small
shape: --shell-radius-xs, --shell-radius-sm, --shell-radius-md
z-index: --z-overlay, --z-toast
```

All values must exist for light and dark modes. Compact density must set control/tree/table row heights and padding values.

## Required behavior

```text
- ThemeProvider owns theme state.
- ThemeProvider resolves `system` using `window.matchMedia('(prefers-color-scheme: dark)')`.
- ThemeProvider writes `data-theme="light|dark"` and `data-density="regular|compact"` on the app root element.
- ThemeProvider exposes `useTheme()` and `useSurfaceTheme()`.
- SettingsModal renders ThemeSettingsTab as the first tab.
- ThemeSettingsTab exposes Light, Dark, System, Regular, and Compact controls.
- Theme settings persist in localStorage under `semantic-shell.theme.v1`.
```

## CSS rules

```text
- Theme CSS variables live only in `semantic-shell/theme/theme.css`.
- No component file defines repeated color values.
- Component classes reference CSS variables or Tailwind utilities that resolve to CSS variables.
- Product code does not import `theme.css` directly.
```

## Tests

Create tests covering:

```text
TEST-theme-default-system-resolves
TEST-theme-light-dark-toggle-updates-root-attributes
TEST-theme-surface-context-exposes-css-variables
TEST-theme-settings-tab-renders-first
TEST-theme-density-compact-updates-root-attribute
TEST-theme-local-storage-roundtrip
```

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test -- ThemeProvider SettingsModal
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
```

## Acceptance criteria

```text
- ThemeState matches the existing theme contract schema.
- SettingsModal opens through OverlayHost path after lane 03 creates dialog wrappers; before lane 03, it renders as a controlled component test.
- `theme-contract/open-gaps.md` no longer lists undefined compact-density spacing values.
- No LeumitDB file defines a ThemeProvider.
- No product file imports `theme.css`.
```

## Handoff outputs

```text
- ThemeProvider API summary;
- token table summary;
- screenshots or test output for light, dark, and compact states;
- remaining theme gaps, limited to implementation follow-up only.
```
