---
id: leumitdb-metadata-catalog-layout
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
  - ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/04-contracts/ui-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/resources/activity-layouts/metadata-catalog-navigation.md
testingDeps:
  - SemanticShell shell components implemented
  - metadata set CRUD backend implemented
  - metadataSet editor variants implemented
  - active runtime connection implemented
  - metadata import/refresh backend implemented
  - OperationDialog implemented
---

# Metadata Catalog Activity Layout

## Purpose

Manage L0 metadata sets, input SQL names, imported objects, schema namespace UI grouping, and relationships.

## Local navigation

- Tree and editor behavior: [[ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree]].
- Surface bindings: [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]], [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]], and [[ApplicationShell/LeumitDB/05-frontend/table-editor-bindings]].
- Resource guide: [[ApplicationShell/LeumitDB/05-frontend/resources/activity-layouts/metadata-catalog-navigation]].
- Test selectors and diagrams: [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]], [[ApplicationShell/LeumitDB/diagrams/excalidraw/leumitdb-e2e-ui-screens.excalidraw]], and [[ApplicationShell/LeumitDB/diagrams/editor-surface-variants]].


## Concrete UI description

Shared and contribution-specific UI details: [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]].

## ActivityBar

Entry:

```text
id: metadataCatalog.activity
label: Metadata Catalog
icon: catalog/tree/database icon
```

Default selection: global metadata set or first named metadata set.

## ExplorerPane

Header:

```text
Metadata Catalog
```

No permanent New or Refresh buttons appear in the ExplorerPane header.

Tree shape:

```text
Default
  default L0 catalog
My Drafts
  metadataSet / L0 catalog draft
Published Catalogs
  metadataSet / L0 catalog
    schemaNamespace
      importedTable
      importedView
    importedTable
    importedView
```

Grouping rows are shell grouping rows, not product domain nodes.

Rules:

- input SQL names are not tree nodes;
- indexes and IX objects are not tree nodes;
- schemaNamespace is one level deep;
- objects shown under named sets are references to global metadata objects, not copies;
- connections do not appear here;
- draft sets/catalogs owned by another regular user are not listed;
- published L0 catalogs are visible/usable/clonable by authenticated users.

Row content:

```text
group label
metadata set / L0 catalog name
schema namespace name
imported object table/view icon + SQL name
```

Counts, IBM i source type, refresh state, and blocking issues stay in the editor surface.

Context menu commands:

```text
metadataSet: updateMetadataSet, deleteMetadataSet, cloneMetadataSet, importMetadata, refreshMetadata, createSchemaNamespace
schemaNamespace: updateSchemaNamespace, deleteSchemaNamespace
importedTable: refreshMetadata, assignToSchemaNamespace, createL0Relationship
importedView: refreshMetadata, assignToSchemaNamespace
```

## EditorArea

Editor surface sets:

```text
metadataSet -> metadataSet.editorSet
  default: metadataSet.graph -> graph
  variants: metadataSet.graph, metadataSet.objectsTable
schemaNamespace -> schemaNamespace.form -> form-details
importedTable -> importedTable.form -> form-details
importedView -> importedView.form -> form-details
```

### metadataSet.editorSet

Variant switcher:

```text
Graph | Objects
```

Variant changes keep the same `metadataSet` primary selection and replace both EditorArea content and SecondarySideBar content.

#### metadataSet.graph

Graph content:

```text
schema grouping nodes
imported table/view nodes
relationship edges
layout/schema-arrange state
```

Graph toolbar commands:

```text
Add input SQL name -> addInputSqlName
New namespace -> createSchemaNamespace
Import metadata -> importMetadata
Refresh metadata -> refreshMetadata
Arrange selected schema grouping -> graph layout command
```

#### metadataSet.objectsTable

Table controls:

```text
filter row
object kind filter: table/view
namespace filter
column search across SQL name and description
sort by schema/name/kind/status
row selection and multi-select
Reveal in graph
Assign to namespace
Add relationship from selected referencing table
```

Enabled state:

```text
Import disabled when no active runtime connection exists
Refresh disabled when no active runtime connection exists
Import disabled when no input SQL names exist
Refresh disabled when no imported objects exist
Arrange selected schema grouping enabled when graph schema grouping is selected
```

### importedTable.form

Sections:

```text
object summary
columns table
key tuples table
relationships table for this object
column mapping editor for selected relationship
```

Relationship controls:

```text
Add relationship
Search other table
Search this-table columns
Search other-table columns
Set cardinality
Add/remove/reorder column pairs
Save relationship
Delete relationship
Reveal in graph
```

### importedView.form

Sections:

```text
object summary
columns table
dependencies table
```

## SecondarySideBar

For `metadataSet.graph` secondary selection:

```text
schema namespace -> schema grouping details, member count, arrange command
imported object node -> object summary, columns/key tuple summary
relationship edge -> L0 relationship details and edit/delete commands
empty graph background -> metadata set details and input SQL names
```

For `metadataSet.objectsTable` secondary selection:

```text
selected metadata object row -> object summary, columns/key tuple summary, reveal-in-graph command
selected table cell -> exact cell details and inline blocking issue when present
```

For form/details surfaces:

```text
selected field or table row/cell details
inline blocking issue when present
```

## Panel

Activity-contributed tabs are used for:

```text
metadata import/refresh terminal summary
operation output when explicitly opened
```

## OverlayHost

Uses:

```text
OperationDialog for importMetadata and refreshMetadata
confirm dialog for deleting metadata set/schema namespace/relationship
command payload dialog for add input SQL name when not inline
settings modal from shell
```

## Loading/error states

```text
loading sets -> ExplorerPane skeleton
loading graph -> graph loading state
no active connection -> import/refresh disabled with reason
import/refresh failure -> OperationDialog terminal failure and editor-top blocking issue banner when it blocks the current editor
selected object missing -> unsupported/empty state
```

## E2E selectors

```text
activity.metadataCatalog
metadataCatalog.newSet
metadataCatalog.explorer.set.{setId}
metadataCatalog.explorer.namespace.{namespaceId}
metadataCatalog.explorer.table.{sqlName}
metadataSet.graph
metadataSet.inputSqlNames
metadataSet.addInputSqlName
metadataSet.newNamespace
metadataSet.importMetadata
metadataSet.refreshMetadata
metadataSet.arrangeSchema
importedTable.columns
importedTable.keyTuples
importedTable.l0Relationships
```

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/shell-frame]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]
- [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Blocking backend failures appear in the owning editor-top banner or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-079`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.metadata.catalog.layout.open` | ActivityBar/Explorer/menu selection | `MetadataCatalogLayoutContribution.open` | `local shell selection` | `none` | `MetadataCatalogLayoutViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.metadata.catalog.layout.refresh` | Refresh button or initial load | `MetadataCatalogLayoutApi.refresh` | `GET /api/leumitdb/metadata-catalog-layout` | `query params from filter state` | `MetadataCatalogLayoutView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.metadata.catalog.layout.validate` | Field blur, form submit, or explicit validate command | `MetadataCatalogLayoutApi.validate` | `POST /api/leumitdb/metadata-catalog-layout/validate or backend validation service` | `MetadataCatalogLayoutRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.metadata.catalog.layout.apply` | Primary action / Apply / Save / Compile | `MetadataCatalogLayoutApi.apply` | `POST /api/leumitdb/metadata-catalog-layout` | `MetadataCatalogLayoutRequest` | `MetadataCatalogLayoutResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.metadata.catalog.layout.cancel` | Cancel button or Escape | `MetadataCatalogLayoutDialog.cancel` | `local UI-only` | `none` | `MetadataCatalogLayoutViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md` plus row `IRT-079` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-079`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/graph-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/ui-bindings` | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/requirements]] | requirements input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-instance.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-session-state.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-change.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-envelope.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.invalid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.valid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/requirements]] | requirements input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/secondary-selection.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/surface-binding-manifest.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-command-bar-context-menu-drift.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-secondary-selection-retained.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-metadata-graph-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-sql-code-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-surface-bindings.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/executable-checks]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/requirements]] | requirements input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/schemas/ui-binding-manifest.schema.json]] | schema input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-missing-context-menu-command.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-secondary-binding-target.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/valid-ui-bindings.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/executable-checks]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-079-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-079-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-079-003 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |
| GF-IRT-079-004 | N/A | Direct dependency `LeumitDB/ui-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

| Field | Value |
|---|---|
| Component name | `MetadataCatalogActivityLayout` |
| Component type | `page` / shell activity layout |
| Atomic Design level | page |
| Owner | LeumitDB |
| Status | draft; blocks implementation if this section drifts from code |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame]], [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]], [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | No standalone browser route is required; reachable inside the authenticated LeumitDB workbench. |
| ActivityBar | `metadataCatalog.activity` labelled `Metadata Catalog` with `catalog/tree/database icon`. |
| ExplorerPane | Activity explorer renders only the tree described below for this activity. |
| EditorArea | Renders declared surface bindings for the selected tree node: `metadataSet.graph/table; schemaNamespace.form; importedTable.form; importedView.form`. |
| SecondarySideBar | Follows editor secondary selection and shows field, row, graph, code-range, operation, or empty guidance owned by the active surface. |
| Panel | Shows command output, validation summaries, preview/import/compile/restore logs, or empty state as declared by the activity. |
| OverlayHost/toast | Hosts OperationDialog, confirmation dialogs, command payload dialogs, and copy/success toasts declared below. |
| Session prerequisite | `GET /api/leumitdb/me` succeeds before this activity mounts. |
| Permissions | Role/ownership gates hide or disable restricted nodes and commands before dispatch. |
| Unauthenticated behavior | Login screen only; no activity tree or editor surface is mounted. |
| Unauthorized behavior | Forbidden EditorArea state or hidden activity/node with no destructive controls. |

### Wireframe

```text
┌ ActivityBar ┬ ExplorerPane: Metadata Catalog ┬ EditorArea: selected surface ┬ SecondarySideBar ┐
│ Metadata Catalog    │ Default
│            │   default L0 catalog
│            │ My Drafts
│            │   metadataSet
│            │ Published Catalogs
│            │   metadataSet
│            │     schemaNamespace
│            │       importedTable
│            │       importedView │ command bar + host body │ selected detail │
│            │ empty/loading/error    │ validation/status    │ or guidance     │
└────────────┴────────────────────────┴──────────────────────┴─────────────────┘
Panel: activity output and diagnostics; OverlayHost: blocking operations and confirmations
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| ActivityBar item | Activity entry | `Metadata Catalog` / `catalog/tree/database icon` | visible, selected, hidden, disabled |
| Explorer header | Activity title and optional refresh/root command if declared in this file | `Metadata Catalog` | loading, empty, failure |
| Explorer tree | Activity-specific grouping rows and domain nodes | node labels and icons from tree manifest | selected, expanded, collapsed, read-only, forbidden |
| Editor command bar | Commands for selected surface | labels from controls manifest | enabled, disabled with reason, pending |
| Editor host body | Form, table, graph, or code host resolved by surface binding | host title and field/table labels | loading, empty, dirty, valid, invalid, error |
| SecondarySideBar | Context detail for selected field/row/range/node | detail title and action labels | empty, selected, validation issue |
| Panel | Non-blocking output, preview, logs, diagnostics | tab labels from activity spec | empty, running, success, failure |
| OverlayHost | OperationDialog, confirmation, payload dialog | title and action labels from overlay manifest | open, blocked while running, terminal success, terminal error |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `metadataCatalog.activity.open` | Metadata Catalog | activity button | catalog | ActivityBar | Activates Metadata Catalog activity. | Authenticated user. | Login required. | `metadataCatalog.layout.open` | Enter/Space | `data-testid="activity.metadataCatalog"` |
| `metadataCatalog.metadataSet.open` | Metadata set | tree row | database | ExplorerPane | Opens metadataSet editor set. | Visible metadata set row exists. | No metadata set selected. | `metadataCatalog.metadataSet.select` | Enter | `data-testid="metadataCatalog.metadataSet.open"` |
| `metadataCatalog.variant.graph` | Graph | tab | graph | EditorArea variant switcher | Shows graph projection. | metadataSet selected. | Unsupported binding. | `metadataCatalog.variant.graph` | Ctrl+1 | `data-testid="metadataCatalog.variant.graph"` |
| `metadataCatalog.variant.objects` | Objects | tab | table | EditorArea variant switcher | Shows objects table. | metadataSet selected. | Unsupported binding. | `metadataCatalog.variant.objects` | Ctrl+2 | `data-testid="metadataCatalog.variant.objects"` |
| `metadataCatalog.import` | Import metadata | button | download | Graph/table toolbar | Imports metadata from active runtime connection. | Active connection and input SQL names exist. | No active connection or no input SQL names. | `importMetadata` | Enter/Space | `data-testid="metadataCatalog.import"` |
| `metadataCatalog.refresh` | Refresh metadata | button | refresh | Graph/table toolbar | Refreshes imported metadata. | Active connection and imported objects exist. | No active connection or no imported objects. | `refreshMetadata` | Enter/Space | `data-testid="metadataCatalog.refresh"` |
| `metadataCatalog.relationship.add` | Add relationship | button | link | importedTable form | Adds L0 relationship for selected table. | Editable set and table selected. | Read-only or no table selected. | `createL0Relationship` | Enter/Space | `data-testid="metadataCatalog.relationship.add"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| `metadataCatalog.layout.tree` | group | Default, My Drafts, Published Catalogs | folder | catalog ownership/publication state | group label | fixed group order | expand/collapse | No catalogs visible |
| `metadataCatalog.layout.tree` | metadataSet | Metadata set / L0 catalog | database | set id/name/status | name plus status badge | by group then name | select opens metadataSet.editorSet | No metadata sets |
| `metadataCatalog.layout.tree` | schemaNamespace | Schema namespace | folder | namespace id/name | namespace name | inside selected set | select opens form | No namespaces |
| `metadataCatalog.layout.tree` | importedTable | Imported table | table | object id/schema/name/kind | schema.name | inside namespace then name | select opens importedTable.form | No imported tables |
| `metadataCatalog.layout.tree` | importedView | Imported view | view | object id/schema/name/kind | schema.name | inside namespace then name | select opens importedView.form | No imported views |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| `metadataCatalog.importOperation` | Import metadata button | Importing metadata | Progress log, terminal result, Close | Close after terminal result | Blocks duplicate import until terminal result | `importMetadata` | N/A |
| `metadataCatalog.refreshOperation` | Refresh metadata button | Refreshing metadata | Progress log, terminal result, Close | Close after terminal result | Blocks duplicate refresh until terminal result | `refreshMetadata` | N/A |
| `metadataCatalog.deleteConfirm` | Delete command | Delete metadata object | Cancel, Delete | Cancel | Escape/cancel closes | `deleteMetadataSet/deleteSchemaNamespace/deleteL0Relationship` | Delete selected metadata object. |
| `metadataCatalog.inputSqlDialog` | Add input SQL name | Add input SQL name | SQL object name, Cancel, Add | SQL object name | Escape/cancel closes | `addInputSqlName` | N/A |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| `metadataCatalog.layout.activeSelection` | SemanticShell shell store | Activity or explorer selection | User selects tree row, table row, graph item, or editor field | Session state; reset on activity change or object deletion | Shell integration test |
| `metadataCatalog.layout.serverData` | Server state cache | Initial load or refresh command | Command/API success replaces cache | Invalidated by logout, explicit refresh, save, delete, compile, publish, import, or restore as applicable | API/component integration test |
| `metadataCatalog.layout.draft` | Component or host-local state | Selected object data or empty create model | Field edit, table edit, graph edit, code edit, dialog input | Discarded on cancel or persisted only through declared command/API | Component test |
| `metadataCatalog.layout.operation` | Operation/progress state | Command start | Operation events and terminal result | Cleared after terminal success/failure and evidence is routed to Panel when configured | OperationDialog test |
| `metadataCatalog.layout.generatedDto` | Generated contract DTO state | Contract codegen output or handwritten fallback declared by packet | Updated only by contract/codegen change | Repository artifact; no runtime mutation | Contract-pack validator |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open MetadataCatalogActivityLayout | `metadataCatalog.layout.open` | Contribution activity or tree selection handler | Local shell selection | `none` | `MetadataCatalogActivityLayoutViewState` | Selects activity/node and resolves declared surface binding | Forbidden or empty state without shell crash |
| Refresh MetadataCatalogActivityLayout | `metadataCatalog.layout.refresh` | Activity or surface refresh handler | Typed LeumitDB frontend API or command runtime service | Filter/selection query DTO | `MetadataCatalogActivityLayoutView` | Replaces server cache and clears stale marker | Keeps previous data marked stale and shows Panel/EditorArea error |
| Validate MetadataCatalogActivityLayout | `metadataCatalog.layout.validate` | Field blur, command preflight, or explicit validate handler | Backend validation service when persistence or semantic validation is required | `MetadataCatalogActivityLayoutCommandInput` | `ValidationIssue[]` | Enables action or renders field/summary issues | Blocks unsafe command and focuses first issue |
| Apply primary change | `metadataCatalog.layout.apply` | CommandBar or host submit handler | Declared backend command/API for selected object | `MetadataCatalogActivityLayoutCommandInput` | `MetadataCatalogActivityLayoutCommandResult` | Persists data, refreshes affected surfaces, routes result to Panel when configured | No partial UI commit; typed error remains visible |
| Cancel local edit | `metadataCatalog.layout.cancel` | Escape key, Cancel button, or host discard handler | Local UI-only | `none` | `MetadataCatalogActivityLayoutViewState` | Discards unsaved draft and restores focus to trigger | N/A: local cancel cannot fail |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Required fields, selection prerequisites, dirty-state checks, disabled reasons, and destructive confirmation text are enforced before dispatch. |
| Backend validation | yes | Backend command/API remains authoritative for persistence, ownership, uniqueness, runtime availability, compile, publish, import, restore, and delete rules as applicable. |
| Product-rule validation | yes | LeumitDB permission and domain rules decide visible nodes, editable fields, and allowed commands. |
| Permission/security | yes | Browser calls use the authenticated LeumitDB session; unauthorized nodes are hidden or render a forbidden state with no destructive controls. |
| CSRF/session | yes | Same-origin session and CSRF policy from the LeumitDB frontend API applies to mutating calls. |
| SHACL/Jena | conditional | Applies to metadata relationship and metadata-set validation: SHACL/Jena shape/report mapping must be used for semantic graph validation; import/refresh transport errors remain backend DTO/runtime errors. |
| No-secret logging | yes | IBM i passwords, LeumitDB passwords, JDBC password values, session identifiers, and CSRF tokens are never rendered in Panel, OperationDialog, logs, telemetry, or copy text. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Activity buttons use `aria-label`; trees use `role="tree"`; tables use `role="table"` or semantic table; alerts use `role="alert"`; dialogs use labelled dialog primitives. |
| Keyboard navigation | Tab order follows ActivityBar, ExplorerPane, EditorArea command bar, primary host content, SecondarySideBar, Panel, and OverlayHost when present. |
| Focus order/restore | Opening a surface moves focus to the surface heading or first enabled control; closing overlays restores focus to the trigger. |
| Screen reader text | Icon-only controls expose labels and disabled reasons; status changes use polite live regions except blocking errors. |
| Contrast/tokens | Uses SemanticShell theme tokens from [[ApplicationShell/SemanticShell/05-frontend/theme-system]] and LeumitDB theme usage from [[ApplicationShell/LeumitDB/05-frontend/theme-usage]]. |
| Reduced motion | Loading, progress, graph pan, and overlay transitions honor reduced-motion settings by removing non-essential animation. |
| Disabled explanation | Disabled controls expose reason text in tooltip, inline help, or adjacent validation summary. |

### Design tokens and styling

| Styling area | Specification |
|---|---|
| Spacing | Shell density tokens: compact tree rows, standard form gaps, command-bar spacing, Panel padding. |
| Typography | Shell title, section label, table header, body text, monospace code/JDBC URL tokens. |
| Color | Theme foreground/background, selected, hover, focus, warning, destructive, success, and muted tokens only. |
| Border/radius/elevation | Shell panel border, surface card radius, overlay elevation, focus ring tokens. |
| Icon size | Activity and tree icons use shell icon sizing; row action icons remain compact and labelled. |
| Density | Activity trees use compact density; authoring tables use dense table rows; forms use standard density. |
| States | Hover, focus-visible, selected, read-only, dirty, loading, error, forbidden, and empty states must be tokenized. |
| Responsive behavior | Narrow layouts preserve ActivityBar and stack or collapse sidebars according to SemanticShell pane rules. |
| Primitive source | SemanticShell UI primitive wrappers; no direct product-local raw primitive import unless a packet explicitly authorizes it. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated files manifest | See `## Required generated files manifest — 2026-05-20` in this note | Generated target, source manifest, and consuming packet must update together. |
| UI binding contract | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | Control ids, command placement, labels, and selectors change together. |
| Surface binding contract | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | Surface ids, host kind, secondary selection, and command context change together. |
| SemanticShell host rules | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] | Host props, state ownership, and validation display change together. |

### Acceptance criteria

- [ ] Component is reachable exactly through the specified shell entry and no detached shell frame is introduced.
- [ ] Every control in the controls manifest exists with matching label, icon, enabled state, disabled reason, command/API, keyboard path, and selector.
- [ ] Every table, tree, or list node/column in the manifest exists and uses the declared source fields and selection behavior.
- [ ] Every dialog, menu, popover, OperationDialog, and destructive confirmation follows the overlay manifest.
- [ ] Loading, empty, success, disabled, forbidden, stale, and error states render in the declared shell region.
- [ ] Commands and APIs match the command/API map and do not use undeclared endpoints or local-only shortcuts for backend changes.
- [ ] Validation and security rules block unsafe actions and display safe messages without secrets.
- [ ] Accessibility rules pass component-level keyboard, focus, ARIA, and screen-reader review.
- [ ] Generated-file and dependency impacts are updated when upstream contracts change.
- [ ] Visual layout matches the wireframe and design-system requirements.

### Verification steps

1. Inspect the rendered shell surface against the wireframe, anatomy, and controls manifest.
2. Run `python3 ApplicationShell/tools/validate-ui-component-specs.py --max-errors 200`.
3. Run contract/generated-file validators required by the implementation packet.
4. Verify success and failure paths for every command/API listed above with declared fixtures.
5. Record pass/fail evidence in the packet `verification.md` and incidents in `telemetry.md`.
