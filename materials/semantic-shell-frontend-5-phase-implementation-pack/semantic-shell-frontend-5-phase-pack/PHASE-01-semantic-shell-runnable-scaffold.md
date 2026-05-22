# Phase 1 — Make SemanticShell Runnable

Anchor commit: `4c14242e433854a03ffd3824ca98773b53cc28c2`  
Target branch: `feat/semantic-shell-frontend-mvp`  
Agent lane: `frontend-shell-scaffold`

## Goal

Create the executable `ApplicationShell/frontend` Vite React package and render the SemanticShell frame with static fixture state.

## Scope

This phase creates the runtime frontend package and core shell frame only. It does not implement product backend integration, generated code, full surface hosts, or LeumitDB data loaders.

## Allowed files

```text
ApplicationShell/frontend/package.json
ApplicationShell/frontend/index.html
ApplicationShell/frontend/vite.config.ts
ApplicationShell/frontend/tsconfig.json
ApplicationShell/frontend/tsconfig.node.json
ApplicationShell/frontend/src/main.tsx
ApplicationShell/frontend/src/App.tsx
ApplicationShell/frontend/src/styles/globals.css
ApplicationShell/frontend/src/semantic-shell/index.ts
ApplicationShell/frontend/src/semantic-shell/app/AppShell.tsx
ApplicationShell/frontend/src/semantic-shell/components/TopBar.tsx
ApplicationShell/frontend/src/semantic-shell/components/ActivityBar.tsx
ApplicationShell/frontend/src/semantic-shell/components/ExplorerPane.tsx
ApplicationShell/frontend/src/semantic-shell/components/EditorArea.tsx
ApplicationShell/frontend/src/semantic-shell/components/SecondarySideBar.tsx
ApplicationShell/frontend/src/semantic-shell/components/Panel.tsx
ApplicationShell/frontend/src/semantic-shell/components/OverlayHost.tsx
ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.tsx
ApplicationShell/frontend/src/semantic-shell/components/CommandBar.tsx
ApplicationShell/frontend/src/semantic-shell/components/ContextMenuHost.tsx
ApplicationShell/frontend/src/semantic-shell/components/StatusToastHost.tsx
ApplicationShell/frontend/src/semantic-shell/state/shellStore.ts
ApplicationShell/frontend/src/semantic-shell/state/selectionTypes.ts
ApplicationShell/frontend/src/semantic-shell/state/fixtureShellState.ts
ApplicationShell/frontend/src/semantic-shell/theme/theme.css
ApplicationShell/frontend/src/semantic-shell/theme/themeTokens.ts
ApplicationShell/frontend/src/semantic-shell/theme/ThemeProvider.tsx
ApplicationShell/frontend/src/semantic-shell/theme/useSurfaceTheme.ts
ApplicationShell/frontend/src/semantic-shell/ui/utils.ts
ApplicationShell/frontend/src/semantic-shell/ui/button.tsx
ApplicationShell/frontend/src/semantic-shell/ui/icon-button.tsx
ApplicationShell/frontend/src/semantic-shell/ui/toolbar.tsx
ApplicationShell/frontend/src/semantic-shell/ui/status-badge.tsx
ApplicationShell/frontend/src/semantic-shell/ui/empty-state.tsx
ApplicationShell/frontend/src/semantic-shell/ui/progress.tsx
ApplicationShell/frontend/src/semantic-shell/test/renderWithShell.tsx
ApplicationShell/frontend/src/semantic-shell/components/AppShell.test.tsx
ApplicationShell/frontend/src/semantic-shell/components/ExplorerPane.test.tsx
ApplicationShell/frontend/src/semantic-shell/components/SecondarySideBar.test.tsx
ApplicationShell/frontend/src/semantic-shell/theme/themeContract.test.ts
```

## Forbidden files

```text
docs/specs/**
ApplicationShell/_archive/**
ApplicationShell/backend/**
ApplicationShell/LeumitDB/**
ApplicationShell/frontend/src/leumitdb/**
ApplicationShell/frontend/src/generated/**
```

## Implementation steps

### Step 1 — Create frontend package

Create `ApplicationShell/frontend/package.json` with these scripts:

```json
{
  "scripts": {
    "dev": "vite",
    "build": "tsc --noEmit && vite build",
    "typecheck": "tsc --noEmit",
    "lint": "eslint .",
    "test": "vitest run"
  }
}
```

Add Vite, React, TypeScript, Vitest, Testing Library, ESLint, Tailwind-compatible PostCSS dependencies, and React plugin dependencies. Pin ordinary semver ranges in package.json. Do not add backend dependencies.

### Step 2 — Create Vite entry

Create `index.html`, `vite.config.ts`, `tsconfig.json`, `tsconfig.node.json`, `src/main.tsx`, and `src/App.tsx`.

`src/App.tsx` renders `AppShell` inside `ThemeProvider`.

### Step 3 — Create shell state

Create `selectionTypes.ts` with product-neutral types:

```ts
export type ActivityId = string
export type NodeKind = string
export type NodeId = string

export type PrimarySelection = {
  activityId: ActivityId
  nodeKind: NodeKind
  nodeId: NodeId
}

export type SecondarySelection = {
  kind: string
  id: string
  parent: PrimarySelection
}

export type ShellLayoutState = {
  explorerWidth: number
  secondaryWidth: number
  panelHeight: number
  panelOpen: boolean
  secondaryOpen: boolean
}
```

Create `shellStore.ts` with shell UI state only: active activity, primary selection, secondary selection, layout, panel open state, overlay open state. Do not store server objects in shell store.

### Step 4 — Create theme foundation

Create `themeTokens.ts`, `theme.css`, `ThemeProvider.tsx`, and `useSurfaceTheme.ts`.

Implement:

```ts
export type ThemeState = {
  colorMode: 'light' | 'dark' | 'system'
  resolvedColorMode: 'light' | 'dark'
  density: 'regular' | 'compact'
}
```

Expose CSS variables from `theme.css`:

```text
--background
--foreground
--muted
--muted-foreground
--border
--input
--ring
--primary
--primary-foreground
--secondary
--secondary-foreground
--destructive
--destructive-foreground
--accent
--accent-foreground
--panel
--panel-foreground
--surface
--surface-foreground
--selection
--selection-foreground
```

Add shell sizing variables:

```text
--shell-topbar-height
--shell-activitybar-width
--shell-explorer-width-default
--shell-secondary-width-default
--shell-panel-height-default
--tree-row-height
--table-row-height
--control-height-sm
--control-height-md
```

### Step 5 — Create primitive wrappers

Create only minimal wrappers needed for the shell frame:

- `button.tsx`
- `icon-button.tsx`
- `toolbar.tsx`
- `status-badge.tsx`
- `empty-state.tsx`
- `progress.tsx`

All wrappers consume CSS variables and approved variants. Do not import product modules.

### Step 6 — Create shell frame

Implement `AppShell.tsx` with fixed regions:

```text
TopBar
ActivityBar
ExplorerPane
EditorArea
SecondarySideBar
Panel
OverlayHost
StatusToastHost
```

Use CSS grid or flex layout. Keep the frame product-neutral.

### Step 7 — Create static fixture state

Create `fixtureShellState.ts` with two sample activities and a small tree. Use this only to render the shell. Do not import LeumitDB.

### Step 8 — Add tests

Add tests that verify:

- `AppShell` renders all regions.
- `ExplorerPane` renders active activity nodes.
- `EditorArea` renders an empty or unsupported state when no surface host exists.
- `SecondarySideBar` hides without secondary selection.
- ThemeProvider toggles light/dark CSS variables.

## Commands

```bash
pnpm --dir ApplicationShell/frontend install
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend build
```

## Acceptance criteria

- `pnpm --dir ApplicationShell/frontend build` passes.
- `pnpm --dir ApplicationShell/frontend test` passes.
- App renders a shell frame with TopBar, ActivityBar, ExplorerPane, EditorArea, SecondarySideBar host area, Panel host area, OverlayHost, and StatusToastHost.
- No file under `ApplicationShell/frontend/src/semantic-shell/**` imports from `ApplicationShell/frontend/src/leumitdb/**`.
- No product-specific terms appear in SemanticShell runtime source.
- No raw Radix/shadcn imports exist outside `ApplicationShell/frontend/src/semantic-shell/ui/**`.
- No backend fetch client exists in this phase.

## Handoff outputs

Create a phase handoff note at:

```text
ApplicationShell/frontend/src/semantic-shell/test/PHASE-01-HANDOFF.md
```

Include:

- commands run;
- test results;
- created files;
- known limitations;
- exact unsupported states still rendered by placeholder UI.
