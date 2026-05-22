---
id: leumitdb-ui-binding-required-checks
status: draft
kind: quality
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md
  - ApplicationShell/LeumitDB/04-contracts/ui-bindings.md
testingDeps:
  - SemanticShell UI binding lint checks implemented
  - LeumitDB frontend source exists
---

# UI Binding Required Checks

LeumitDB must satisfy SemanticShell UI binding enforcement.


## Graph binding hardening — 2026-05-20

Graph toolbar and gesture checks must compare fixture command IDs against [[ApplicationShell/LeumitDB/04-contracts/commands]]. Shell-only viewport commands remain in SemanticShell graph host tests. Product graph commands must use declared LeumitDB IDs such as `createSchemaNamespace` and `createRelationship`; undeclared IDs such as `leumitdb.metadata.arrangeSchema` fail until a command or layout-only graph session change is specified.

## Required checks

- LeumitDB generated/custom surfaces do not import raw Radix/shadcn package primitives.
- LeumitDB generated/custom surfaces do not import raw fetch clients.
- LeumitDB generated/custom surfaces do not import shell layout internals.
- LeumitDB generated/custom surfaces do not import direct shell stores.
- LeumitDB does not define a product ThemeProvider.
- LeumitDB command buttons reference declared command ids from [[ApplicationShell/LeumitDB/04-contracts/commands|commands]].
- LeumitDB graph gestures map to declared commands or graph layout-only changes.
- LeumitDB table columns declare row id and value path.
- LeumitDB validation targets map to declared surface targets.
- LeumitDB operation overlays use OverlayHost/OperationDialog, not product modal hosts.
- LeumitDB SecondarySideBar content is registered explicitly per surface binding and target kind.
- LeumitDB Panel tabs are registered explicitly per activity.

## Allowed imports

Normal LeumitDB surfaces may import:

- React;
- shell UI wrappers;
- generated contract/API bindings;
- LeumitDB model types;
- LeumitDB renderer-local helpers;
- SemanticShell command dispatcher/context types.

## Forbidden imports

Normal LeumitDB surfaces must not import:

- raw Radix/shadcn package primitives;
- raw fetch clients;
- shell layout internals;
- direct shell stores;
- product theme providers;
- arbitrary modal/toast hosts.

## Purpose

Define LeumitDB-specific checks required by the SemanticShell UI binding model.

## Owner

LeumitDB frontend.

## State

No runtime state. Enforcement runs in lint/component/E2E checks.

## Contracts

[[ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement]] and [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]].

## UI behavior

This spec does not render UI directly.

## Failure behavior

A failed check blocks merge/release for the affected implementation scope.

## Checks

The bullets above are the required checks for this file.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-120`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.ui.binding.required.checks.open` | UI Binding Required Checks | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.ui.binding.required.checks.open` | `data-testid="leumitdb.ui.binding.required.checks.open"; aria-label="Open UI Binding Required Checks"` |
| `leumitdb.ui.binding.required.checks.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.ui.binding.required.checks.refresh` | `data-testid="leumitdb.ui.binding.required.checks.refresh"` |
| `leumitdb.ui.binding.required.checks.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.ui.binding.required.checks.filter.local` | `data-testid="leumitdb.ui.binding.required.checks.search"` |
| `leumitdb.ui.binding.required.checks.list` | UI Binding Required Checks list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.ui.binding.required.checks.select` | `data-testid="leumitdb.ui.binding.required.checks.list"; role="tree" or role="table"` |
| `leumitdb.ui.binding.required.checks.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.ui.binding.required.checks.apply` | `data-testid="leumitdb.ui.binding.required.checks.primary"` |
| `leumitdb.ui.binding.required.checks.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.ui.binding.required.checks.select` | `data-testid="leumitdb.ui.binding.required.checks.details"` |
| `leumitdb.ui.binding.required.checks.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.ui.binding.required.checks.cancel` | `data-testid="leumitdb.ui.binding.required.checks.cancel"` |
| `leumitdb.ui.binding.required.checks.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.ui.binding.required.checks.submit` | `data-testid="leumitdb.ui.binding.required.checks.submit"` |
| `leumitdb.ui.binding.required.checks.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.ui.binding.required.checks.error"; role="alert"` |
| `leumitdb.ui.binding.required.checks.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.ui.binding.required.checks.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/08-quality/ui-binding-required-checks.md` plus row `IRT-120` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-120`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/ui-bindings` | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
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
| GF-IRT-120-001 | N/A | Direct dependency `LeumitDB/ui-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
