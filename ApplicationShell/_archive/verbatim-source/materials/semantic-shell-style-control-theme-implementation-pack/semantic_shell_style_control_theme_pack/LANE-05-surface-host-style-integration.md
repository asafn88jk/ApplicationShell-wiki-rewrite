---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 05 — Surface Host Style Integration

## Mission

Wire the shell theme and primitive wrappers into the reusable SemanticShell surface hosts so form, table, code, and graph surfaces use one visual system.

## Dependencies

```text
Requires: LANE 01, LANE 02, LANE 03, LANE 04
Unblocks: LANE 06
```

## Allowed files

```text
ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/code/codeSurfaceTheme.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphTheme.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/**/*.test.tsx
ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
```

## Shared surface host API

Create `surfaceTypes.ts` with:

```ts
export type EditorSurfaceKind = 'form-details' | 'table' | 'code' | 'graph'

export type SurfaceHostState =
  | { kind: 'loading' }
  | { kind: 'empty'; message: string }
  | { kind: 'unsupported'; message: string }
  | { kind: 'ready' }
  | { kind: 'error'; message: string }

export type SurfaceHostProps<TModel = unknown> = {
  surfaceId: string
  surfaceKind: EditorSurfaceKind
  model: TModel | null
  state: SurfaceHostState
  dirty: boolean
  validationIssues: ValidationIssue[]
  commandDispatcher: CommandDispatcher
  onSecondarySelectionChange(next: SecondarySelection | null): void
}
```

Use actual generated or hand-maintained imported types when available. Keep this type product-neutral.

## SurfaceHostShell requirements

`SurfaceHostShell` must render:

```text
loading state
empty state
unsupported state
error state
dirty indicator
validation issue summary
surface command bar slot
surface body slot
```

It must use only shell primitive wrappers.

## Host requirements

### FormDetailsSurfaceHost

```text
- use shell Input, Select, Switch, Checkbox, Button, StatusBadge;
- use CSS variables for error, focus, border, background;
- emit field secondary selection.
```

### TableSurfaceHost

```text
- use shell Table primitives;
- use --table-row-height or density token;
- require valuePath for each editable column;
- emit row/cell secondary selection.
```

### CodeSurfaceHost

```text
- create CodeMirror theme extension from shell CSS variables;
- map diagnostics to code ranges;
- use shell command bar for Save/Validate/Run/Compile;
- do not expose raw CodeMirror state outside host boundaries.
```

### GraphSurfaceHost

```text
- create React Flow theme adapter from shell CSS variables;
- map selected node/edge/area to secondary selection;
- dispatch graph authoring and layout changes through declared commands or layout-only change handlers;
- product node/edge render adapters receive constrained props only.
```

## Tests

```text
TEST-surface-host-shell-loading-empty-error
TEST-form-host-uses-shell-primitives
TEST-table-host-row-cell-secondary-selection
TEST-code-host-theme-extension-created-from-css-variables
TEST-graph-host-selection-bridge
TEST-surface-host-no-raw-radix-imports
TEST-surface-host-no-direct-fetch
```

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend test -- semantic-shell/surfaces
```

## Acceptance criteria

```text
- All surface hosts consume theme through ThemeProvider/useSurfaceTheme.
- All surface hosts render through shell primitive wrappers or narrowly allowed host package APIs.
- CodeMirror theme is derived from shell CSS variables.
- React Flow graph styling is derived from shell CSS variables and style hints.
- Style-boundary lint passes.
```

## Handoff outputs

```text
- surface host API summary;
- screenshots or component test output for each state;
- known host gaps for later product work.
```
