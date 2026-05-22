# Phase 5 — Connect Backend/API and Command Paths

Anchor commit: `4c14242e433854a03ffd3824ca98773b53cc28c2`  
Target branch: `feat/semantic-shell-frontend-mvp`  
Agent lane: `frontend-api-command-integration`

## Goal

Replace fixture-only LeumitDB command/data paths with typed API wrappers and command adapter seams while preserving SemanticShell ownership of shell frame, surface hosts, UI primitives, theme, overlays, and command runtime.

## Scope

This phase adds frontend API wrappers and command integrations. It does not implement the backend. It consumes existing or fixture-backed HTTP endpoints when available and keeps fallback fixture adapters for tests.

## Allowed files

```text
ApplicationShell/frontend/src/leumitdb/api/leumitDbApiClient.ts
ApplicationShell/frontend/src/leumitdb/api/apiTypes.ts
ApplicationShell/frontend/src/leumitdb/api/usersApi.ts
ApplicationShell/frontend/src/leumitdb/api/connectionProfilesApi.ts
ApplicationShell/frontend/src/leumitdb/api/metadataCatalogApi.ts
ApplicationShell/frontend/src/leumitdb/api/virtualDatabasesApi.ts
ApplicationShell/frontend/src/leumitdb/api/avaticaServerApi.ts
ApplicationShell/frontend/src/leumitdb/api/savedStatesApi.ts
ApplicationShell/frontend/src/leumitdb/api/leumitDbApiClient.test.ts
ApplicationShell/frontend/src/leumitdb/state/leumitDbQueryKeys.ts
ApplicationShell/frontend/src/leumitdb/state/leumitDbServerState.ts
ApplicationShell/frontend/src/leumitdb/commands/registerLeumitDbCommands.ts
ApplicationShell/frontend/src/leumitdb/commands/connectionProfileCommands.ts
ApplicationShell/frontend/src/leumitdb/commands/metadataCatalogCommands.ts
ApplicationShell/frontend/src/leumitdb/commands/virtualDatabaseCommands.ts
ApplicationShell/frontend/src/leumitdb/commands/managementCommands.ts
ApplicationShell/frontend/src/leumitdb/commands/savedStateCommands.ts
ApplicationShell/frontend/src/leumitdb/commands/commandResultRouting.ts
ApplicationShell/frontend/src/leumitdb/commands/registerLeumitDbCommands.test.ts
ApplicationShell/frontend/src/leumitdb/operations/leumitDbOperationBridge.ts
ApplicationShell/frontend/src/leumitdb/operations/leumitDbOperationBridge.test.ts
ApplicationShell/frontend/src/leumitdb/test/mockLeumitDbApi.ts
ApplicationShell/frontend/src/leumitdb/test/leumitDbApiFixtures.ts
ApplicationShell/frontend/src/leumitdb/test/mswHandlers.ts
ApplicationShell/frontend/src/App.tsx
```

## Forbidden files

```text
docs/specs/**
ApplicationShell/_archive/**
ApplicationShell/backend/**
ApplicationShell/frontend/src/semantic-shell/app/**
ApplicationShell/frontend/src/semantic-shell/components/**
ApplicationShell/frontend/src/semantic-shell/ui/**
ApplicationShell/frontend/src/semantic-shell/theme/**
ApplicationShell/frontend/src/generated/**
```

## Implementation steps

### Step 1 — Create API client wrapper

Create `leumitDbApiClient.ts` with:

```ts
export type LeumitDbApiClient = {
  users: UsersApi
  connectionProfiles: ConnectionProfilesApi
  metadataCatalog: MetadataCatalogApi
  virtualDatabases: VirtualDatabasesApi
  avaticaServer: AvaticaServerApi
  savedStates: SavedStatesApi
}
```

Use `fetch` only inside `ApplicationShell/frontend/src/leumitdb/api/**`. Generated/custom surfaces must not import fetch directly.

### Step 2 — Create API modules

Implement modules:

- `usersApi.ts`
- `connectionProfilesApi.ts`
- `metadataCatalogApi.ts`
- `virtualDatabasesApi.ts`
- `avaticaServerApi.ts`
- `savedStatesApi.ts`

Each module returns typed errors with:

```ts
type FrontendApiError = {
  code: string
  message: string
  details?: unknown
}
```

Do not expose passwords or encrypted values in response models.

### Step 3 — Create query keys

Create `leumitDbQueryKeys.ts` with stable query key factories:

```ts
['leumitdb', 'me']
['leumitdb', 'connectionProfiles']
['leumitdb', 'activeRuntimeConnection']
['leumitdb', 'metadataSets']
['leumitdb', 'metadataSetGraph', metadataSetId]
['leumitdb', 'virtualDatabases']
['leumitdb', 'virtualDatabaseTree', virtualDatabaseId]
['leumitdb', 'serverStatus']
['leumitdb', 'savedStates']
```

Use these keys in data loaders. Do not store backend objects in shell store.

### Step 4 — Register command handlers

Create `registerLeumitDbCommands.ts`. Register command handlers that call API wrappers and return SemanticShell command results.

Handle:

- connection profile CRUD/test/connect/disconnect;
- metadata import/refresh;
- virtual database validate/compile/publish;
- Avatica server start/stop;
- save/restore state.

### Step 5 — Route command results

Create `commandResultRouting.ts`.

Map command result fields to:

- changed query keys;
- Panel focus requests;
- OperationDialog terminal state;
- toast messages;
- primary/secondary selection updates.

### Step 6 — Operation bridge

Create `leumitDbOperationBridge.ts`.

Operation bridge consumes command operation overlay events and updates SemanticShell overlay state.

For this phase, support:

```text
testConnectionProfile
connectConnectionProfile
disconnectConnectionProfile
importMetadata
refreshMetadata
compileVirtualDatabase
publishVirtualDatabase
```

Operation logs must never include passwords.

### Step 7 — Preserve fixture mode for tests

Create `mockLeumitDbApi.ts`, `leumitDbApiFixtures.ts`, and `mswHandlers.ts`.

Tests use mock API handlers. Runtime app uses real API client by default.

### Step 8 — Replace fixture data loaders

Replace direct fixture loaders in LeumitDB surface bindings with API-backed loaders that can be swapped with mock client in tests.

Do not change SemanticShell surface host APIs.

### Step 9 — Tests

Add tests for:

- API wrapper path construction;
- API error normalization;
- command handler result mapping;
- operation event bridge;
- query invalidation targets;
- no password leakage in command results/logs;
- no direct fetch outside `leumitdb/api/**`.

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend build
```

## Acceptance criteria

- `fetch` appears only in `ApplicationShell/frontend/src/leumitdb/api/**` and test mocks.
- Surface hosts and product surface bindings do not call backend routes directly.
- Commands use SemanticShell command dispatcher.
- Command handlers return `previewed`, `applied`, or `rejected` command results.
- OperationDialog opens for blocking commands.
- Query keys update after command success.
- API wrapper tests cover successful response, validation failure, server failure, and unauthorized response.
- No command result, operation log, API fixture, or test snapshot contains plaintext password, encrypted IBM i password, password hash, or Avatica password.
- LeumitDB still does not create shell frame, primitive wrappers, or ThemeProvider.

## Handoff outputs

Create:

```text
ApplicationShell/frontend/src/leumitdb/api/PHASE-05-HANDOFF.md
```

Include:

- API wrapper list;
- command handler list;
- query key list;
- operation bridge behavior;
- tests run;
- backend endpoints still mocked or unavailable.
