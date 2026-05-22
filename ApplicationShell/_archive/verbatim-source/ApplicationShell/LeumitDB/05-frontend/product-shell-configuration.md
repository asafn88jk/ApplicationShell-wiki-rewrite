---
id: leumitdb-product-shell-configuration
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md
  - ApplicationShell/SemanticShell/05-frontend/user-management-surface.md
  - ApplicationShell/SemanticShell/03-architecture/user-management-model.md
  - ApplicationShell/LeumitDB/05-frontend/user-management-contribution.md
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
testingDeps:
  - LeumitDB frontend running
  - SemanticShell shell components implemented
---

# Product Shell Configuration

LeumitDB configures SemanticShell with five activities:

```text
Connections
Metadata Catalog
Virtual Databases
Function Packs
Management
```

It does not define a custom shell frame.

## Activity registration

| activity id | explorer | editor surface bindings |
|---|---|---|
| `connections.activity` | `connections.explorer` | `connectionProfile.form` |
| `metadataCatalog.activity` | `metadataCatalog.explorer` | `metadataSet.graph`, `schemaNamespace.form`, `importedTable.form`, `importedView.form` |
| `virtualDatabases.activity` | `virtualDatabases.explorer` | `virtualDatabase.form`, `l1Object.fieldsTable`, `l1Object.previewSql`, `vdbSchemaNamespace.objectsTable`, `vdbSchemaNamespace.fieldsTable`, `vdbSchemaNamespace.graph`, `l2Object.fieldsTable`, `l2Object.graph`, `l2Object.sql`, `l2Object.preview`, `l3SavedQuery.sql`, `l3SavedQuery.preview` |
| `functionPacks.activity` | `functionPacks.explorer` | `functionPack.form`, `functionSource.code` |
| `management.activity` | `management.explorer` | `serverInstance.form`, `avaticaConnections.panel`, `savedState.form` |


## User Management ownership boundary

The `management.activity` explorer must not include an Administration/Users node, `userManagement.list` surface id, or `/management/users` route. Base User Management is a first-class SemanticShell TopBar/OverlayHost surface owned by [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]. The retained LeumitDB bridge at [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] exists only to prevent product ownership and to define future product access-matrix tab boundaries.

## Pane rules

- ActivityBar switches LeumitDB activities.
- ExplorerPane contains only the current activity item tree.
- EditorArea follows selected explorer node.
- SecondarySideBar follows editor secondary selection.
- Panel shows operation progress, output, and command results.
- OverlayHost shows login, confirmations, settings, and command payload dialogs.
- Settings modal uses OverlayHost.

## Stable shell names

```text
shell.activityBar
shell.explorerPane
shell.editorArea
shell.secondarySideBar
shell.panel
shell.overlayHost
```


## State and events

Frontend state follows [[ApplicationShell/LeumitDB/03-architecture/state-management|state-management]].

LeumitDB events follow [[ApplicationShell/LeumitDB/03-architecture/event-bus-usage|event-bus-usage]].

OperationDialog is used for blocking connection, import, refresh, compile, and publish progress.


## UI bindings and theme

LeumitDB UI bindings are listed in [[ApplicationShell/LeumitDB/04-contracts/ui-bindings|ui-bindings]].

LeumitDB theme usage is defined in [[ApplicationShell/LeumitDB/05-frontend/theme-usage|theme-usage]].


## Activity layout specs

- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout|connections-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout|metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout|virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout|function-packs-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout|management-layout]]

## Purpose

Define the UI behavior for Product Shell Configuration.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]
- [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Backend/validation failures remain visible in the owning surface, Panel, or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Current implementation authority — 2026-05-22

The old implementation-ready reconciliation packet material was archived because it contained stale generic command/API placeholders such as the old product-shell configuration command namespace and fake product-shell configuration endpoints.

Current authority for LeumitDB product-shell behavior is:

- Command IDs and reachability: [[implementations/leumitdb/contracts/commands]]
- Generated command inventory: [[implementations/leumitdb/contracts/commands/source/command-registry.yaml]]
- Frontend API contract: [[implementations/leumitdb/contracts/frontend-api]]
- Contract guardrail status: [[ApplicationShell/implementation-guardrail-authority.md]]
- Ownership split: [[ApplicationShell/documentation-merge-map.md]]

This product-shell configuration note may describe LeumitDB activity composition and shell contribution placement. It must not declare new command ids, fake endpoints, generated file manifests, or implementation readiness claims unless they are backed by current implementation guardrails.

## Active command/API rule

LeumitDB product contribution controls bind only to canonical `commands.ibmi.*` command IDs generated from the implementation command registry, or to explicitly local shell-selection behavior documented as local-only. Any product-shell command table using the old product-shell configuration command namespace is stale and must not be implemented.
