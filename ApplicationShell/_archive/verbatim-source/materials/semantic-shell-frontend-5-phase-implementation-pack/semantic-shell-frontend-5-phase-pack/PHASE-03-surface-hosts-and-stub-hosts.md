# Phase 3 — Implement SurfaceHostShell and Built-In Surface Hosts

Anchor commit: `4c14242e433854a03ffd3824ca98773b53cc28c2`  
Target branch: `feat/semantic-shell-frontend-mvp`  
Agent lane: `frontend-surface-hosts`

## Goal

Implement the shell-owned editor surface host runtime: registry lookup, common host frame, and built-in form/table/code/graph hosts with fixture-backed behavior.

## Scope

This phase implements host structure and stub rendering. It does not implement full CodeMirror SQL language services, full React Flow authoring, or backend data persistence.

## Allowed files

```text
ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/form/formTypes.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/table/tableTypes.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/code/codeSurfaceProfiles.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/code/codeTypes.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSurfaceTypes.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphAdapters.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSelectionBridge.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphChangeDispatcher.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.test.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
```

## Forbidden files

```text
docs/specs/**
ApplicationShell/_archive/**
ApplicationShell/backend/**
ApplicationShell/frontend/src/leumitdb/**
ApplicationShell/frontend/src/generated/**
```

## Implementation steps

### Step 1 — Define surface runtime types

Create `surfaceTypes.ts` with:

```ts
export type EditorSurfaceKind = 'form-details' | 'table' | 'code' | 'graph'

export type SurfaceContext = {
  activityId: string
  primarySelection: PrimarySelection
  secondarySelection?: SecondarySelection | null
  surfaceBindingId: string
  surfaceVariantId?: string
  dirty: boolean
}

export type SurfaceHostProps<TModel = unknown> = {
  context: SurfaceContext
  model: TModel | null
  loading: boolean
  error: Error | null
  validationIssues: ValidationIssue[]
  dispatchCommand: CommandDispatcher
  setSecondarySelection(selection: SecondarySelection | null): void
}
```

### Step 2 — Implement host registry

Create `SurfaceHostRegistry.ts` with deterministic duplicate-host rejection and missing-host lookup behavior.

Register built-ins:

```ts
form-details -> FormDetailsSurfaceHost
table -> TableSurfaceHost
code -> CodeSurfaceHost
graph -> GraphSurfaceHost
```

### Step 3 — Implement `SurfaceHostShell`

`SurfaceHostShell` owns:

- loading state;
- empty state;
- unsupported state;
- error state;
- dirty state;
- validation summary;
- command placement container;
- common focus region.

It receives child content from built-in hosts.

### Step 4 — Implement `EditorSurfaceHost`

`EditorSurfaceHost` resolves:

```text
primary selection
  -> node class
  -> editor surface set
  -> active variant
  -> surface binding
  -> surface host kind
```

Render unsupported surface when a registry lookup fails.

Implement variant switch behavior:

- keep primary selection;
- clear secondary selection unless explicit mapping exists;
- block switch when current variant is dirty and user has not saved/discarded/cancelled.

Use a minimal confirmation prompt for dirty variant state.

### Step 5 — Implement form host

`FormDetailsSurfaceHost` renders:

- text fields;
- boolean fields;
- read-only fields;
- validation messages by JSON pointer;
- command bar slot.

Use shell primitive wrappers only.

### Step 6 — Implement table host

`TableSurfaceHost` renders:

- column headers;
- rows;
- row selection;
- cell selection;
- basic sort;
- filter input;
- row command menu hook;
- secondary selection on row/cell focus.

Use value paths. Tests must fail a column with no value path.

### Step 7 — Implement code host

`CodeSurfaceHost` renders a controlled text area or CodeMirror if dependencies are available. Keep lifecycle isolated inside the host. Expose:

- text;
- dirty flag;
- diagnostics list;
- save/validate command buttons;
- secondary selection for diagnostics/ranges.

If CodeMirror dependency is not present, use a semantic text host wrapper and leave the CodeMirror wiring behind `codeSurfaceProfiles.ts`.

### Step 8 — Implement graph host

`GraphSurfaceHost` renders a minimal graph host. If React Flow dependency is available, use React Flow. If not, render an SVG/static graph projection with the same selection/change API.

Implement:

- node selection;
- edge selection;
- area selection if present;
- selection bridge to secondary selection;
- layout change dispatch seam;
- render adapter prop boundary.

No backend mutations occur from graph gestures; gestures create command requests or layout changes.

### Step 9 — Tests

Add tests for:

- registered hosts resolve correctly;
- unknown host renders unsupported surface;
- each host renders loading/empty/error/success;
- table row/cell selection emits secondary selection;
- graph node/edge selection emits secondary selection;
- code diagnostic selection emits secondary selection;
- dirty variant switch prompts before switch.

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
```

## Acceptance criteria

- `SurfaceHostRegistry` rejects duplicate host kinds.
- `EditorSurfaceHost` renders every built-in host kind from a fixture binding.
- `SurfaceHostShell` wraps all built-in hosts.
- Secondary selection is emitted only by active surface host.
- Secondary selection clears on primary selection change.
- Secondary selection clears on variant change unless explicit mapping exists.
- No host imports product packages.
- No host performs direct backend mutation.
- No host imports raw Radix/shadcn packages outside shell UI wrappers.

## Handoff outputs

Create:

```text
ApplicationShell/frontend/src/semantic-shell/surfaces/PHASE-03-HANDOFF.md
```

Include:

- host APIs;
- fixture models;
- unsupported behavior;
- dirty-switch behavior;
- test results.
