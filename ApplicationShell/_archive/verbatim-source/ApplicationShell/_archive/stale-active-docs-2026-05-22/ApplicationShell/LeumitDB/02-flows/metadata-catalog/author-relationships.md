---
id: leumitdb-author-relationships-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/l0-relationships.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/table-editor-bindings.md
testingDeps:
  - metadataSet graph and objects variants implemented
  - importedTable.form relationship section implemented
  - L0 relationship backend implemented
  - variant-specific secondary editor implemented
---

# Author Relationships Flow

Author relationships are L0 FK relationships on top of the global L0 metadata pool. They are not per-set overlays and are not displayed as a separate FK set in the UI.

Everything else in L0 metadata is refreshed from IBM i.

## Navigation paths

### Path A: object table path for wide records

```text
ActivityBar
→ Metadata Catalog activity
→ ExplorerPane metadata catalog tree
→ select metadataSet node, for example Claims L0
→ EditorArea opens metadataSet.editorSet
→ switch to Objects variant when dense search is needed
→ filter/find the table/view
→ select imported table row
→ SecondarySideBar shows object summary and Add relationship
→ Open table object, or use row command Add relationship
→ importedTable.form opens with Relationships section
```

Use this path for 125-field records because the table editor provides filtering and column search.

### Path B: graph path for visual review

```text
ActivityBar
→ Metadata Catalog activity
→ ExplorerPane metadata catalog tree
→ select metadataSet node, for example Claims L0
→ EditorArea opens metadataSet.editorSet
→ default variant opens metadataSet.graph
→ select table/view node or relationship edge
→ SecondarySideBar opens object summary or Relationship Inspector
```

Use this path for presentation, spatial grouping, and visual relationship review. Graph is not the only authoring surface.

### Path C: direct object path

```text
ActivityBar
→ Metadata Catalog activity
→ ExplorerPane metadata catalog tree
→ expand metadata set/schema namespace
→ select importedTable node
→ EditorArea opens importedTable.form
→ use Relationships section
```

## Editor variant roles

| Surface | Use | Main controls |
|---|---|---|
| `metadataSet.graph` | relationship presentation, schema grouping layout, visual edge creation | pan/zoom/fit, select, edge selection, object selection, auto-arrange schema grouping, reveal selected object |
| `metadataSet.objectsTable` | dense object/table search | filter row, object kind filter, namespace filter, column search, sort, row selection, reveal in graph, add relationship from selected object |
| `importedTable.form` Relationships section | concrete relationship editing for a selected table | relationship table, table search, column search, column mapping editor, add/remove mapping, save/delete |

There is no standalone metadata-set relationships-table variant. The global L0 relationship pool is hidden behind object and graph surfaces.

## Secondary editor by surface

| Active surface | Secondary selection | Secondary editor |
|---|---|---|
| `metadataSet.graph` | table/view node | object summary, key tuple summary, Add relationship |
| `metadataSet.graph` | relationship edge or draft edge | Relationship Inspector |
| `metadataSet.graph` | schema namespace grouping | schema grouping details and arrange commands |
| `metadataSet.objectsTable` | object row/cell | object/table row inspector, columns/key tuple summary, reveal-in-graph, Add relationship |
| `importedTable.form` | relationship row | Relationship Inspector for that table |
| `importedTable.form` | column mapping row/cell | source/target column mapping editor |

## Relationship Inspector controls

The Relationship Inspector contains:

```text
source/referencing table selector/search
source/referencing column selector/search
target/referenced table selector/search
target/referenced column selector/search
cardinality
column mappings
Add pair
Remove pair
Swap direction only after explicit confirmation
Save relationship
Delete relationship
Reveal in graph
```

Direction is explicit:

```text
source/referencing table/columns -> target/referenced table/columns
child-side columns -> parent-side columns
```

A relationship is shown from both participating objects in UI projections, but saved as one directional record. The backend rejects the same relationship with source and target roles swapped.

## Flow

```text
User opens Metadata Catalog activity
→ user selects metadataSet or importedTable
→ user opens graph/object/table surface depending on task
→ user creates or selects relationship
→ SecondarySideBar opens the relevant Relationship Inspector
→ user edits source/target tables and column mappings
→ user validates
→ backend resolves UUID object/column references and checks type compatibility
→ user saves or deletes relationship
→ graph/object/table projections update
```

## Scope

In scope:

- manual L0 FK relationships;
- handoff-proposed L0 FK relationships;
- validation against current L0 metadata catalog;
- save/delete through command runtime.

Out of scope:

- manual editing of refreshed IBM i metadata facts;
- manual editing of fields, indexes, access paths, object identity, or source types;
- graph-only relationships that are not saved;
- making graph the only FK authoring surface for wide records;
- displaying an FK set as a tree node or activity.

## Rule

L0 metadata facts are IBM i refreshable. L0 relationships are authored additions stored once in the global L0 relationship pool and projected through selected objects/graphs.

## Ownership and permission rules

- L0 metadata facts imported from IBM i are public read-only facts for enabled LeumitDB users and remain owned by the refresh process, not by relationship authors.
- Manually authored L0 relationships are stored once in the global L0 relationship pool with `createdBy`, `updatedBy`, and optional `ownerUserId`/`ownerGroupId` audit fields. The relationship is visible in public catalog projections after save because L0 relationships affect shared catalog meaning.
- Enabled non-admin users may read public L0 relationships and create drafts where product policy allows authoring, but they may save, update, or delete only relationships they own or drafts assigned to them.
- Admin users may save, update, delete, accept, reject, or reassign any manual/proposed L0 relationship. Admin override must be audited and must not mutate refreshed IBM i metadata facts.
- Public visibility does not imply public edit rights: graph/object projections may show a relationship to every enabled user while edit/delete controls are hidden or disabled unless the current user is the owner or an admin.
- Relationship proposals follow the same rule after acceptance: proposer is retained for audit, the accepting user becomes `updatedBy`, and ownership is assigned to the accepter unless an admin explicitly assigns another owner.

## Purpose

Define the user/system behavior for Author Relationships Flow so it can be implemented and tested without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the save/delete step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/table-editor-bindings]]

## UI behavior

- User-visible steps render in the Metadata Catalog activity layout and declared editor surface.
- Commands appear through declared variant toolbar/context/menu placements.
- Blocking progress renders in OperationDialog; durable output renders in Panel when requested.

## Failure behavior

- Required selection, source/target table, or column mapping missing: command disabled or inline validation message.
- Backend rejection: show validation/error result and keep editable state intact.
- Operation failure: terminal OperationDialog failure plus Panel summary when routed.
- Unavailable data: show loading/error/empty state in the owning pane.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- E2E check: activity → object selection → relationship edit happy path and rejection path are both asserted.
- Contract check: requests/results/events match referenced contracts.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-015`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.author.relationships.open` | ActivityBar/Explorer/menu selection | `AuthorRelationshipsContribution.open` | `local shell selection` | `none` | `AuthorRelationshipsViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.author.relationships.refresh` | Refresh button or initial load | `AuthorRelationshipsApi.refresh` | `GET /api/leumitdb/author-relationships` | `query params from filter state` | `AuthorRelationshipsView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.author.relationships.validate` | Field blur, form submit, or explicit validate command | `AuthorRelationshipsApi.validate` | `POST /api/leumitdb/author-relationships/validate or backend validation service` | `AuthorRelationshipsRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.author.relationships.apply` | Primary action / Apply / Save / Compile | `AuthorRelationshipsApi.apply` | `POST /api/leumitdb/author-relationships` | `AuthorRelationshipsRequest` | `AuthorRelationshipsResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.author.relationships.cancel` | Cancel button or Escape | `AuthorRelationshipsDialog.cancel` | `local UI-only` | `none` | `AuthorRelationshipsViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/metadata-catalog/author-relationships.md` plus row `IRT-015` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-015`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/l0-relationships` | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]]; source spec [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/requirements]] | requirements input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/schemas/l0-relationship-collection.schema.json]] | schema input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/schemas/l0-relationship.schema.json]] | schema input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/examples/invalid-repeated-display-data.json]] | fixture/example input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/examples/valid-l0-relationship.json]] | fixture/example input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/tests/contract-tests]] | contract test input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/tests/executable-checks]] | contract test input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/tests/gap-closure-tests]] | contract test input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-015-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-015-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-015-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-015-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-015-005 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
