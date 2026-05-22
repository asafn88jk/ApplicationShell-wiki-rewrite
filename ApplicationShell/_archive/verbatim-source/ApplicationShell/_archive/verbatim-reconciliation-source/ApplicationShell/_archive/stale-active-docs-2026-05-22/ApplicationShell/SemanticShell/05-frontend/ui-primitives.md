---
id: ui-primitives
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
  - ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern.md
testingDeps:
  - shell UI primitive wrappers implemented
---

# UI Primitives

SemanticShell uses shared local UI wrappers for visible controls.

Implementation direction: shadcn-style local components backed by Radix where useful.

## First primitive set

| Primitive | Use |
|---|---|
| Button | normal command action |
| IconButton | compact toolbar/action rail item |
| Toolbar | grouped commands |
| SplitPane | shell region resizing |
| Tree | ExplorerPane hierarchy |
| Table | row/column editors and result lists |
| SecondaryContentSection | grouped secondary details; inspector is one possible role |
| PanelTabs | Panel tab navigation |
| ContextMenu | right-click/overflow command menu |
| Dialog | generic modal |
| OperationDialog | blocking command progress |
| Progress | determinate/indeterminate operation progress |
| Input | text entry |
| Select | option selection |
| Switch | boolean setting/field |
| Checkbox | multi-select or boolean field |
| Tooltip | compact help |

## Import rule

Feature code and contributions import primitives from shell UI wrappers, not raw package paths.

```text
allowed: shell/ui/Button
avoid: @radix-ui/react-dialog directly in product surface code
```

## Variant rule

Primitives use the API in [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api]].

## Mocking rule

Reusable primitives should have Excalidraw mocks before detailed implementation when they affect product UX.


## Curated resources

- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/alert-dialog]]

## Enforcement

Raw primitive package imports are limited to shell primitive wrappers unless an adapter is explicitly allowlisted.

See [[ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement|UI Binding Enforcement]].

## Purpose

Define the UI behavior for UI Primitives.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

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
Task row: `IRT-260`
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
| `shell.ui.primitives.open` | UI Primitives | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.ui.primitives.open` | `data-testid="shell.ui.primitives.open"; aria-label="Open UI Primitives"` |
| `shell.ui.primitives.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.ui.primitives.refresh` | `data-testid="shell.ui.primitives.refresh"` |
| `shell.ui.primitives.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.ui.primitives.filter.local` | `data-testid="shell.ui.primitives.search"` |
| `shell.ui.primitives.list` | UI Primitives list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.ui.primitives.select` | `data-testid="shell.ui.primitives.list"; role="tree" or role="table"` |
| `shell.ui.primitives.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.ui.primitives.apply` | `data-testid="shell.ui.primitives.primary"` |
| `shell.ui.primitives.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.ui.primitives.select` | `data-testid="shell.ui.primitives.details"` |
| `shell.ui.primitives.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.ui.primitives.cancel` | `data-testid="shell.ui.primitives.cancel"` |
| `shell.ui.primitives.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.ui.primitives.submit` | `data-testid="shell.ui.primitives.submit"` |
| `shell.ui.primitives.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.ui.primitives.error"; role="alert"` |
| `shell.ui.primitives.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.ui.primitives.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.ui.primitives.open` | ActivityBar/Explorer/menu selection | `UiPrimitivesContribution.open` | `local shell selection` | `none` | `UiPrimitivesViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.ui.primitives.refresh` | Refresh button or initial load | `UiPrimitivesApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `UiPrimitivesView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.ui.primitives.validate` | Field blur, form submit, or explicit validate command | `UiPrimitivesApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `UiPrimitivesCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.ui.primitives.apply` | Primary action / Apply / Save / Compile | `UiPrimitivesApi.apply` | `POST SemanticShell command runtime service` | `UiPrimitivesCommandInput` | `UiPrimitivesCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.ui.primitives.cancel` | Cancel button or Escape | `UiPrimitivesDialog.cancel` | `local UI-only` | `none` | `UiPrimitivesViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/ui-primitives.md` plus row `IRT-260` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-260`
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
| GF-IRT-260-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-260-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

Component applicability: support spec / not a rendered component

### Component identity

| Field | Value |
|---|---|
| Component name | UI Primitives |
| Component type | support spec |
| Atomic Design level | system |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]], [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives|shadcn-primitives]], [[ApplicationShell/SemanticShell/05-frontend/style-system|style-system]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |
| Support reason | This note lists shell-owned wrappers and import rules; it is not a single rendered component or screen. |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]], [[ApplicationShell/SemanticShell/05-frontend/proposal-review-ui|proposal-review-ui]], and [[ApplicationShell/SemanticShell/05-frontend/operation-status-ui|operation-status-ui]] |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: support spec with no user route. |
| ActivityBar | N/A: no activity entry is created by this note. |
| ExplorerPane | N/A: no tree node is created by this note. |
| EditorArea | N/A: rendered EditorArea behavior belongs to consuming component specs. |
| SecondarySideBar | N/A: secondary content belongs to consuming component specs. |
| Panel | N/A: output/log/result placement belongs to consuming component specs. |
| OverlayHost/toast | N/A: overlays are owned by consuming component specs. |
| Session prerequisite | Inherited from the host product before SemanticShell mounts. |
| Permissions | No direct permission gate; consuming components apply contribution visibility and forbidden states. |
| Unauthenticated behavior | Inherited from host product; this support note is not mounted. |
| Unauthorized behavior | N/A for this support note; consumers render hidden, disabled, or forbidden states. |

### Wireframe

N/A: This note lists shell-owned wrappers and import rules; it is not a single rendered component or screen. Wireframes are provided by consuming rendered specs: [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]], [[ApplicationShell/SemanticShell/05-frontend/proposal-review-ui|proposal-review-ui]], and [[ApplicationShell/SemanticShell/05-frontend/operation-status-ui|operation-status-ui]].

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| N/A | This note has no rendered slot. | N/A | N/A: consuming components own visual states. |
| Support effect | Constrains consuming UI implementation. | Labels/icons declared by consumers. | Consumers must specify empty, loading, error, forbidden, selected, hover, and focus states when visible. |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | none | N/A | No direct control is rendered by this support note. | N/A | N/A: support spec only. | N/A | N/A | N/A: controls are declared by consuming rendered specs. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | none | N/A | N/A | N/A | N/A | N/A | N/A: this support note does not render a table, tree, or list. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A: dialogs, menus, and popovers are owned by consuming rendered specs. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Support rules | SemanticShell spec ownership | This note content | Documentation change with review | Repository markdown state | Resource standard validation. |
| Rendered UI state | Consuming component specs | N/A here | N/A here | N/A here | Verified by consuming component tests. |
| Generated DTO state | Contract/codegen owners when listed | Generated-files manifest | Codegen command from linked contract | Generated output or explicit handwritten fallback | Codegen/check validators when generated output is consumed. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Consume support rule | N/A support dependency | Consuming component implementation | N/A local/spec-only | N/A | N/A | Consumer follows this support rule. | Consumer spec or validator flags missing ownership, selector, styling, or dependency boundary. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | no | N/A: no direct user input is rendered. |
| Backend validation | no | N/A: no backend request is made by this support note. |
| Product-rule validation | no | N/A: this note does not define product behavior. |
| Permission/security | yes | Consumers must not use this note to bypass SemanticShell ownership boundaries. |
| CSRF/session | no | N/A: support note performs no browser request. |
| SHACL/Jena | no | N/A: no semantic validation shape or report is rendered here. |
| No-secret logging | yes | This note authorizes no logging of secrets; consumers must redact sensitive values. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | N/A here; consuming components declare roles and labels. |
| Keyboard navigation | N/A here; consuming components declare tab order and shortcuts. |
| Focus order/restore | N/A here; consuming overlays/components own focus behavior. |
| Screen reader text | N/A here; consumers declare announcements and disabled reasons. |
| Contrast/tokens | Consumers use SemanticShell design variables and contrast rules. |
| Reduced motion | Consumers respect shell reduced-motion setting where visual motion exists. |
| Disabled explanation | Consumers provide visible or accessible disabled reasons. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | Inherited by consumers from workbench and primitive specs. |
| Typography | Inherited by consumers from workbench and primitive specs. |
| Color | Every primitive wrapper consumes shell variables and density sizes; products use wrapper variants instead of raw colors or classes. |
| Border/radius/elevation | Inherited by consumers from shell primitive wrappers. |
| Icon size | Declared by consuming rendered specs. |
| Density | Compact/regular behavior declared by consuming rendered specs. |
| States | Consumers specify hover, focus, selected, error, loading, empty, and forbidden states. |
| Responsive behavior | Consumers specify pane bounds, scroll ownership, and narrow behavior. |
| Primitive source | Consumers use SemanticShell primitive wrappers only. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | If generated dependency changes, update the manifest and consuming implementation packet together. |
| Consuming rendered specs | [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]], [[ApplicationShell/SemanticShell/05-frontend/proposal-review-ui|proposal-review-ui]], and [[ApplicationShell/SemanticShell/05-frontend/operation-status-ui|operation-status-ui]] | If this support rule changes, consumers must update controls, state, styling, or acceptance criteria that rely on it. |
| Direct support dependencies | [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]], [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives|shadcn-primitives]], [[ApplicationShell/SemanticShell/05-frontend/style-system|style-system]] | Dependency changes require reviewing this note's support rules and generated-file boundary. |

### Acceptance criteria

- [ ] This note is explicitly classified as `support spec / not a rendered component`.
- [ ] Every visual subsection has an explicit N/A reason or points to consuming rendered specs.
- [ ] Consuming rendered specs are linked from `Component identity` and dependency sections.
- [ ] The controls, table/tree/list, and overlay manifests use the standard table headers.
- [ ] Generated-file usage is limited to this note's generated-files manifest and listed dependencies.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/UI Primitives`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/UI Primitives`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm any remaining failures are outside this assigned file set.

## Spec amendment — Tabs and Dialog closed-state behavior — 2026-05-21

### Tabs primitive

SemanticShell must expose a shell-owned Tabs primitive backed by shadcn/Radix Tabs behavior and tokenized through SemanticShell styles.

| Primitive | Source pattern | Required exports | Consuming specs |
|---|---|---|---|
| `Tabs` | shadcn/Radix Tabs | `Tabs`, `TabsList`, `TabsTrigger`, `TabsContent` or equivalent shell wrapper API | [[ApplicationShell/SemanticShell/05-frontend/settings-modal]], editor variant tabs, Panel tabs where applicable |

Rules:

- Product/client code must not import raw shadcn/Radix Tabs.
- Tabs triggers expose stable `data-*` selectors and selected state.
- Disabled tabs include an accessible disabled reason.
- Tabs support horizontal line-style layout for Settings desktop and declared responsive behavior for narrow layouts.
- Tab content owns its own scroll region when inside an overlay.

### Dialog primitive closed state

The shell Dialog primitive must not render a pointer-blocking overlay when `open=false`.

Required behavior:

- `open=false` renders either `null` or a wrapper with `pointer-events: none`, no focus trap, no backdrop, and no content hit area.
- `open=true` renders overlay/backdrop/content according to OverlayHost policy.
- Dialog may be controlled or uncontrolled, but controlled closed state must not block background input.
- Close callbacks are fired only when a close transition is allowed by the consuming overlay/dialog policy.

Acceptance additions:

- [ ] `Dialog open={false}` does not block clicking a sibling button in a browser/hit-test environment.
- [ ] Settings, User Management, and OperationDialog do not mount inactive pointer-blocking overlays.
- [ ] Tabs keyboard behavior is covered by component tests for horizontal and disabled triggers.

## Spec amendment — DataTable and DropdownMenu primitives — 2026-05-21

SemanticShell must expose shell-owned DataTable and DropdownMenu wrappers for administrative tables and row/context actions.

| Primitive | Source pattern | Required use |
|---|---|---|
| `DataTable` | shadcn Table + TanStack Table guide | User Management and future dense admin tables needing sort/filter/selection/pagination/actions. |
| `DropdownMenu` | shadcn/Radix Dropdown Menu | Row actions, compact TopBar/session menus, and contextual action menus. |

Rules:

- Product/client code must not import raw shadcn/Radix/TanStack UI primitives directly.
- DataTable columns, row actions, filters, selection, pagination, and empty/error/loading states must come from a declared model/manifest.
- Row actions that mutate backend state should use DropdownMenu items and dialogs, not wide inline table-cell forms.
- Destructive menu items use a destructive variant and must open a confirmation dialog when irreversible.
- DropdownMenu focus returns to its trigger on close.
