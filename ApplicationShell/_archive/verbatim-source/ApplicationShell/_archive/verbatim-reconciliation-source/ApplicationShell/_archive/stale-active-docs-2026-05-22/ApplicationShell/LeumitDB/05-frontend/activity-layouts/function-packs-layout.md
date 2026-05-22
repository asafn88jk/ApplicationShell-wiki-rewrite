---
id: leumitdb-function-packs-layout
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
  - ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md
testingDeps:
  - SemanticShell code editor host implemented
  - Function Pack backend implemented
---

# Function Packs Activity Layout

## Purpose

Admin-only authoring of Java function packs used by VDB SQL.

## ActivityBar

Entry:

```text
id: functionPacks.activity
label: Function Packs
icon: function/code icon
visible: admin users only
```

Regular users do not see this activity. They use published functions through SQL completion in VDB authoring.

## ExplorerPane

Header:

```text
Function Packs
```

No permanent New button appears in the ExplorerPane header.

Tree shape:

```text
functionPack
  functionSourceFile
```

Rows:

```text
pack name
Java source file name
```

Version history, compile status, and exported functions stay in editor surfaces, not tree columns.

Context menu:

```text
functionPack: Rename, Compile, Publish, Retire
functionSourceFile: Open source, Save
```

## EditorArea

Surface bindings:

```text
functionPack -> functionPack.form -> form-details
functionSourceFile -> functionSource.code -> code
```

### functionPack.form

Sections:

```text
Identity
  Name
  Display name

Published version
  Active version
  Published at

Exported functions
  SQL name, args, return type, deterministic
```

Command bar:

```text
[Compile]
[Publish]
[Retire]
```

### functionSource.code

Uses SemanticShell code editor surface:

```text
languageId: java
completionProviderId: leumitdb.functionPack.java
issueProviderId: leumitdb.functionPack.java
commands: saveFunctionSource, compileFunctionPack
```

Command bar:

```text
[Save]
[Compile]
```

Blocking issue banner example:

```text
Cannot publish function pack
Java compile failed. Fix the highlighted source issue and compile again.
```

## SecondarySideBar

For Java source:

```text
selected code range -> compile issue detail
selected function annotation/name -> exported function preview
```

For function pack form:

```text
selected exported function row -> signature detail
```

## Panel

Panel output is used for explicit compile result output only.

No separate issue dashboard is added.

## OverlayHost

OperationDialog is used for compile/publish/retire operations.

## Checks

- Activity hidden for regular user.
- Admin opens Java source in the generic SemanticShell code editor host.
- Compile failure highlights code ranges and shows editor-top blocking issue banner.
- Published exported functions become visible to SQL completion providers.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-077`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-07 — State ownership map | satisfied | See `IR-07` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.function.packs.layout.open` | Function Packs Activity Layout | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.function.packs.layout.open` | `data-testid="leumitdb.function.packs.layout.open"; aria-label="Open Function Packs Activity Layout"` |
| `leumitdb.function.packs.layout.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.function.packs.layout.refresh` | `data-testid="leumitdb.function.packs.layout.refresh"` |
| `leumitdb.function.packs.layout.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.function.packs.layout.filter.local` | `data-testid="leumitdb.function.packs.layout.search"` |
| `leumitdb.function.packs.layout.list` | Function Packs Activity Layout list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.function.packs.layout.select` | `data-testid="leumitdb.function.packs.layout.list"; role="tree" or role="table"` |
| `leumitdb.function.packs.layout.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.function.packs.layout.apply` | `data-testid="leumitdb.function.packs.layout.primary"` |
| `leumitdb.function.packs.layout.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.function.packs.layout.select` | `data-testid="leumitdb.function.packs.layout.details"` |
| `leumitdb.function.packs.layout.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.function.packs.layout.cancel` | `data-testid="leumitdb.function.packs.layout.cancel"` |
| `leumitdb.function.packs.layout.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.function.packs.layout.submit` | `data-testid="leumitdb.function.packs.layout.submit"` |
| `leumitdb.function.packs.layout.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.function.packs.layout.error"; role="alert"` |
| `leumitdb.function.packs.layout.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.function.packs.layout.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.function.packs.layout.open` | ActivityBar/Explorer/menu selection | `FunctionPacksLayoutContribution.open` | `local shell selection` | `none` | `FunctionPacksLayoutViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.function.packs.layout.refresh` | Refresh button or initial load | `FunctionPacksLayoutApi.refresh` | `GET /api/leumitdb/function-packs-layout` | `query params from filter state` | `FunctionPacksLayoutView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.function.packs.layout.validate` | Field blur, form submit, or explicit validate command | `FunctionPacksLayoutApi.validate` | `POST /api/leumitdb/function-packs-layout/validate or backend validation service` | `FunctionPacksLayoutRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.function.packs.layout.apply` | Primary action / Apply / Save / Compile | `FunctionPacksLayoutApi.apply` | `POST /api/leumitdb/function-packs-layout` | `FunctionPacksLayoutRequest` | `FunctionPacksLayoutResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.function.packs.layout.cancel` | Cancel button or Escape | `FunctionPacksLayoutDialog.cancel` | `local UI-only` | `none` | `FunctionPacksLayoutViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-07 state ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| `function.packs.layout.draft` | component state | empty draft or selected row | field edits/dialog input | not persisted | cancel, submit success, route change | component test |
| `function.packs.layout.activeSelection` | shell store | ExplorerPane/list/tree selection | user selection command | session only | activity change or object deletion | shell integration test |
| `function.packs.layout.serverData` | server state cache | refresh/API response | refresh/apply success | backend owns saved copy | logout, explicit refresh, stale marker | API integration test |
| `function.packs.layout.operation` | operation/progress state | command start | operation events and terminal result | operation log when backend provides it | terminal success/failure/cancel | operation test |
| `function.packs.layout.generatedDto` | generated DTO state | contract codegen output | contract generator command | repository artifact | contract pack change | contract-pack validator |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-077-001: Function Packs Activity Layout has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-077-002: Missing items `IR-03, IR-04, IR-07, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-077-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-077-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md` plus row `IRT-077` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-077`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/function-packs` | [[ApplicationShell/LeumitDB/04-contracts/function-packs]]; source spec [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/requirements]] | requirements input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack-version.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/invalid-user-authored.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/valid-function-pack-version.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/contract-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/executable-checks]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/gap-closure-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-077-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-077-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-077-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-077-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-077-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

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
| Component name | `FunctionPacksActivityLayout` |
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
| ActivityBar | `functionPacks.activity` labelled `Function Packs` with `function/code icon`. |
| ExplorerPane | Activity explorer renders only the tree described below for this activity. |
| EditorArea | Renders declared surface bindings for the selected tree node: `functionPack.form -> form-details; functionSource.code -> code`. |
| SecondarySideBar | Follows editor secondary selection and shows field, row, graph, code-range, operation, or empty guidance owned by the active surface. |
| Panel | Shows command output, validation summaries, preview/import/compile/restore logs, or empty state as declared by the activity. |
| OverlayHost/toast | Hosts OperationDialog, confirmation dialogs, command payload dialogs, and copy/success toasts declared below. |
| Session prerequisite | `GET /api/leumitdb/me` succeeds before this activity mounts. |
| Permissions | Role/ownership gates hide or disable restricted nodes and commands before dispatch. |
| Unauthenticated behavior | Login screen only; no activity tree or editor surface is mounted. |
| Unauthorized behavior | Forbidden EditorArea state or hidden activity/node with no destructive controls. |

### Wireframe

```text
┌ ActivityBar ┬ ExplorerPane: Function Packs ┬ EditorArea: selected surface ┬ SecondarySideBar ┐
│ Function Packs    │ functionPack
│            │   functionSourceFile │ command bar + host body │ selected detail │
│            │ empty/loading/error    │ validation/status    │ or guidance     │
└────────────┴────────────────────────┴──────────────────────┴─────────────────┘
Panel: activity output and diagnostics; OverlayHost: blocking operations and confirmations
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| ActivityBar item | Activity entry | `Function Packs` / `function/code icon` | visible, selected, hidden, disabled |
| Explorer header | Activity title and optional refresh/root command if declared in this file | `Function Packs` | loading, empty, failure |
| Explorer tree | Activity-specific grouping rows and domain nodes | node labels and icons from tree manifest | selected, expanded, collapsed, read-only, forbidden |
| Editor command bar | Commands for selected surface | labels from controls manifest | enabled, disabled with reason, pending |
| Editor host body | Form, table, graph, or code host resolved by surface binding | host title and field/table labels | loading, empty, dirty, valid, invalid, error |
| SecondarySideBar | Context detail for selected field/row/range/node | detail title and action labels | empty, selected, validation issue |
| Panel | Non-blocking output, preview, logs, diagnostics | tab labels from activity spec | empty, running, success, failure |
| OverlayHost | OperationDialog, confirmation, payload dialog | title and action labels from overlay manifest | open, blocked while running, terminal success, terminal error |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `functionPacks.activity.open` | Function Packs | activity button | code | ActivityBar | Activates admin-only Function Packs activity. | Current user is admin. | Hidden for non-admin. | `functionPacks.layout.open` | Enter/Space | `data-testid="activity.functionPacks"` |
| `functionPacks.pack.open` | Function pack | tree row | package | ExplorerPane | Opens function pack form. | Pack row exists. | No pack selected. | `functionPacks.pack.select` | Enter | `data-testid="functionPacks.pack.open"` |
| `functionPacks.source.open` | Java source | tree row | file-code | ExplorerPane | Opens Java CodeMirror host. | Source file row exists. | No source selected. | `functionPacks.source.select` | Enter | `data-testid="functionPacks.source.open"` |
| `functionPacks.source.save` | Save | primary button | save | Code host command bar | Saves Java source. | Source dirty and writable. | No changes, read-only, or invalid. | `saveFunctionSource` | Ctrl/Cmd+S | `data-testid="functionPacks.source.save"` |
| `functionPacks.compile` | Compile | button | play | Command bar | Compiles selected pack/source. | Admin and source present. | Compile already running or forbidden. | `compileFunctionPack` | Enter/Space | `data-testid="functionPacks.compile"` |
| `functionPacks.publish` | Publish | button | upload | Command bar | Publishes compiled exported functions. | Compile succeeded and pack has exports. | Compile failed, no exports, or forbidden. | `publishFunctionPack` | Enter/Space | `data-testid="functionPacks.publish"` |
| `functionPacks.retire` | Retire | destructive button | archive | Command bar | Opens retire confirmation. | Published pack selected. | No published version or forbidden. | `retireFunctionPack` | Enter/Space | `data-testid="functionPacks.retire"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| `functionPacks.layout.tree` | functionPack | Pack name | package | pack id/name/status | pack name with compile badge | alphabetic by pack name | select opens form | No function packs |
| `functionPacks.layout.tree` | functionSourceFile | Java source file name | file-code | source id/name | file name | pack order | select opens code host | No source files |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| `functionPacks.compileOperation` | Compile button | Compiling function pack | Progress log, issue summary, Close | Close after terminal result | Blocks publish until compile terminal result | `compileFunctionPack` | N/A |
| `functionPacks.publishOperation` | Publish button | Publishing function pack | Progress log, Publish result, Close | Close after terminal result | Blocks duplicate publish until terminal result | `publishFunctionPack` | N/A |
| `functionPacks.retireConfirm` | Retire button | Retire function pack | Cancel, Retire | Cancel | Escape/cancel restores focus | `retireFunctionPack` | Retire the published function pack version. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| `functionPacks.layout.activeSelection` | SemanticShell shell store | Activity or explorer selection | User selects tree row, table row, graph item, or editor field | Session state; reset on activity change or object deletion | Shell integration test |
| `functionPacks.layout.serverData` | Server state cache | Initial load or refresh command | Command/API success replaces cache | Invalidated by logout, explicit refresh, save, delete, compile, publish, import, or restore as applicable | API/component integration test |
| `functionPacks.layout.draft` | Component or host-local state | Selected object data or empty create model | Field edit, table edit, graph edit, code edit, dialog input | Discarded on cancel or persisted only through declared command/API | Component test |
| `functionPacks.layout.operation` | Operation/progress state | Command start | Operation events and terminal result | Cleared after terminal success/failure and evidence is routed to Panel when configured | OperationDialog test |
| `functionPacks.layout.generatedDto` | Generated contract DTO state | Contract codegen output or handwritten fallback declared by packet | Updated only by contract/codegen change | Repository artifact; no runtime mutation | Contract-pack validator |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open FunctionPacksActivityLayout | `functionPacks.layout.open` | Contribution activity or tree selection handler | Local shell selection | `none` | `FunctionPacksActivityLayoutViewState` | Selects activity/node and resolves declared surface binding | Forbidden or empty state without shell crash |
| Refresh FunctionPacksActivityLayout | `functionPacks.layout.refresh` | Activity or surface refresh handler | Typed LeumitDB frontend API or command runtime service | Filter/selection query DTO | `FunctionPacksActivityLayoutView` | Replaces server cache and clears stale marker | Keeps previous data marked stale and shows Panel/EditorArea error |
| Validate FunctionPacksActivityLayout | `functionPacks.layout.validate` | Field blur, command preflight, or explicit validate handler | Backend validation service when persistence or semantic validation is required | `FunctionPacksActivityLayoutCommandInput` | `ValidationIssue[]` | Enables action or renders field/summary issues | Blocks unsafe command and focuses first issue |
| Apply primary change | `functionPacks.layout.apply` | CommandBar or host submit handler | Declared backend command/API for selected object | `FunctionPacksActivityLayoutCommandInput` | `FunctionPacksActivityLayoutCommandResult` | Persists data, refreshes affected surfaces, routes result to Panel when configured | No partial UI commit; typed error remains visible |
| Cancel local edit | `functionPacks.layout.cancel` | Escape key, Cancel button, or host discard handler | Local UI-only | `none` | `FunctionPacksActivityLayoutViewState` | Discards unsaved draft and restores focus to trigger | N/A: local cancel cannot fail |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Required fields, selection prerequisites, dirty-state checks, disabled reasons, and destructive confirmation text are enforced before dispatch. |
| Backend validation | yes | Backend command/API remains authoritative for persistence, ownership, uniqueness, runtime availability, compile, publish, import, restore, and delete rules as applicable. |
| Product-rule validation | yes | LeumitDB permission and domain rules decide visible nodes, editable fields, and allowed commands. |
| Permission/security | yes | Browser calls use the authenticated LeumitDB session; unauthorized nodes are hidden or render a forbidden state with no destructive controls. |
| CSRF/session | yes | Same-origin session and CSRF policy from the LeumitDB frontend API applies to mutating calls. |
| SHACL/Jena | conditional | N/A: function packs use Java compile validation and backend product rules, not RDF graph validation. |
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
