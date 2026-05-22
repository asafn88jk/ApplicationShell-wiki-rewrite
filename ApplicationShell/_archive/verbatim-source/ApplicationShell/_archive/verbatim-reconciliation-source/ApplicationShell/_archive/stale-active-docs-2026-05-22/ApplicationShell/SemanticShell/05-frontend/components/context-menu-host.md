---
id: component-context-menu-host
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

# ContextMenuHost

`ContextMenuHost` renders right-click and overflow menus from declared commands.

## Menu entry points

```text
explorer node
editor surface background
editor surface item
secondary selection
panel item
```

## Behavior

```text
context source
  -> resolve command placements
  -> filter by selection and enabled state
  -> render menu
  -> execute selected command through normal command path
```

## Rules

- Context menus do not define commands inline.
- Menu command ids must exist in CommandRegistry.
- Context menus do not bypass validation.

## Purpose

Define the UI behavior for ContextMenuHost.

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
Task row: `IRT-237`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.context.menu.host.open` | ContextMenuHost | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.context.menu.host.open` | `data-testid="shell.context.menu.host.open"; aria-label="Open ContextMenuHost"` |
| `shell.context.menu.host.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.context.menu.host.refresh` | `data-testid="shell.context.menu.host.refresh"` |
| `shell.context.menu.host.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.context.menu.host.filter.local` | `data-testid="shell.context.menu.host.search"` |
| `shell.context.menu.host.list` | ContextMenuHost list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.context.menu.host.select` | `data-testid="shell.context.menu.host.list"; role="tree" or role="table"` |
| `shell.context.menu.host.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.context.menu.host.apply` | `data-testid="shell.context.menu.host.primary"` |
| `shell.context.menu.host.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.context.menu.host.select` | `data-testid="shell.context.menu.host.details"` |
| `shell.context.menu.host.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.context.menu.host.cancel` | `data-testid="shell.context.menu.host.cancel"` |
| `shell.context.menu.host.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.context.menu.host.submit` | `data-testid="shell.context.menu.host.submit"` |
| `shell.context.menu.host.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.context.menu.host.error"; role="alert"` |
| `shell.context.menu.host.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.context.menu.host.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/context-menu-host.md` plus row `IRT-237` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-237`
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
| GF-IRT-237-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-237-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-237-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-237-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-237-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-237-006 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-237-007 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/validation-issue.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `ContextMenuHost`.
- Purpose: render right-click and overflow menus from declared command placements.
- Owner: `SemanticShell`.
- Boundary: does not define commands inline, does not bypass command validation, and does not persist backend data directly.

### Reachability and shell placement

- Mounted once by `AppShell` or by shell region providers so menus can escape pane clipping.
- Entry points: explorer node, editor surface background, editor surface item, secondary selection, and panel item.
- Menu actions execute through the same command path as visible `CommandBar` actions.

### Wireframe

```text
context source ── right click / overflow ──► ┌───────────────┐
                                             │ Command label  │
                                             │ Disabled item  │
                                             │ Separator      │
                                             │ Command label  │
                                             └───────────────┘
```

### Visual anatomy

- Floating menu panel with themed surface, border, elevation, and compact menu-item spacing.
- Menu item label and optional command icon come from the command registry.
- Disabled menu items show disabled reason when useful.
- Separators or grouping may reflect command placement grouping from the registry; they do not create new commands.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `context-menu-host.invoker` | Context menu source | Right-click target or overflow button | Optional overflow icon when invoked from button | Explorer node, editor background, editor item, secondary selection, or panel item | Opens context menu for the source and shell context. | Source exists and command registry can resolve a placement. | No menu opens when no command placement applies. | `contextMenu.resolve(source, context)`. | `Shift+F10` or context-menu key opens for focused source; overflow button uses `Enter` or `Space`. | Source keeps its own role; overflow uses `aria-haspopup="menu"`; `data-testid="context-menu.invoker.<sourceId>"` |
| `context-menu-host.menu` | Context menu | Menu | N/A | Floating overlay anchored to invoker or pointer | Displays resolved command items. | At least one visible command is resolved. | Not rendered when command list is empty. | Local menu state. | Arrow keys move between items; `Home`/`End` jump; `Escape` closes. | `role="menu"`; `data-testid="context-menu.menu"` |
| `context-menu-host.menu-item` | Command label | Menu item | Optional command icon | Inside menu | Executes selected command through command runtime or opens payload overlay. | Command is enabled in current context. | Disabled when registry/validation returns disabled state; reason shown on focus/hover when provided. | `commandRegistry.execute(commandId, context)`. | `Enter` or `Space` activates; pointer click activates. | `role="menuitem"`; `aria-disabled` when disabled; `data-testid="context-menu.item.<commandId>"` |
| `context-menu-host.disabled-reason` | Disabled reason | Tooltip/status text | N/A | Anchored to disabled menu item | Explains why the menu command cannot run. | Disabled item has reason. | Hidden when enabled or reason absent. | N/A display state. | `Escape` dismisses with menu close. | `role="tooltip"` or `aria-describedby`; `data-testid="context-menu.disabled-reason.<commandId>"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `context-menu-host.direct-table-list-tree` | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A — ContextMenuHost owns transient menus, which are covered by the overlay/menu manifest |


N/A — `ContextMenuHost` owns only a transient menu, not a product table/tree/list. Source components own any underlying explorer tree, editor item list, secondary content, or panel content.

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `context-menu-host.menu` | Right-click, context-menu key, `Shift+F10`, or overflow button | Context menu | Resolved command menu items and disabled reasons | First enabled item or first visible item | Closes on command activation, `Escape`, outside click, source removal, or focus loss | `contextMenu.resolve` and `commandRegistry.execute` |
| `context-menu-host.payload-overlay` | Payload-required menu command | Command payload label | Declared payload fields, submit, cancel | First invalid field or first payload field | Submit executes; cancel returns focus to source/menu opener | `shell.overlay.open(command-payload)` |


### State ownership

- Owns transient open menu state, anchor/pointer position, highlighted item, and local disabled-reason tooltip state.
- Reads active activity, primary selection, secondary selection, surface context, panel item context, and command registry state.
- Writes command requests and overlay requests only.
- Does not own product data, selections beyond source context, or command implementation behavior.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `contextMenu.resolve` | Context-menu invocation | Source kind, source id, placement, shell context | Local command registry filter. | Menu opens with visible command items or no-op when empty. | Menu does not open; optional shell diagnostic for invalid source. |
| `commandRegistry.execute(commandId, context)` | Enabled menu-item activation | Command id and context from source. | SemanticShell command runtime or typed backend API. | Menu closes and result routes to declared target. | Menu closes only if safe; validation/runtime failure remains visible in owning surface, Panel, or overlay. |
| `shell.overlay.open(command-payload)` | Payload-required menu command | Command id and context. | `OverlayHost`. | Payload form opens. | No backend call; validation summary appears in overlay. |

### Validation and security

- Menu command ids must exist in `CommandRegistry`; unknown ids are omitted and diagnosed.
- Context source must be normalized to a typed shell context before command execution.
- Disabled items must not execute through keyboard, pointer, or direct menu callbacks.
- Backend-changing commands use command runtime and existing session/CSRF policy.
- Menu labels and disabled reasons render as safe text.

### Accessibility

- Use WAI-ARIA menu/menuitem semantics for transient menus.
- Support keyboard invocation from focused source with context-menu key or `Shift+F10`.
- Maintain focus highlight and close on `Escape` with focus returning to invoker.
- Disabled state and reason must be perceivable to keyboard and assistive technology users.

### Design tokens and styling

- Use shell menu surface, border, elevation, shadow, item hover, item disabled, separator, icon, typography, and focus tokens.
- Do not use activity-specific colors except through declared semantic tokens.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]], [[ApplicationShell/SemanticShell/04-contracts/theme-contract]], and [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]].
- Generated files: no ContextMenuHost-specific generated file is declared here. Theme and command-validation generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] Context menus open from all documented entry points when commands are declared.
- [ ] Menu items are resolved from `CommandRegistry`; no inline command definitions exist in the menu.
- [ ] Disabled menu items do not execute and expose reasons when available.
- [ ] Enabled item activation follows the normal command path and validation.
- [ ] Empty command sets do not crash or show misleading menus.

### Verification steps

1. Invoke menus by pointer and keyboard from explorer, editor, secondary, and panel contexts.
2. Verify resolved items match command registry placement and context filters.
3. Verify disabled item keyboard/pointer activation is blocked.
4. Verify payload-required and backend-changing commands route through `OverlayHost` or command runtime.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
