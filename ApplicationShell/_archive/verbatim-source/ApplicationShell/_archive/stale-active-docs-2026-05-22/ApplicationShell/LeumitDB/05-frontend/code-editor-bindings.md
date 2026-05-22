---
id: leumitdb-code-editor-bindings
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
testingDeps:
  - LeumitDB frontend running
  - SemanticShell code editor host implemented
---

# Code Editor Bindings

LeumitDB uses the SemanticShell CodeMirror `code` host for L1 preview SQL, L2 SQL-backed objects, L3 saved queries, and admin Function Pack Java source editing.

LeumitDB does not create a product-owned CodeMirror host.

## Bindings

| binding id | node kind | language id | completion provider | issue provider | commands |
|---|---|---|---|---|---|
| `l1Object.previewSql` | `l1Object` | `sql` | `leumitdb.sql` | `leumitdb.sql` | `previewVirtualDatabaseObject200` |
| `l2Object.sql` | `l2Object` | `sql` | `leumitdb.sql` | `leumitdb.sql` | `saveL2Object`, `previewVirtualDatabaseObject200`, `compileVirtualDatabase` |
| `l3SavedQuery.sql` | `l3SavedQuery` | `sql` | `leumitdb.sql` | `leumitdb.sql` | `saveL3SavedQuery`, `previewVirtualDatabaseObject200`, `compileVirtualDatabase` |
| `functionSource.code` | `functionSourceFile` | `java` | `leumitdb.functionPack.java` | `leumitdb.functionPack.java` | `saveFunctionSource`, `compileFunctionPack` |

## SQL language services

The LeumitDB SQL provider uses the current virtual database model context:

- L1 mappings;
- L2 objects;
- L3 saved queries;
- L0 tables/views through L1 authoring context;
- columns;
- published functions;
- selected function pack version pins.

Backend validation and compile issues map to code ranges.

## Java language services

The LeumitDB Java provider is admin-only and uses Function Pack context:

- Java syntax from SemanticShell `java` language registration;
- function API snippets;
- exported function annotation/name hints;
- backend compiler issues mapped to code ranges.

No regular user Java authoring surface is exposed.

## Targets

```text
code:l1Object[documentId]:line:column
code:l1Object[documentId]:range
code:l2Object[documentId]:line:column
code:l2Object[documentId]:range
code:l3SavedQuery[documentId]:line:column
code:l3SavedQuery[documentId]:range
code:functionSource[documentId]:line:column
code:functionSource[documentId]:range
```

Commands use SemanticShell command runtime.

UI bindings: [[ApplicationShell/LeumitDB/04-contracts/ui-bindings|ui-bindings]].

## Purpose

Define the LeumitDB contribution bindings to the SemanticShell reusable code editor host.

## Owner

- LeumitDB owns product providers and command ids.
- SemanticShell owns the code editor host.

## State

- Component state belongs to the shell code editor host.
- Server state cache carries loaded document text and issues.
- Backend saved data changes only through LeumitDB commands or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/LeumitDB/04-contracts/function-packs]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]

## UI behavior

- Render through SemanticShell code editor host.
- Blocking compile/save issues appear in editor-top banner and code-range markers.
- Secondary side bar reflects selected code range, symbol, or issue.

## Failure behavior

- Missing provider shows unsupported editor state instead of crashing.
- Backend failures return command/operation output and do not corrupt saved text.
- Compile failures do not publish.

## Checks

- SQL editor binding uses `hostOwner: shell` and `languageId: sql`.
- Java editor binding uses `hostOwner: shell` and `languageId: java`.
- Regular users cannot open editable Function Pack Java source.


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
| Reason | This note binds LeumitDB document kinds and language providers to the SemanticShell CodeMirror editor host. The product does not render a standalone CodeMirror component from this note; the shell host renders the UI. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]] for concrete SQL/Java editor placements.
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]] for L1/L2/L3 SQL editor reachability.
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]] for admin Java source reachability.
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] for the rendered reusable code editor host.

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

[[ApplicationShell/LeumitDB/05-frontend/code-editor-bindings#Required generated files manifest — 2026-05-20]] links code editor contract dependencies; generated outputs are consumed only through the shell host/adapters.

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Check that each listed binding id resolves to a consuming activity/surface and that regular users cannot open editable Function Pack Java source.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-082`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `leumitdb.frontend` and node `code.editor.bindings`. |
| ActivityBar item | `leumitdb.frontend` labelled `LeumitDB`. |
| ExplorerPane group/node | Group `Frontend`; node id `leumitdb.frontend.code.editor.bindings` labelled `Code Editor Bindings`. |
| EditorArea surface id | `leumitdb.code.editor.bindings.surface`. |
| SecondarySideBar behavior | Shows selected object details and allowed commands; shows empty guidance when no selection exists. |
| Panel behavior | Shows last command result, validation issues, query output, or operation log depending on command result target. |
| OverlayHost/dialog/toast behavior | Create/edit/delete/compile/apply operations that need confirmation or progress use OverlayHost/OperationDialog. |
| Current-user/session prerequisite | `GET /api/leumitdb/me` must succeed before this surface is reachable. |
| Role visibility | Admin-only commands are hidden or disabled for non-admin users; normal read commands remain visible when allowed by product policy. |
| Unauthenticated behavior | Redirect to login state; do not mount this contribution. |
| Forbidden behavior | Render forbidden state in EditorArea with no destructive controls. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.code.editor.bindings.open` | Code Editor Bindings | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.code.editor.bindings.open` | `data-testid="leumitdb.code.editor.bindings.open"; aria-label="Open Code Editor Bindings"` |
| `leumitdb.code.editor.bindings.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.code.editor.bindings.refresh` | `data-testid="leumitdb.code.editor.bindings.refresh"` |
| `leumitdb.code.editor.bindings.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.code.editor.bindings.filter.local` | `data-testid="leumitdb.code.editor.bindings.search"` |
| `leumitdb.code.editor.bindings.list` | Code Editor Bindings list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.code.editor.bindings.select` | `data-testid="leumitdb.code.editor.bindings.list"; role="tree" or role="table"` |
| `leumitdb.code.editor.bindings.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.code.editor.bindings.apply` | `data-testid="leumitdb.code.editor.bindings.primary"` |
| `leumitdb.code.editor.bindings.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.code.editor.bindings.select` | `data-testid="leumitdb.code.editor.bindings.details"` |
| `leumitdb.code.editor.bindings.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.code.editor.bindings.cancel` | `data-testid="leumitdb.code.editor.bindings.cancel"` |
| `leumitdb.code.editor.bindings.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.code.editor.bindings.submit` | `data-testid="leumitdb.code.editor.bindings.submit"` |
| `leumitdb.code.editor.bindings.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.code.editor.bindings.error"; role="alert"` |
| `leumitdb.code.editor.bindings.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.code.editor.bindings.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-082-001: Code Editor Bindings has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-082-002: Missing items `IR-02, IR-03, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-082-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-082-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/code-editor-bindings.md` plus row `IRT-082` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-082`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/code-editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/function-packs` | [[ApplicationShell/LeumitDB/04-contracts/function-packs]]; source spec [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/requirements]] | requirements input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/schemas/code-editor-binding.schema.json]] | schema input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/invalid-product-owned-host.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/valid-sql-code-editor-binding.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/executable-checks]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/requirements]] | requirements input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack-version.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/invalid-user-authored.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/valid-function-pack-version.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/contract-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/executable-checks]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/gap-closure-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| GF-IRT-082-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-082-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-082-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-082-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-082-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-082-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-082-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-082-008 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
