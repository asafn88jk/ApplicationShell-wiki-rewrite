---
id: leumitdb-contribution-shape
status: draft
kind: architecture
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Contribution Shape

LeumitDB is a SemanticShell workbench contribution.

```ts
type LeumitDbContribution = WorkbenchContribution
```

It contributes activities, explorer node classes, editor surface bindings, commands, validators, and narrow render adapters.

It does not define a custom shell frame.

## Activity contributions

```text
connections.activity
metadataCatalog.activity
virtualDatabases.activity
functionPacks.activity
management.activity
```

Each activity registers:

- activity metadata;
- explorer root node kind;
- default selection rule;
- activity-level command ids.

## Explorer contributions

```text
connections.explorer
metadataCatalog.explorer
virtualDatabases.explorer
functionPacks.explorer
management.explorer
```

Each explorer renders one tree only.

## Surface binding contributions

```text
connectionProfile.form
metadataSet.graph
schemaNamespace.form
importedTable.form
importedView.form
virtualDatabase.form
schema.table
schema.fieldsTable
schema.graph
sqlObject.code
functionPack.form
functionSource.code
serverInstance.form
savedState.form
```

A surface binding means selected-node editor behavior. It is not a product-owned shell pane.

## Render adapters

Initial render adapters:

| adapter | used by | purpose |
|---|---|---|
| `l0MetadataGraph.node` | `metadataSet.graph` | render imported table/view and schema grouping nodes |
| `l0MetadataGraph.edge` | `metadataSet.graph` | render FK/relationship edges |
| `virtualSchemaGraph.node` | `schema.graph` | render authored virtual DB objects |
| `virtualSchemaGraph.edge` | `schema.graph` | render authored relationships |
| `virtualSchemaFields.row` | `schema.fieldsTable` | render source-to-exposed field rows |
| `sqlObject.language` | `sqlObject.code` | SQL editing and completion over current model context |
| `functionSource.language` | `functionSource.code` | Java editing over Function Pack source using shell code editor |

Adapters receive shell-provided props and callbacks.

## Command contributions

Commands are product commands executed through SemanticShell command runtime.

UI command buttons and context menus reference declared command ids from [[ApplicationShell/LeumitDB/04-contracts/commands|commands]].

## Validation contributions

Validators return targetable issues for:

- form fields;
- table rows/cells;
- code ranges;
- graph nodes/edges/handles;
- explorer nodes.


## State and events

LeumitDB uses SemanticShell state buckets from [[ApplicationShell/LeumitDB/03-architecture/state-management|state-management]].

LeumitDB product events are listed in [[ApplicationShell/LeumitDB/03-architecture/event-bus-usage|event-bus-usage]].

Blocking command progress is defined in [[ApplicationShell/LeumitDB/04-contracts/operation-overlays|operation-overlays]].

## Purpose

Define the runtime shape and boundaries for Contribution Shape.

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
Task row: `IRT-026`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.contribution.shape.open` | Contribution Shape | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.contribution.shape.open` | `data-testid="leumitdb.contribution.shape.open"; aria-label="Open Contribution Shape"` |
| `leumitdb.contribution.shape.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.contribution.shape.refresh` | `data-testid="leumitdb.contribution.shape.refresh"` |
| `leumitdb.contribution.shape.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.contribution.shape.filter.local` | `data-testid="leumitdb.contribution.shape.search"` |
| `leumitdb.contribution.shape.list` | Contribution Shape list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.contribution.shape.select` | `data-testid="leumitdb.contribution.shape.list"; role="tree" or role="table"` |
| `leumitdb.contribution.shape.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.contribution.shape.apply` | `data-testid="leumitdb.contribution.shape.primary"` |
| `leumitdb.contribution.shape.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.contribution.shape.select` | `data-testid="leumitdb.contribution.shape.details"` |
| `leumitdb.contribution.shape.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.contribution.shape.cancel` | `data-testid="leumitdb.contribution.shape.cancel"` |
| `leumitdb.contribution.shape.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.contribution.shape.submit` | `data-testid="leumitdb.contribution.shape.submit"` |
| `leumitdb.contribution.shape.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.contribution.shape.error"; role="alert"` |
| `leumitdb.contribution.shape.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.contribution.shape.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-026-001: Contribution Shape has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-026-002: Missing items `IR-03, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-026-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-026-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/03-architecture/contribution-shape.md` plus row `IRT-026` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-026`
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
| GF-IRT-026-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
