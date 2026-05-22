---
id: component-editor-area
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md
testingDeps:
  - AppShell renders in browser
  - surface host registry implemented
---

# EditorArea

`EditorArea` hosts the active editor surface variant for the selected explorer node.

## Resolves

```text
primary selection
  -> node class
  -> editor surface set
  -> active surface variant
  -> surface binding
  -> surface host kind
  -> surface model loader
  -> EditorSurfaceHost
```

## Shows

- loading state
- empty state
- unsupported binding error
- editor surface variant switcher when the surface set has more than one variant
- editor surface host
- variant-specific surface command bar
- surface validation markers
- dirty/apply/discard state where relevant

## Emits

- variant-specific secondary selection changes
- surface change events
- command requests
- panel focus requests
- overlay requests

## Rules

- EditorArea is not a dashboard/card grid.
- EditorArea does not host unrelated mini-apps.
- Product-specific editing enters through declared surface variants, surface bindings, and narrow render adapters.
- Backend-changing actions go through command runtime.
- Switching variants keeps the same primary selection.
- Switching variants clears SecondarySideBar state unless the target variant declares an explicit selection mapping.
- Dirty variant state prompts save/discard/cancel before switching.

## Purpose

Define the UI behavior for EditorArea.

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
- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]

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
Task row: `IRT-238`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.editor.area.open` | ActivityBar/Explorer/menu selection | `EditorAreaContribution.open` | `local shell selection` | `none` | `EditorAreaViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.editor.area.refresh` | Refresh button or initial load | `EditorAreaApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `EditorAreaView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.editor.area.validate` | Field blur, form submit, or explicit validate command | `EditorAreaApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `EditorAreaCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.editor.area.apply` | Primary action / Apply / Save / Compile | `EditorAreaApi.apply` | `POST SemanticShell command runtime service` | `EditorAreaCommandInput` | `EditorAreaCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.editor.area.cancel` | Cancel button or Escape | `EditorAreaDialog.cancel` | `local UI-only` | `none` | `EditorAreaViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/editor-area.md` plus row `IRT-238` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-238`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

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
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/requirements]] | requirements input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/schemas/editor-surface-binding.schema.json]] | schema input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.invalid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.valid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-238-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-238-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-238-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-238-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `EditorArea`.
- Purpose: host the active editor surface variant for the selected explorer node.
- Owner: `SemanticShell`.
- Boundary: resolves declared surface variants and bindings; it is not a dashboard, card grid, unrelated mini-app host, or backend persistence layer.

### Reachability and shell placement

- Main central region inside `AppShell`, between `ExplorerPane` and `SecondarySideBar`, above `Panel`.
- Reached after a primary selection is set by `ExplorerPane` or initial activity selection.
- Emits secondary selection, surface change, command request, panel focus, and overlay request events to shell state.

### Wireframe

```text
┌──────────────────────── EditorArea ────────────────────────┐
│ Header: selected node label | Variant switcher | CommandBar │
├─────────────────────────────────────────────────────────────┤
│ Loading / empty / unsupported / dirty prompt state           │
│ or EditorSurfaceHost for active surface variant              │
│ Validation markers and surface-owned content                 │
└─────────────────────────────────────────────────────────────┘
```

### Visual anatomy

- Header/toolbar area for selected context, surface variant switcher, and variant-specific `CommandBar`.
- Body area for loading, empty, unsupported binding error, or `EditorSurfaceHost`.
- Dirty state affordance for apply/discard where the active surface declares editable state.
- Validation markers remain attached to the relevant surface or shell error area.
- No unrelated cards, dashboards, or arbitrary custom panes outside declared surface hosts.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `editor-area.variant-switcher` | Surface variant label | Tabs, segmented control, or select | Optional variant icon | EditorArea header | Switches active surface variant for the same primary selection. | Surface set has more than one variant and no blocking operation prevents switching. | Disabled while active variant has dirty state until save/discard/cancel decision is made. | `shell.editor.setVariant(variantId)`. | Arrow keys or native select keys move focus; `Enter`/`Space` activates tab option. | `aria-label="Editor surface variant"`; selected option has `aria-selected` or native selected state; `data-testid="editor-area.variant-switcher"` |
| `editor-area.command-bar` | Surface commands | CommandBar placement host | Command icons from registry | EditorArea toolbar | Renders variant-specific commands for active surface context. | Active surface binding exists. | Hidden or disabled when no surface context is available. | `CommandBar` with placement `editor.toolbar`. | Delegated to `CommandBar`. | `data-testid="editor-area.command-bar"` |
| `editor-area.surface-host` | Editor surface | Surface host container | N/A | EditorArea body | Hosts declared active surface adapter and relays surface events. | Primary selection, surface binding, and host kind resolve successfully. | Shows loading, empty, or unsupported state when not resolvable. | `surfaceHostRegistry.render(binding, model)`. | Delegated to active surface host. | `role="main"` or labelled region; `data-testid="editor-area.surface-host"` |
| `editor-area.apply` | Apply | Button | Optional command icon | Dirty state toolbar or surface command bar | Applies dirty variant state through command runtime when relevant. | Active surface has valid dirty state and apply command is enabled. | Disabled when validation fails, command is pending, or surface is read-only. | Declared apply command via command runtime. | `Enter`/`Space` on button; command shortcut only if registered. | `data-testid="editor-area.apply"`; disabled reason linked with `aria-describedby` when present. |
| `editor-area.discard` | Discard | Button | Optional discard icon | Dirty state toolbar or dirty-switch prompt | Discards unsaved variant draft and restores persisted/current loaded model. | Active surface has dirty state. | Hidden when there is no dirty state. | Local surface draft discard or declared command when required by surface contract. | `Enter`/`Space` on button. | `data-testid="editor-area.discard"` |
| `editor-area.validation-summary` | Validation issues | Alert/status region | N/A | Header/body near surface | Shows surface validation markers or summary. | Validation issues exist. | Hidden when no issues exist. | Validation events from surface or command-validation contract. | Focusable only when summary has actionable links. | `role="alert"` for blocking validation or `role="status"` for passive summary; `data-testid="editor-area.validation-summary"` |
| `editor-area.empty` | No selection | Empty state | N/A | EditorArea body | Explains that no primary selection or no supported surface is available. | No primary selection or empty activity state. | Hidden when active surface is available. | N/A display state. | N/A unless empty state has action provided by declared command. | `role="status"`; `data-testid="editor-area.empty"` |
| `editor-area.unsupported` | Unsupported binding | Error/unsupported state | N/A | EditorArea body | Shows clear unsupported binding error instead of crashing. | Surface set or host kind cannot be resolved. | Hidden when binding resolves. | N/A display state; shell diagnostic may be emitted. | Focus error heading on transition if blocking. | `role="alert"`; `data-testid="editor-area.unsupported"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `editor-area.direct-table-list-tree` | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A — EditorArea delegates body tables, trees, and lists to the active `EditorSurfaceHost` contract |


N/A — `EditorArea` does not own a canonical table, tree, or list. Any table/tree/list inside the body belongs to the active `EditorSurfaceHost` adapter and must be specified by that surface contract or contribution, not by `EditorArea`.

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `editor-area.dirty-switch-confirm` | Variant switch attempted while dirty | Unsaved changes | Apply/save, discard, cancel | Safest non-destructive action | Apply/discard continues switch; cancel returns focus to variant control | `shell.overlay.open(confirm)` and declared apply/discard command |
| `editor-area.command-payload` | Surface command requiring payload | Command payload label | Declared payload fields, submit, cancel | First invalid field or first field | Submit executes; cancel returns focus to command | `shell.overlay.open(command-payload)` |
| `editor-area.context-menu` | Surface background or item context request | Editor context menu | Resolved editor commands | First enabled item | Closes by context menu policy | `ContextMenuHost` |


### State ownership

- Owns active variant UI selection for the current primary selection only when represented in shell state.
- Owns local loading/error presentation and transient dirty-switch prompt request state.
- Reads primary selection, surface set, active variant, surface binding, model loader state, validation state, and command registry state.
- Writes secondary selection, surface change events, command requests, panel focus requests, and overlay requests.
- Does not own backend saved data; apply/save behavior runs through command runtime or typed backend API.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `surfaceHostRegistry.resolve` | Primary selection or variant change | Primary selection, node class, variant id. | SemanticShell surface registry. | Active binding and host kind selected. | Unsupported binding state. |
| `surfaceModelLoader.load` | Resolved active binding | Surface context and primary selection. | Declared surface model loader or backend API. | Loaded model passed to `EditorSurfaceHost`. | Loading error shown in `EditorArea`; previous safe model retained only if contract allows stale display. |
| `shell.editor.setVariant` | Variant switcher activation | Variant id and current primary selection. | Shell editor state. | Variant changes and secondary selection clears unless explicit mapping exists. | Dirty prompt opens or unsupported state remains. |
| `commandRegistry.execute` | Editor toolbar command | Command id, primary selection, active variant, surface context. | Command runtime. | Result routes to editor, secondary region, Panel, toast, or overlay. | Validation/runtime error visible in editor, Panel, or OperationDialog. |
| `shell.secondary.setSelection` | Surface emits secondary selection | Typed secondary selection. | Shell selection state. | `SecondarySideBar` updates/opens. | Invalid selection ignored with diagnostic. |

### Validation and security

- Surface variants, binding ids, and host kinds must resolve from declared contributions only.
- Dirty apply commands validate through command-validation or surface contract before backend mutation.
- Switching variants cannot silently discard dirty state.
- Surface adapters cannot create a second shell; they render only inside `EditorSurfaceHost` and use shell APIs for commands/overlays.
- Backend calls use typed APIs or command runtime with session/CSRF policy.

### Accessibility

- EditorArea is labelled by active selection and/or active surface variant.
- Loading, empty, unsupported, and validation states are announced with status/alert semantics.
- Variant switcher exposes selected state and is keyboard operable.
- Dirty prompts are modal and restore focus to switcher or originating command.
- Surface host must not trap focus except for its own documented editor interactions.

### Design tokens and styling

- Use shell editor surface, toolbar, border, focus ring, validation, dirty, loading, empty-state, and unsupported/error tokens from theme contract.
- Variant switcher and command bar use shared shell control tokens.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]], [[ApplicationShell/SemanticShell/04-contracts/theme-contract]], and [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]].
- Generated files: no EditorArea-specific generated file is declared here. Theme and editor-surface generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] Primary selection resolves to loading, empty, unsupported, or active `EditorSurfaceHost` without crashing.
- [ ] Variant switcher appears only when more than one variant exists and preserves primary selection.
- [ ] Switching variants clears secondary selection unless explicit mapping exists and prompts on dirty state.
- [ ] Surface commands route through command runtime and shell overlays/panel/toast as declared.
- [ ] EditorArea does not render dashboards or arbitrary product mini-apps outside declared surface hosts.

### Verification steps

1. Test no selection, loading, unsupported binding, single variant, and multiple variant states.
2. Verify variant switching, dirty prompt save/discard/cancel behavior, and secondary selection clearing/mapping.
3. Verify surface command execution and payload overlay routing.
4. Verify validation, backend failure, and runtime exception states remain visible.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
