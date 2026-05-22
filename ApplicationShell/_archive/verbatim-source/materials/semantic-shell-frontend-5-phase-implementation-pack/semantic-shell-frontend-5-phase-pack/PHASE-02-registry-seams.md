# Phase 2 — Implement Registry Seams

Anchor commit: `4c14242e433854a03ffd3824ca98773b53cc28c2`  
Target branch: `feat/semantic-shell-frontend-mvp`  
Agent lane: `frontend-registries`

## Goal

Implement product-neutral registries and dispatch seams that allow contributions to register activities, node classes, surface bindings, UI bindings, command definitions, panel tabs, secondary content, overlays, and render adapters without replacing shell regions.

## Scope

This phase creates in-memory runtime registries and validation checks. It does not implement full generated contract code, backend API calls, or product data loading.

## Allowed files

```text
ApplicationShell/frontend/src/semantic-shell/contributions/ContributionRegistry.ts
ApplicationShell/frontend/src/semantic-shell/contributions/contributionTypes.ts
ApplicationShell/frontend/src/semantic-shell/contributions/registerContribution.ts
ApplicationShell/frontend/src/semantic-shell/contributions/startupValidation.ts
ApplicationShell/frontend/src/semantic-shell/contributions/fixtureContribution.ts
ApplicationShell/frontend/src/semantic-shell/commands/CommandRegistry.ts
ApplicationShell/frontend/src/semantic-shell/commands/CommandDispatcher.ts
ApplicationShell/frontend/src/semantic-shell/commands/commandTypes.ts
ApplicationShell/frontend/src/semantic-shell/bindings/UiBindingRegistry.ts
ApplicationShell/frontend/src/semantic-shell/bindings/uiBindingTypes.ts
ApplicationShell/frontend/src/semantic-shell/panels/PanelRegistry.ts
ApplicationShell/frontend/src/semantic-shell/panels/panelTypes.ts
ApplicationShell/frontend/src/semantic-shell/secondary/SecondaryContentRegistry.ts
ApplicationShell/frontend/src/semantic-shell/secondary/secondaryTypes.ts
ApplicationShell/frontend/src/semantic-shell/events/ShellEventBus.ts
ApplicationShell/frontend/src/semantic-shell/events/eventTypes.ts
ApplicationShell/frontend/src/semantic-shell/validation/validationTypes.ts
ApplicationShell/frontend/src/semantic-shell/validation/validationTargetResolver.ts
ApplicationShell/frontend/src/semantic-shell/contributions/ContributionRegistry.test.ts
ApplicationShell/frontend/src/semantic-shell/commands/CommandRegistry.test.ts
ApplicationShell/frontend/src/semantic-shell/bindings/UiBindingRegistry.test.ts
ApplicationShell/frontend/src/semantic-shell/contributions/startupValidation.test.ts
ApplicationShell/frontend/src/semantic-shell/events/ShellEventBus.test.ts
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

### Step 1 — Define contribution types

Create `contributionTypes.ts` with:

```ts
export type WorkbenchContribution = {
  id: string
  label: string
  activities: ActivityDefinition[]
  nodeClasses: NodeClassDefinition[]
  surfaceBindings: SurfaceBindingDefinition[]
  commands: CommandDefinition[]
  uiBindings?: UiBindingDefinition[]
  panelTabs?: PanelTabDefinition[]
  secondaryContent?: SecondaryContentDefinition[]
  renderAdapters?: RenderAdapterDefinition[]
  settingsTabs?: SettingsTabDefinition[]
}
```

Keep this product-neutral.

### Step 2 — Implement registry classes

Implement registries with deterministic duplicate-id rejection:

- `ContributionRegistry`
- `CommandRegistry`
- `UiBindingRegistry`
- `PanelRegistry`
- `SecondaryContentRegistry`

Each registry supports:

```ts
register(...)
get(...)
list()
require(...)
```

`require` throws a typed startup validation error when missing.

### Step 3 — Implement startup validation

Implement `startupValidation.ts` to check:

- duplicate contribution ids;
- duplicate activity ids;
- duplicate node kinds;
- duplicate command ids;
- duplicate surface binding ids;
- every node class references an existing surface binding;
- every UI binding command id resolves;
- every UI binding surface binding id resolves;
- every secondary content binding id resolves;
- every panel contribution references an active activity;
- no contribution declares unmanaged shell regions.

### Step 4 — Implement command dispatcher seam

Create a dispatcher that accepts:

```ts
type CommandRequest = {
  commandId: string
  source: string
  primarySelection?: PrimarySelection
  secondarySelection?: SecondarySelection
  payload?: unknown
  kind?: 'preview' | 'apply'
  requestId?: string
}
```

For this phase, dispatcher calls in-memory handlers registered in `CommandRegistry`. Return typed rejected results for unknown commands.

### Step 5 — Implement UI binding resolution

Create `UiBindingRegistry` and helpers that group bindings by target:

- shell region;
- surface binding slot;
- secondary content target;
- panel tab;
- overlay kind.

No binding renders raw React directly. Bindings resolve to primitive names and command ids.

### Step 6 — Implement event bus

Implement `ShellEventBus` with typed publish/subscribe/unsubscribe. Do not store data in events. Tests must prove unsubscribed listeners stop receiving events.

### Step 7 — Wire fixture contribution

Create a product-neutral `fixtureContribution.ts` for tests only. Register it in test setup, not production `AppShell`.

### Step 8 — Update shell components

Update existing shell components to consume registries from props or context:

- `ActivityBar` reads activities.
- `ExplorerPane` reads active activity node classes from fixture state.
- `CommandBar` renders UI bindings and command definitions.
- `Panel` renders active activity panel tabs.
- `SecondarySideBar` resolves active secondary content.

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
```

## Acceptance criteria

- Duplicate registry ids fail tests.
- Missing command references fail startup validation.
- Missing surface binding references fail startup validation.
- UI binding targets outside shell-owned regions fail startup validation.
- Unknown command id returns a rejected command result before handler execution.
- Event bus tests prove notification-only behavior.
- Shell components do not import product packages.
- No generated code is required for this phase.

## Handoff outputs

Create:

```text
ApplicationShell/frontend/src/semantic-shell/contributions/PHASE-02-HANDOFF.md
```

Include:

- registry APIs;
- validation checks implemented;
- tests run;
- known missing generated-code replacement points.
