---
id: leumitdb.ibmi-calcite-workbench
kind: product-contract-spec
status: active
dependsOn:
  - platform.app-shell
  - platform.editor-platform
  - packages.ibmi-calcite-virtual-db
compatibleWith:
  - platform.app-shell@0.1
owns:
  - ApplicationShell/LeumitDB/**
  - implementations/leumitdb/contracts/commands/**
  - implementations/leumitdb/contracts/l0-import/**
  - implementations/leumitdb/contracts/avatica-runtime/**
doesNotOwn:
  - frontend/shell/**
  - packages/ibmi-calcite-virtual-db/**
reviewedAt: 2026-05-14
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# LeumitDB IBM i Calcite Workbench

## Purpose

Define the LeumitDB product contribution that authors and operates IBM i Calcite virtual DB artifacts.

This was formerly the IBM i Calcite Workbench module spec. It is now LeumitDB-owned material under ApplicationShell. Current implementation guardrails and generated contract inventories are the highest authority for implemented behavior.

## Non-Goals

- It does not own JT400 internals.
- It does not expose a custom SQL REST interface.
- It does not keep relationship knowledge only in graph UI state.
- It does not edit platform shell internals.

## Owned Paths

```text
ApplicationShell/LeumitDB/**
implementations/leumitdb/contracts/commands/**
implementations/leumitdb/contracts/l0-import/**
implementations/leumitdb/contracts/avatica-runtime/**
```

## Dependencies

Allowed:

- platform shell contracts
- command runtime
- table editor, graph surface, code editor surface
- `packages.ibmi-calcite-virtual-db`

Forbidden:

- direct JT400 UI calls
- direct Avatica internals from React
- shell layout edits
- feature-local theme systems

## Contracts

LeumitDB contributes:

- IBM i connection provider
- L0 metadata explorer tree
- virtual database authoring surfaces
- table editor contracts for field mapping
- graph contracts for relationship authoring
- code editor contracts for Calcite SQL through `platform.editor-platform`
- completion providers for fields, data types, and functions
- commands for connect, metadata fetch, validate, preview, apply, query, and compile snapshot
- progress dialogs and async jobs
- artifact candidates for relationships, field names, transformations, and SQL-visible views

The command inventory is defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory|IBM i Calcite Workbench Command Inventory]]. Implementation agents must use those command ids and invocation/result targets.

## Backend Contribution

The module provides command handlers and providers that call the virtual DB package.

It owns preview commands, authoring commands, diagnostics mapping, and connection status integration. It does not create separate lifecycle buckets for SQL views.

Metadata fetch, connect, preview generation, large validation, apply, and explicit virtual database snapshot compilation may run as foreground operations. Durable imports, batches, external handoffs, and generated candidates use async jobs.

## Frontend Contribution

The module contributes shell contracts for:

- Activity Bar entry
- Primary Side Bar `Virtual Databases` tree
- Editor Area table/code/graph surfaces
- Secondary Side Bar inspectors
- Panel diagnostics, preview, query results, and jobs
- Settings sections for IBM i connection behavior

The table editor is the main surface for field mapping. The graph surface may author and inspect relationships, but relationship data must be persisted in the authored model and exposed through JDBC metadata where Calcite/Avatica supports it. The CodeMirror-backed code editor supports Calcite SQL and authored expression/code fields through language modules rather than a Calcite-specific editor surface.

The Calcite view graph is defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/calcite-view-graph|Calcite View Graph]]. It projects SQL schemas as read-only schema nodes, SQL objects as graph nodes, relationship overlays as editable edges, and SQL view dependencies as read-only derived edges.

## Virtual Databases Tree

The Primary Side Bar tree is named `Virtual Databases`. It has one responsibility: navigate virtual database SQL namespaces.

```text
Virtual Databases
  customer360
    crm
      CUSTOMERS
      OPEN_BALANCES
      BAD_KEY_ANALYSIS
    finance
      AR_AGING
      DISPUTED_INVOICES
```

Rules:

- The tree contains virtual databases, schemas, and SQL-visible objects only.
- Saved SQL queries are SQL-visible view objects in the tree.
- Generated semantic views and user-authored saved-query views share the same schema namespace.
- L1/internal augmentation objects are not shown in the normal tree.
- Connection profiles, sidecars, jobs, diagnostics, health, and publish status are not tree nodes.
- Selecting a virtual database opens its editor/inspector with snapshot, Avatica URL, and compile status.
- Selecting a schema opens schema details.
- Selecting an object opens columns, SQL definition, source references, dependencies, validation, and editor actions.
- Routine commands for the selected virtual database, schema, or object appear as visible icons in the upper part of the tree or editor pane, and the same commands may appear in the contextual right-click menu.
- Commands are disabled with explicit reasons when the selected object state does not allow them.

Object color communicates working state:

- normal text: object exists in the active snapshot
- blue text: object is new or changed in working state and is not in the active snapshot
- error color/icon: object is invalid and cannot compile into the next snapshot

## Saved SQL Views

A saved SQL query is a view object in the virtual database schema namespace. There is no separate lifecycle workflow.

Creating or saving a query edits the working virtual database state. The view becomes visible to Avatica clients only after the user explicitly compiles and activates a snapshot.

Name collision is forbidden. A saved SQL view cannot replace or shadow an existing generated view, source projection, system object, or another saved SQL view.

Avatica does not author saved views. It exposes the active compiled snapshot and serves JDBC metadata/query execution.

## Snapshot Compilation

Snapshot compilation is explicit. Saving an object does not automatically compile a snapshot.

Compile snapshot:

```text
working virtual database state
  -> validate objects
  -> build immutable snapshot
  -> activate snapshot for sidecar exposure when requested
  -> Avatica exposes active snapshot
```

Removing an object removes it from working state. The active snapshot keeps serving the previous object until the next explicit compile/activate.

## Workbench Selection Behavior

The IBM i Calcite workbench follows the platform interaction language.

Selection behavior:

- no selection: Editor Area shows the virtual database empty state
- virtual database selected: Editor Area shows virtual database details and compile snapshot actions
- schema selected: Editor Area shows schema object list/details
- SQL view object selected: Editor Area shows the CodeMirror SQL editor for that view
- generated read-only object selected: Editor Area shows read-only definition/details unless an authoring surface is declared
- unsupported selection: Editor Area shows the declared unsupported-selection state

Panel usage:

- query results, validation output, import progress, job progress, diagnostics, and health details use Panel tabs
- panels do not contain the `Virtual Databases` hierarchy
- panels do not own object editing

Inspector usage:

- the inspector contexts are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/inspector-contexts|IBM i Calcite Workbench Inspector Contexts]]
- the inspector shows object context for the selected virtual database, schema, or SQL object when no child focus exists
- the inspector shows child context when a column, source field, relationship edge, dependency edge, editor range, or table row is focused
- the inspector does not contain connection profiles, sidecars, jobs, or diagnostics as independent navigation trees

## Validation And Testing

Required tests:

- command handlers use the virtual DB package rather than frontend-owned state
- command ids, invocation sources, disabled-state reasons, result targets, and changed resources match the command inventory
- inspector switches between object context and child context without stale child state
- table editor mappings validate row/cell diagnostics
- graph relationship gestures become backend command candidates
- SQL editor validates/runs through declared commands
- Calcite view graph relationship edits become backend command candidates
- Calcite view graph dependency edges are read-only and route users to the SQL editor
- Calcite view graph schema nodes are projected from schema namespace and are not graph-editable
- connect and metadata fetch expose operation/job progress
- Playwright or Gauge flow covers connect, fetch metadata, author relationship, preview, apply, query
- `Virtual Databases` tree contains only virtual database, schema, and SQL object nodes
- saved SQL views compile into Avatica-visible JDBC metadata only after explicit snapshot compilation

## Generated Docs

Generate docs for:

- workbench activities and surfaces
- commands
- completion providers
- graph gesture mappings
- test-id catalog

## Compatibility

Targets `platform.app-shell@0.1` and `packages.ibmi-calcite-virtual-db`.
