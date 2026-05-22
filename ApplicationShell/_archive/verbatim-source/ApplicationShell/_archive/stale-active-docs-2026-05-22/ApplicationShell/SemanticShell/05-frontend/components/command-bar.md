---
id: component-command-bar
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md
testingDeps:
  - AppShell renders in browser
  - command registry implemented
---

# CommandBar

`CommandBar` renders declared commands as visible actions.

## Placements

```text
global.topbar
activity.toolbar
explorer.toolbar
editor.toolbar
secondary.toolbar
panel.toolbar
```

## Command item

```ts
type CommandBarItem = {
  commandId: string
  label: string
  icon?: string
  enabled: boolean
  disabledReason?: string
  placement: string
}
```

## Behavior

Clicking a command:

```text
collect activity/primary/secondary/surface context
  -> open payload overlay if needed
  -> send CommandRequest
  -> render result in target: editor, Inspector, Panel, toast, or overlay
```

## Rules

- CommandBar only renders declared commands.
- Disabled commands should expose a reason when useful.
- Backend-changing commands go through command runtime.

## Purpose

Define the UI behavior for CommandBar.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/shell-components]]
- [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]]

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

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]
Task row: `IRT-236`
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
| `shell.command.bar.open` | CommandBar | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.command.bar.open` | `data-testid="shell.command.bar.open"; aria-label="Open CommandBar"` |
| `shell.command.bar.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.command.bar.refresh` | `data-testid="shell.command.bar.refresh"` |
| `shell.command.bar.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.command.bar.filter.local` | `data-testid="shell.command.bar.search"` |
| `shell.command.bar.list` | CommandBar list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.command.bar.select` | `data-testid="shell.command.bar.list"; role="tree" or role="table"` |
| `shell.command.bar.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.command.bar.apply` | `data-testid="shell.command.bar.primary"` |
| `shell.command.bar.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.command.bar.select` | `data-testid="shell.command.bar.details"` |
| `shell.command.bar.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.command.bar.cancel` | `data-testid="shell.command.bar.cancel"` |
| `shell.command.bar.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.command.bar.submit` | `data-testid="shell.command.bar.submit"` |
| `shell.command.bar.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.command.bar.error"; role="alert"` |
| `shell.command.bar.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.command.bar.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.command.bar.open` | ActivityBar/Explorer/menu selection | `CommandBarContribution.open` | `local shell selection` | `none` | `CommandBarViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.command.bar.refresh` | Refresh button or initial load | `CommandBarApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `CommandBarView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.command.bar.validate` | Field blur, form submit, or explicit validate command | `CommandBarApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `CommandBarCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.command.bar.apply` | Primary action / Apply / Save / Compile | `CommandBarApi.apply` | `POST SemanticShell command runtime service` | `CommandBarCommandInput` | `CommandBarCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.command.bar.cancel` | Cancel button or Escape | `CommandBarDialog.cancel` | `local UI-only` | `none` | `CommandBarViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/command-bar.md` plus row `IRT-236` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-236`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/command-validation-contract` | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/requirements]] | requirements input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/surface-theme-context.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/theme-state.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.invalid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.valid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/contract-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/executable-checks]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/traceability-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/requirements]] | requirements input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-request.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-result.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/validation-issue.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/commands/command-kinds.yaml]] | command catalog input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-request.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-result.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-request.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-result.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/contract-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/traceability-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-236-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-236-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-236-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-236-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-236-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-236-006 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-236-007 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/validation-issue.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `CommandBar`.
- Purpose: render declared commands as visible shell actions in approved placements.
- Owner: `SemanticShell`.
- Boundary: does not define commands inline and does not execute backend-changing behavior outside the command runtime.

### Reachability and shell placement

- Rendered only in declared placements: `global.topbar`, `activity.toolbar`, `explorer.toolbar`, `editor.toolbar`, `secondary.toolbar`, and `panel.toolbar`.
- Receives command items from the command registry filtered by current activity, primary selection, secondary selection, surface context, and placement.
- Commands that require payload open an overlay through `OverlayHost` before execution.

### Wireframe

```text
┌─ CommandBar: editor.toolbar ─────────────────────┐
│ [Refresh] [Apply] [Discard] [Command label]       │
│ disabled command exposes reason on focus/hover     │
└───────────────────────────────────────────────────┘
```

### Visual anatomy

- Horizontal toolbar or compact button group inside the owning shell region.
- Each command renders label text and optional icon from `CommandBarItem`.
- Disabled commands remain visible only when the placement policy requires visibility; otherwise unavailable commands may be hidden by registry filtering.
- Disabled reason is exposed by tooltip/status text where useful.
- CommandBar uses the owning region's spacing and toolbar density; it does not create a new shell region.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `command-bar.item` | `CommandBarItem.label` | Button | Optional `CommandBarItem.icon` | Declared placement toolbar | Collects shell context and executes command, or opens payload overlay when payload is required. | `CommandBarItem.enabled` is true and no blocking operation conflicts. | `CommandBarItem.disabledReason` or command validation reason. | `commandRegistry.execute(commandId, context)` or `shell.overlay.open(command-payload)`. | `Tab` focuses; `Enter` or `Space` activates. | `aria-label=<label>`; `aria-disabled` when disabled; `data-testid="command-bar.item.<commandId>"` |
| `command-bar.disabled-reason` | Disabled reason | Tooltip or inline status | N/A | Anchored to disabled command item | Presents why a visible command cannot run. | Command is visible and disabled with a reason. | Hidden when command is enabled or no reason is provided. | N/A display state. | `Escape` dismisses tooltip. | `role="tooltip"` or `role="status"`; `data-testid="command-bar.disabled-reason.<commandId>"` |
| `command-bar.payload-submit` | Submit command payload | Primary dialog action delegated to overlay | Optional command icon | `OverlayHost` command payload form opened from CommandBar | Submits collected payload to command runtime. | Payload form is valid and command remains enabled. | Field-level validation or stale context invalidates command. | `commandRegistry.execute(commandId, context, payload)`. | `Enter` submits only from valid form; `Escape` follows overlay cancel behavior. | Owned by `OverlayHost`; opener `data-testid="command-bar.item.<commandId>"` must be retained for focus return. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `command-bar.items` | Command button item | `CommandBarItem.label` | Optional `CommandBarItem.icon` | Command registry items for the placement | Toolbar button with disabled reason support | Registry placement and visibility filtering | Executes `commandId` or opens payload overlay | Empty toolbar when no commands are declared for placement |


N/A — `CommandBar` does not own tables, trees, or product lists. It renders a toolbar list of declared command buttons, but product data lists are owned by `ExplorerPane`, `EditorArea` surface hosts, `SecondarySideBar`, or `Panel`.

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `command-bar.disabled-reason` | Focus or hover on disabled command | Disabled reason | Read-only reason text | N/A tooltip is not a focus target | Closes on blur, pointer leave, or `Escape` | N/A display state |
| `command-bar.payload-overlay` | Payload-required command activation | Command payload label | Declared payload fields, submit, cancel | First invalid field or first payload field | Submit executes; cancel returns focus to command item | `shell.overlay.open(command-payload)` and `commandRegistry.execute` |


### State ownership

- Owns only local focus/hover state for tooltips and pending click affordances.
- Reads command visibility/enabled state from command registry and validation context.
- Reads active activity, primary selection, secondary selection, surface context, panel state, and overlay blocking state from shell store.
- Writes command requests and overlay requests; backend state changes occur only through command runtime.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `commandRegistry.resolve(placement, context)` | CommandBar render | Placement plus shell context | Local command registry. | Visible command list with enabled state and disabled reasons. | Empty toolbar or unsupported-state message in owning surface if registry fails. |
| `commandRegistry.execute(commandId, context)` | Enabled command activation | Command id and shell context; optional payload. | SemanticShell command runtime and typed backend API when command mutates or loads data. | Result routes to target: editor, secondary content, Panel, toast, or overlay. | Validation errors stay inline or in payload overlay; runtime errors route to owning surface, Panel, or OperationDialog. |
| `shell.overlay.open(command-payload)` | Command requires payload before execution | Command id, context, payload schema reference. | `OverlayHost`. | Payload form opens with focus and validates before submit. | Overlay error/validation summary; no command execution. |

### Validation and security

- Command ids must exist in `CommandRegistry` and be unique before rendering.
- Disabled commands must not execute through mouse, keyboard, or programmatic toolbar activation.
- Backend-changing commands must go through command runtime and same-origin/session/CSRF policy used by the frontend API.
- Payload fields are validated by the command-validation contract before submit.
- Labels, icons, and disabled reasons render as safe text/known icon ids, never raw HTML.

### Accessibility

- Toolbar has an accessible label derived from placement or owning region.
- Command buttons expose name, disabled state, and optional icon as decorative unless icon is the only visible content.
- Disabled reason is reachable on focus as well as hover.
- Payload overlay traps focus and returns focus to the originating command item.

### Design tokens and styling

- Use shell toolbar spacing, button height, icon size, focus ring, disabled opacity, hover background, active foreground, and tooltip tokens.
- Follow the owning region's density; do not define product-specific toolbar colors.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]], [[ApplicationShell/SemanticShell/04-contracts/theme-contract]], and [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]].
- Generated files: no CommandBar-specific generated file is declared here. Theme and command-validation generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] Only declared commands render in approved placements.
- [ ] Enabled command activation collects shell context and reaches command runtime or payload overlay.
- [ ] Disabled commands cannot run and expose useful disabled reasons when visible.
- [ ] Command results route to the declared shell target without creating a second shell.
- [ ] Validation and runtime failures remain visible in the owning shell surface.

### Verification steps

1. Render CommandBar in each approved placement with no commands, enabled commands, and disabled commands.
2. Verify keyboard and pointer activation execute only enabled commands.
3. Verify payload-required commands open `OverlayHost` and submit only valid payloads.
4. Verify backend-changing command requests pass through command runtime and failure states remain visible.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
