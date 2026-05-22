# Frontend State and Runtime Management

## State stores

```text
connectionStore
catalogStore
vdbStore
functionPackStore
runtimeStore
editorStore
diagnosticsStore
```

## Activity boundaries

Connections activity owns:

- selected connection UUID.
- connection diagnostics.
- IBM i object explorer.
- connection editor draft.

Catalogs activity owns:

- selected L0 Catalog ID/version.
- L0 version timeline.
- L0 DDL read-only editor.
- L0 validation report.
- clone/publish/drop actions.

Calcite activity owns:

- selected VDB.
- draft/active version status.
- source binding slots.
- function-pack pins.
- L1/L2/L3 DDL editors.
- draft validation.
- draft test execution.
- Avatica runtime panel.

## Editor state

Each SQL/Java editor keeps:

```text
documentText
savedText
dirty
diagnostics
cursor
selection
lastValidatedHash
lastTestedHash
```

## Runtime panel state

```text
runtimeState
activeVersion
avaticaUrl
openSessions
activeStatements
lastHealthCheck
lastError
```

## Draft test execution

1. User writes SQL test query.
2. UI sends current draft hash and selected source binding UUIDs.
3. Backend validates current draft if needed.
4. Backend creates or reuses preview runtime for the hash.
5. Backend executes query.
6. UI displays result grid, plan, diagnostics, runtime logs.

## Read-only mode

Non-owner users viewing public VDBs see read-only DDL editors. Commands are limited to test execution, clone, and copy JDBC URL.
