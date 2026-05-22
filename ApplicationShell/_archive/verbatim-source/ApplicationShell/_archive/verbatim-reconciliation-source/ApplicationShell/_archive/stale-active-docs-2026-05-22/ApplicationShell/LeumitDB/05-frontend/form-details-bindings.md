---
id: leumitdb-form-details-bindings
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
testingDeps:
  - LeumitDB frontend running
  - SemanticShell shell components implemented
---

# Form Details Bindings

LeumitDB uses SemanticShell `form-details` host for structured object details.

## Bindings

| binding id | node kind | model | primary commands |
|---|---|---|---|
| `connectionProfile.form` | `connectionProfile` | `ConnectionProfileFormModel` | `updateConnectionProfile`, `testConnectionProfile`, `connectConnectionProfile`, `disconnectConnectionProfile`, `deleteConnectionProfile` |
| `schemaNamespace.form` | `schemaNamespace` | `SchemaNamespaceFormModel` | `updateSchemaNamespace`, `deleteSchemaNamespace` |
| `importedTable.form` | `importedTable` | `ImportedTableDetailsModel` | `refreshMetadata`, `assignToSchemaNamespace`, `createL0Relationship` |
| `importedView.form` | `importedView` | `ImportedViewDetailsModel` | `refreshMetadata`, `assignToSchemaNamespace` |
| `virtualDatabase.form` | `virtualDatabase` | `VirtualDatabaseFormModel` | `updateVirtualDatabase`, `validateVirtualDatabase`, `compileVirtualDatabase`, `publishVirtualDatabase` |
| `serverInstance.form` | `serverInstance` | `ServerInstanceFormModel` | `startAvaticaServer`, `stopAvaticaServer`, `activateCompiledSchema` |
| `savedState.form` | `savedState` | `SavedStateFormModel` | `restoreState`, `deleteSavedState` |

## Field targets

Blocking issue targets may use field paths such as:

```text
connectionProfile.host
connectionProfile.defaultSchema
connectionProfile.ibmiUsername
connectionProfile.ibmiPassword
virtualDatabase.name
serverInstance.publishedVirtualDatabase
```

## Rules

- Form host uses shell-owned shadcn controls.
- Contribution provides schema, data, commands, and validation target mapping.
- Password fields are entered in the form and saved encrypted by backend.


UI bindings: [[ApplicationShell/LeumitDB/04-contracts/ui-bindings|ui-bindings]].

## Purpose

Define the UI behavior for Form Details Bindings.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when relevant.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]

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


## Complete UI component specification — 2026-05-20

Component applicability: support spec / not a rendered component.

Applicability: N/A for direct rendered UI component specification.

### Component identity

| Item | Value |
|---|---|
| Component name | N/A — support specification |
| Component type | `support spec` |
| Atomic Design level | system |
| Owner/status | LeumitDB / follows this note frontmatter |
| Reason | This note declares product binding ids, field targets, and rules for the reusable SemanticShell form/details host. It does not render a standalone form component by itself. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] for the concrete connection profile form.
- [[ApplicationShell/LeumitDB/05-frontend/management-screens]] for server instance and saved-state form placement.
- [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]] for concrete form variants.
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] for the reusable rendered host.

### Reachability and shell placement

N/A: this support note has no route, ActivityBar entry, ExplorerPane node, EditorArea surface id, SecondarySideBar behavior, Panel behavior, OverlayHost behavior, session prerequisite, role visibility, unauthenticated behavior, or unauthorized behavior of its own. The consuming rendered component specs listed above own those details.

### Wireframe

N/A: this support note does not render visible UI. Wireframes are required in the consuming rendered component specs.

### Visual anatomy

N/A: this support note does not define visible slots, labels, icons, toolbar groups, validation regions, progress regions, or status regions. Those are owned by consuming rendered component specs.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no behavior-bearing controls. | N/A | N/A | N/A | N/A | N/A |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered table, tree, or list. | N/A |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered overlay, menu, or popover. | N/A |

### State ownership

N/A for direct rendered state. Any local component state, shell store state, server cache state, backend-saved state, operation/progress state, generated DTO state, or third-party runtime state is owned by the consuming rendered component specs and their implementations. This note may name support assumptions only.

### Command/API map

N/A for direct user or lifecycle actions. This support note may reference command ids or contracts, but consuming rendered component specs must map every visible action to a command/API.

### Validation and security

N/A for direct runtime validation. SHACL/Jena applicability is N/A here unless a consuming semantic model component explicitly invokes it. Permission, CSRF/session, error-code mapping, and no-secret logging requirements must be proven in the consuming rendered component specs.

### Accessibility

N/A for direct ARIA, keyboard, focus, contrast, or reduced-motion behavior because no UI is rendered here. Consuming rendered component specs must define accessibility requirements.

### Design tokens and styling

N/A for direct styling because no UI is rendered here. Consuming rendered component specs must use SemanticShell primitives/tokens and define spacing, typography, color, border/radius/elevation, density, focus, error, and responsive behavior.

### Generated files and dependency links

[[ApplicationShell/LeumitDB/05-frontend/form-details-bindings#Required generated files manifest — 2026-05-20]] lists surface-binding generated dependencies.

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Validate binding ids and field targets against consuming forms and surface-bindings; rendered controls are verified in the consuming specs.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-086`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.form.details.bindings.open` | Form Details Bindings | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.form.details.bindings.open` | `data-testid="leumitdb.form.details.bindings.open"; aria-label="Open Form Details Bindings"` |
| `leumitdb.form.details.bindings.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.form.details.bindings.refresh` | `data-testid="leumitdb.form.details.bindings.refresh"` |
| `leumitdb.form.details.bindings.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.form.details.bindings.filter.local` | `data-testid="leumitdb.form.details.bindings.search"` |
| `leumitdb.form.details.bindings.list` | Form Details Bindings list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.form.details.bindings.select` | `data-testid="leumitdb.form.details.bindings.list"; role="tree" or role="table"` |
| `leumitdb.form.details.bindings.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.form.details.bindings.apply` | `data-testid="leumitdb.form.details.bindings.primary"` |
| `leumitdb.form.details.bindings.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.form.details.bindings.select` | `data-testid="leumitdb.form.details.bindings.details"` |
| `leumitdb.form.details.bindings.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.form.details.bindings.cancel` | `data-testid="leumitdb.form.details.bindings.cancel"` |
| `leumitdb.form.details.bindings.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.form.details.bindings.submit` | `data-testid="leumitdb.form.details.bindings.submit"` |
| `leumitdb.form.details.bindings.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.form.details.bindings.error"; role="alert"` |
| `leumitdb.form.details.bindings.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.form.details.bindings.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.form.details.bindings.open` | ActivityBar/Explorer/menu selection | `FormDetailsBindingsContribution.open` | `local shell selection` | `none` | `FormDetailsBindingsViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.form.details.bindings.refresh` | Refresh button or initial load | `FormDetailsBindingsApi.refresh` | `GET /api/leumitdb/form-details-bindings` | `query params from filter state` | `FormDetailsBindingsView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.form.details.bindings.validate` | Field blur, form submit, or explicit validate command | `FormDetailsBindingsApi.validate` | `POST /api/leumitdb/form-details-bindings/validate or backend validation service` | `FormDetailsBindingsRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.form.details.bindings.apply` | Primary action / Apply / Save / Compile | `FormDetailsBindingsApi.apply` | `POST /api/leumitdb/form-details-bindings` | `FormDetailsBindingsRequest` | `FormDetailsBindingsResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.form.details.bindings.cancel` | Cancel button or Escape | `FormDetailsBindingsDialog.cancel` | `local UI-only` | `none` | `FormDetailsBindingsViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/form-details-bindings.md` plus row `IRT-086` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-086`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/ui-binding-contract` | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/requirements]] | requirements input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/schemas/ui-binding.schema.json]] | schema input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.invalid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.valid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/contract-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/traceability-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| GF-IRT-086-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-086-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-086-003 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
