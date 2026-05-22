---
id: component-secondary-side-bar
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - AppShell renders in browser
---

# SecondarySideBar

`SecondarySideBar` is the shell region for contributed secondary content for the active editor surface variant.

Inspector is one possible secondary content role. The region is not named Inspector because contributions may use it for other secondary views tied to the active editor variant and secondary selection.

## Shows

Depending on the active editor variant and registered secondary content, the region may show:

- inspector/details for selected graph node, graph edge, table row, code range, or form field;
- secondary-selection command bar;
- contextual validation issues;
- narrow helper views declared by the active surface binding.

## Visibility

- Hidden when there is no active secondary selection and no active surface variant contribution requests a secondary view.
- Opens when secondary selection is set by the active editor surface variant.
- Can be hidden/shown by the user when an active secondary selection exists.
- Clears and hides when primary selection changes or active surface variant changes, unless the next active variant explicitly maps the old secondary selection.
- Horizontally resizable.

## Inputs

```ts
type SecondarySideBarInput = {
  primarySelection: PrimarySelection
  secondarySelection?: SecondarySelection
  surfaceContext: SurfaceContext
  surfaceVariantId: string
  content?: SecondaryContentContribution
}

type SecondaryContentContribution = {
  id: string
  label: string
  kind: 'inspector' | 'validation' | 'details' | 'custom'
  bindingId: string
  surfaceVariantId?: string
  targetKinds: string[]
  commandIds?: string[]
}
```

## Empty state

When the region is visible but the active contribution has no target selected, show concise instructional text from the contribution or the default:

```text
No item selected
Select an item in the editor.
```

## Rules

- SecondarySideBar is not an independent navigation tree.
- SecondarySideBar content depends on the active editor surface variant and explicit contribution registration.
- Inspector is a secondary content kind, not the whole region.
- SecondarySideBar may show forms/tables/lists, but it is not the primary editor for the explorer node.
- Secondary selection clears when primary selection or active surface variant changes, unless an explicit variant mapping exists.

## Purpose

Define the UI behavior for SecondarySideBar.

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
Task row: `IRT-243`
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
| `shell.secondary.side.bar.open` | SecondarySideBar | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.secondary.side.bar.open` | `data-testid="shell.secondary.side.bar.open"; aria-label="Open SecondarySideBar"` |
| `shell.secondary.side.bar.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.secondary.side.bar.refresh` | `data-testid="shell.secondary.side.bar.refresh"` |
| `shell.secondary.side.bar.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.secondary.side.bar.filter.local` | `data-testid="shell.secondary.side.bar.search"` |
| `shell.secondary.side.bar.list` | SecondarySideBar list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.secondary.side.bar.select` | `data-testid="shell.secondary.side.bar.list"; role="tree" or role="table"` |
| `shell.secondary.side.bar.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.secondary.side.bar.apply` | `data-testid="shell.secondary.side.bar.primary"` |
| `shell.secondary.side.bar.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.secondary.side.bar.select` | `data-testid="shell.secondary.side.bar.details"` |
| `shell.secondary.side.bar.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.secondary.side.bar.cancel` | `data-testid="shell.secondary.side.bar.cancel"` |
| `shell.secondary.side.bar.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.secondary.side.bar.submit` | `data-testid="shell.secondary.side.bar.submit"` |
| `shell.secondary.side.bar.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.secondary.side.bar.error"; role="alert"` |
| `shell.secondary.side.bar.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.secondary.side.bar.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.secondary.side.bar.open` | ActivityBar/Explorer/menu selection | `SecondarySideBarContribution.open` | `local shell selection` | `none` | `SecondarySideBarViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.secondary.side.bar.refresh` | Refresh button or initial load | `SecondarySideBarApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `SecondarySideBarView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.secondary.side.bar.validate` | Field blur, form submit, or explicit validate command | `SecondarySideBarApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `SecondarySideBarCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.secondary.side.bar.apply` | Primary action / Apply / Save / Compile | `SecondarySideBarApi.apply` | `POST SemanticShell command runtime service` | `SecondarySideBarCommandInput` | `SecondarySideBarCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.secondary.side.bar.cancel` | Cancel button or Escape | `SecondarySideBarDialog.cancel` | `local UI-only` | `none` | `SecondarySideBarViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar.md` plus row `IRT-243` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-243`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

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

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-243-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-243-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `SecondarySideBar`.
- Purpose: shell region for secondary content tied to the active editor surface variant and secondary selection.
- Owner: `SemanticShell`.
- Boundary: not an independent navigation tree and not the primary editor for the explorer node; Inspector is one possible content kind, not the whole region.

### Reachability and shell placement

- Right side region inside `AppShell`, adjacent to `EditorArea`.
- Opens when active editor surface emits a secondary selection or when the active surface variant contribution requests visible secondary content.
- Clears/hides when primary selection or active surface variant changes unless explicit mapping preserves secondary selection.

### Wireframe

```text
┌─ SecondarySideBar ─┐
│ Header: Details    │ [hide]
│ CommandBar          │
├─────────────────────┤
│ Empty: No item      │
│ or contributed      │
│ inspector/details   │
└─────────────────────┘
```

### Visual anatomy

- Header shows active secondary content label/kind.
- Optional secondary toolbar hosts commands declared by the active secondary content contribution.
- Body shows empty instructional text or contributed secondary content.
- Right-edge/left-edge resize handle supports horizontal resizing.
- Collapse/hide control is available when active secondary selection or contribution exists.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `secondary-side-bar.toggle` | Show or hide secondary side bar | Toggle button | Panel/collapse icon | SecondarySideBar header or shell edge | Hides/shows the secondary region without changing primary selection. | Active secondary selection exists or active variant requests secondary view. | Hidden when no secondary selection and no contribution requires the region. | `shell.secondary.toggle()`. | `Enter`/`Space` toggles. | `aria-expanded=<open>`; `aria-controls="secondary-side-bar.region"`; `data-testid="secondary-side-bar.toggle"` |
| `secondary-side-bar.resize-handle` | Resize secondary side bar | Resize handle/separator | N/A | Edge between EditorArea and SecondarySideBar | Horizontally resizes region within layout constraints. | SecondarySideBar is visible. | Hidden when region is collapsed. | `shell.layout.update({ secondaryWidth })`. | Arrow keys adjust size when focused if keyboard resize is implemented. | `role="separator"`; `aria-orientation="vertical"`; `data-testid="secondary-side-bar.resize"` |
| `secondary-side-bar.command-bar` | Secondary commands | CommandBar placement host | Command icons from registry | SecondarySideBar toolbar | Renders commands tied to active secondary selection/content. | Active content contribution declares commands. | Hidden when no commands are declared or no target selected. | `CommandBar` with placement `secondary.toolbar`. | Delegated to `CommandBar`. | `data-testid="secondary-side-bar.command-bar"` |
| `secondary-side-bar.content` | Secondary content label | Complementary region | Optional contribution icon | SecondarySideBar body | Renders inspector/details/validation/custom content for current secondary selection. | Matching secondary content contribution exists. | Unsupported/empty state when no target or contribution exists. | Secondary content contribution renderer. | Delegated to content renderer. | `role="complementary"`; `aria-label=<content label>`; `data-testid="secondary-side-bar.content"` |
| `secondary-side-bar.empty` | No item selected | Empty state | N/A | SecondarySideBar body | Shows default or contributed instructional text. | Region visible but active contribution has no target selected. | Hidden when secondary target content exists. | N/A display state. | N/A. | `role="status"`; `data-testid="secondary-side-bar.empty"` |
| `secondary-side-bar.validation-summary` | Contextual validation issues | Alert/status region | N/A | SecondarySideBar body or toolbar | Shows validation issues for secondary target. | Active secondary content reports issues. | Hidden when no issues exist. | Validation events from surface/command contract. | Focusable only when actionable. | `role="alert"` for blocking issues or `role="status"` for passive issues; `data-testid="secondary-side-bar.validation"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `secondary-side-bar.direct-table-list-tree` | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A — SecondarySideBar hosts contribution content; contribution specs own any form/table/list manifest |


N/A — `SecondarySideBar` does not own a canonical table, tree, or list. A contributed secondary content view may render a form/table/list, but that manifest belongs to the contribution or surface contract because the region itself only hosts secondary content.

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `secondary-side-bar.direct-overlay-menu-popover` | N/A | N/A | N/A | N/A | N/A — SecondarySideBar delegates payloads, confirmations, and context menus | N/A — no owned overlay/menu/popover |


N/A — `SecondarySideBar` does not own dialogs, menus, or popovers. Secondary commands that need payload/confirmation use `OverlayHost`, and secondary item context menus use `ContextMenuHost` when declared.

### State ownership

- Owns local open/collapsed state, width, resize interaction state, and focus inside the region chrome.
- Reads primary selection, secondary selection, surface context, surface variant id, secondary content contribution, and command registry state.
- Writes secondary visibility/layout updates and secondary command requests.
- Does not own primary editor model or backend saved data.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `shell.secondary.setSelection` | Editor surface emits secondary target | `SecondarySelection`. | Shell selection state. | Region opens/updates with matching contribution. | Invalid target shows empty/unsupported state. |
| `shell.secondary.clear` | Primary selection or variant changes without mapping | Current primary/variant context. | Shell selection state. | Region hides or shows default empty contribution as declared. | Previous secondary content is not retained incorrectly. |
| `shell.secondary.toggle` | Toggle button | Desired open state. | Shell layout state. | Region hides/shows without changing primary selection. | No-op when no secondary context exists. |
| `shell.layout.update(secondaryWidth)` | Resize handle | New width. | Shell layout state. | Width updates within constraints. | Invalid width rejected; previous width retained. |
| `commandRegistry.execute` | Secondary toolbar command | Command id, primary selection, secondary selection, surface context. | Command runtime. | Secondary content, editor, Panel, toast, or overlay updates as declared. | Validation/runtime failure shown in secondary region, Panel, or OperationDialog. |

### Validation and security

- Secondary content contribution ids and target kinds must be declared and compatible with active surface variant.
- Secondary selection clears on primary/variant changes unless an explicit mapping exists.
- Secondary commands must validate against current primary and secondary context before execution.
- Content labels/issues render as safe text; custom content enters only through declared shell adapters.
- Read-only secondary targets cannot expose mutating commands unless authorized by command validation.

### Accessibility

- Region uses complementary semantics and has a label from active content contribution.
- Toggle announces expanded/collapsed state and controls relationship.
- Resize handle is keyboard reachable when implemented.
- Empty state is concise and announced as status.
- Focus does not move into SecondarySideBar unless user action or explicit selection behavior requires it.

### Design tokens and styling

- Use secondary panel background, border, width, resize handle, header, toolbar, empty-state, validation, focus-ring, and muted text tokens from theme contract.
- Do not define Inspector-specific hard-coded styles at the region level.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract]].
- Generated files: no SecondarySideBar-specific generated file is declared here. Theme generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] SecondarySideBar appears only when secondary selection or active contribution requires it.
- [ ] Region clears/hides on primary or variant changes unless explicit mapping preserves selection.
- [ ] Empty state uses default or contributed instructional text.
- [ ] Secondary commands route through `CommandBar`/command runtime and do not bypass validation.
- [ ] Region may host contributed forms/tables/lists but does not become an independent explorer or primary editor.

### Verification steps

1. Render with no secondary selection, with a selected target, and with a contribution requiring visible secondary content.
2. Verify primary selection and variant changes clear or map secondary selection correctly.
3. Verify toggle, resize, empty state, and command toolbar keyboard behavior.
4. Verify validation/error states remain in secondary region, Panel, or OperationDialog as declared.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
