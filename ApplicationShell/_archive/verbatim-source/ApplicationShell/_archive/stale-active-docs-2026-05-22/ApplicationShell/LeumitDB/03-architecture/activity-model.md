---
id: leumitdb-activity-model
status: draft
kind: architecture
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Activity Model

LeumitDB contributes four SemanticShell activities.

```text
Connections
Metadata Catalog
Virtual Databases
Function Packs
Management
```

Each activity uses the SemanticShell frame:

```text
ActivityBar -> ExplorerPane -> EditorArea -> SecondarySideBar -> Panel / OverlayHost
```

## Activity registrations

| activity id | label | explorer root | default selection | main surface bindings |
|---|---|---|---|---|
| `connections.activity` | Connections | `connections.root` | first `connectionProfile` or empty state | `connectionProfile.form` |
| `metadataCatalog.activity` | Metadata Catalog | `metadataCatalog.root` | global metadata set | `metadataSet.graph`, `schemaNamespace.form`, `importedTable.form`, `importedView.form` |
| `virtualDatabases.activity` | Virtual Databases | `virtualDatabases.root` | first `virtualDatabase` or empty state | `virtualDatabase.form`, `schema.table`, `schema.fieldsTable`, `schema.graph`, `sqlObject.code` |
| `functionPacks.activity` | Function Packs | `functionPacks.root` | first `functionPack` or empty state | `functionPack.form`, `functionSource.code` |
| `management.activity` | Management | `management.root` | `serverInstance` | `serverInstance.form`, `savedState.form` |

## Connections

Purpose: manage connection profiles and active runtime connection.

Explorer tree:

```text
connectionProfile
```

Primary editor:

```text
connectionProfile -> connectionProfile.form -> form-details
```

Main commands:

```text
createConnectionProfile
updateConnectionProfile
testConnectionProfile
connectConnectionProfile
disconnectConnectionProfile
deleteConnectionProfile
```

Connections activity does not fetch metadata.

Active runtime connection is per logged-in LeumitDB user, not global for the app.

## Metadata Catalog

Purpose: manage global metadata pool and named organizational sets.

Explorer tree:

```text
metadataSet
  schemaNamespace
    importedTable
    importedView
  importedTable
  importedView
```

Input SQL names are metadata set properties, not tree nodes.

Schema namespace is optional one-level UI container.

Named metadata sets contain membership references, not copies.

Schema namespaces organize membership display only and appear in graph projection as Schema grouping.

L1 authoring works against the global metadata set.

Editor surface sets:

```text
metadataSet -> metadataSet surface set -> graph/table variants
schemaNamespace -> schemaNamespace.form -> form-details
importedTable -> importedTable.form -> form-details
importedView -> importedView.form -> form-details
```

Main commands:

```text
createMetadataSet
updateMetadataSet
deleteMetadataSet
cloneMetadataSet
addInputSqlName
removeInputSqlName
importMetadata
refreshMetadata
createSchemaNamespace
updateSchemaNamespace
deleteSchemaNamespace
assignToSchemaNamespace
createL0Relationship
updateL0Relationship
deleteL0Relationship
validateMetadataSet
```

Import and refresh use active runtime connection from Connections activity.

If active runtime connection is missing, import and refresh commands are disabled.

Indexes and IX objects are imported as key tuples on tables, not explorer nodes.

Importing LF, IX, or SQL view imports required related table/base objects automatically into the global metadata set.

## Virtual Databases

Purpose: author virtual database working model from global metadata set.

Explorer tree:

```text
virtualDatabase
  schema
    sqlObject
```

Editor surface sets:

```text
virtualDatabase -> virtualDatabase.form -> form-details
schema -> schema.editorSet -> table/graph variants
sqlObject -> sqlObject.code -> code
```

Schema relationships and field mappings are edited inside `schema.graph`, `schema.fieldsTable`, and `sqlObject.code`. They are not explorer nodes.

Main commands:

```text
createVirtualDatabase
updateVirtualDatabase
deleteVirtualDatabase
cloneVirtualDatabase
createSchema
updateSchema
deleteSchema
addFromGlobalMetadataSet
createSqlObject
saveSqlObject
deleteSqlObject
createRelationship
updateRelationship
deleteRelationship
saveFieldMappings
validateVirtualDatabase
compileVirtualDatabase
publishVirtualDatabase
startHandoff
cancelHandoff
saveState
restoreState
```


## Function Packs

Purpose: admin-only Java function authoring for functions usable by VDB SQL.

Explorer tree:

```text
functionPack
  functionSourceFile
```

Editor surface sets:

```text
functionPack -> functionPack.form -> form-details
functionSourceFile -> functionSource.code -> code
```

Main commands:

```text
createFunctionPack
saveFunctionSource
compileFunctionPack
publishFunctionPack
retireFunctionPack
```

Function Packs activity is visible only to admin users. Regular users consume published functions through VDB SQL authoring and completion.

## Management

Purpose: manage serving and saved states.

Explorer tree:

```text
serverInstance
savedState
```

Editor surface sets:

```text
serverInstance -> serverInstance.form -> form-details
savedState -> savedState.form -> form-details
```

Main commands:

```text
startAvaticaServer
stopAvaticaServer
activateCompiledSchema
saveState
restoreState
deleteSavedState
```

Status appears inside editor or panel, not as explorer node.

## Published runtime model

Virtual Databases activity edits saved authoring data.

Management serves published compiled artifacts.

```text
authoring virtual database
  -> compile immutable artifact
  -> publish active artifact pointer
  -> Avatica serves active artifact
```

Drafts are not visible to Avatica. Publishing a new artifact affects new Avatica sessions only. Existing sessions remain pinned to the artifact they opened with until close or timeout.

## Rules

- Each activity has one explorer tree.
- Explorer trees contain manageable/displayable items only.
- Each editable node class resolves to one editor surface set; the set may contain one or more declared variants, with one active variant at a time.
- Settings use shell overlay.
- Blocking issues use the editor-top banner. Operation progress uses OperationDialog or Panel output.
- Runtime status and logs are editor/panel content, not explorer rows or badges.


## Cross-activity state

- Active runtime connection is per logged-in user and loaded from backend.
- Metadata Catalog import/refresh command enabled state depends on active runtime connection.
- Virtual Databases authoring reads from the global metadata set through backend surface models.
- Management reads published virtual database and server status from backend.
- Cross-activity notices use product events from [[ApplicationShell/LeumitDB/03-architecture/event-bus-usage|event-bus-usage]].


## Layout specs

- Connections: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout|connections-layout]]
- Metadata Catalog: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout|metadata-catalog-layout]]
- Virtual Databases: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout|virtual-databases-layout]]
- Management: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout|management-layout]]

## Purpose

Define the runtime shape and boundaries for Activity Model.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid state or unavailable dependency is rejected before saved data changes.
- Errors are surfaced through the consuming UI contract.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Architecture check: implementation keeps stated boundaries.
- Contract check: consuming specs reference this model explicitly.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-021`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.activity.model.open` | Activity Model | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.activity.model.open` | `data-testid="leumitdb.activity.model.open"; aria-label="Open Activity Model"` |
| `leumitdb.activity.model.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.activity.model.refresh` | `data-testid="leumitdb.activity.model.refresh"` |
| `leumitdb.activity.model.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.activity.model.filter.local` | `data-testid="leumitdb.activity.model.search"` |
| `leumitdb.activity.model.list` | Activity Model list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.activity.model.select` | `data-testid="leumitdb.activity.model.list"; role="tree" or role="table"` |
| `leumitdb.activity.model.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.activity.model.apply` | `data-testid="leumitdb.activity.model.primary"` |
| `leumitdb.activity.model.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.activity.model.select` | `data-testid="leumitdb.activity.model.details"` |
| `leumitdb.activity.model.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.activity.model.cancel` | `data-testid="leumitdb.activity.model.cancel"` |
| `leumitdb.activity.model.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.activity.model.submit` | `data-testid="leumitdb.activity.model.submit"` |
| `leumitdb.activity.model.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.activity.model.error"; role="alert"` |
| `leumitdb.activity.model.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.activity.model.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.activity.model.open` | ActivityBar/Explorer/menu selection | `ActivityModelContribution.open` | `local shell selection` | `none` | `ActivityModelViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.activity.model.refresh` | Refresh button or initial load | `ActivityModelApi.refresh` | `GET /api/leumitdb/activity-model` | `query params from filter state` | `ActivityModelView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.activity.model.validate` | Field blur, form submit, or explicit validate command | `ActivityModelApi.validate` | `POST /api/leumitdb/activity-model/validate or backend validation service` | `ActivityModelRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.activity.model.apply` | Primary action / Apply / Save / Compile | `ActivityModelApi.apply` | `POST /api/leumitdb/activity-model` | `ActivityModelRequest` | `ActivityModelResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.activity.model.cancel` | Cancel button or Escape | `ActivityModelDialog.cancel` | `local UI-only` | `none` | `ActivityModelViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-021-001: Activity Model has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-021-002: Missing items `IR-03, IR-04, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-021-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-021-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/03-architecture/activity-model.md` plus row `IRT-021` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-021`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-021-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
