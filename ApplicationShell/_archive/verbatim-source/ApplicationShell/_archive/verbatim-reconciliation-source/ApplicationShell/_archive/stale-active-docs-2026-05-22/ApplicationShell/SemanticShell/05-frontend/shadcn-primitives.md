---
id: shadcn-primitives
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern.md
testingDeps: []
---

# shadcn Primitives

SemanticShell uses shadcn-style primitives as local shell wrappers.

## Direction

- Use Radix where accessibility/positioning behavior is useful.
- Keep local wrappers small.
- Style through Tailwind classes and shell CSS variables.
- Expose only approved variants and sizes.

## Initial groups

- button
- dialog
- alert dialog
- dropdown menu
- context menu
- select
- tabs
- tooltip
- checkbox
- switch
- progress
- scroll area
- separator
- resizable/split panes if adopted

## Rules

- Shared primitives live in one shell UI package/folder.
- Product surfaces use shared primitives.
- Raw package imports stay inside primitive wrappers or approved low-level adapters.
- Styling flows through central theme and shared variants.
- Keep primitives boring and composable.


## Curated resources

- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/alert-dialog]]

## Enforcement

Raw shadcn/Radix imports belong in shell primitive wrappers. Generated surfaces, normal contribution definitions, and custom render adapters use shell wrappers.

See [[ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement|UI Binding Enforcement]].

## Purpose

Define the UI behavior for shadcn Primitives.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- This spec is the contract/model for its scope.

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
Task row: `IRT-252`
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
| `shell.shadcn.primitives.open` | shadcn Primitives | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.shadcn.primitives.open` | `data-testid="shell.shadcn.primitives.open"; aria-label="Open shadcn Primitives"` |
| `shell.shadcn.primitives.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.shadcn.primitives.refresh` | `data-testid="shell.shadcn.primitives.refresh"` |
| `shell.shadcn.primitives.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.shadcn.primitives.filter.local` | `data-testid="shell.shadcn.primitives.search"` |
| `shell.shadcn.primitives.list` | shadcn Primitives list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.shadcn.primitives.select` | `data-testid="shell.shadcn.primitives.list"; role="tree" or role="table"` |
| `shell.shadcn.primitives.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.shadcn.primitives.apply` | `data-testid="shell.shadcn.primitives.primary"` |
| `shell.shadcn.primitives.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.shadcn.primitives.select` | `data-testid="shell.shadcn.primitives.details"` |
| `shell.shadcn.primitives.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.shadcn.primitives.cancel` | `data-testid="shell.shadcn.primitives.cancel"` |
| `shell.shadcn.primitives.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.shadcn.primitives.submit` | `data-testid="shell.shadcn.primitives.submit"` |
| `shell.shadcn.primitives.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.shadcn.primitives.error"; role="alert"` |
| `shell.shadcn.primitives.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.shadcn.primitives.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.shadcn.primitives.open` | ActivityBar/Explorer/menu selection | `ShadcnPrimitivesContribution.open` | `local shell selection` | `none` | `ShadcnPrimitivesViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.shadcn.primitives.refresh` | Refresh button or initial load | `ShadcnPrimitivesApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ShadcnPrimitivesView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.shadcn.primitives.validate` | Field blur, form submit, or explicit validate command | `ShadcnPrimitivesApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ShadcnPrimitivesCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.shadcn.primitives.apply` | Primary action / Apply / Save / Compile | `ShadcnPrimitivesApi.apply` | `POST SemanticShell command runtime service` | `ShadcnPrimitivesCommandInput` | `ShadcnPrimitivesCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.shadcn.primitives.cancel` | Cancel button or Escape | `ShadcnPrimitivesDialog.cancel` | `local UI-only` | `none` | `ShadcnPrimitivesViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md` plus row `IRT-252` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-252`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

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
| GF-IRT-252-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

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
| Component name | shadcn Primitives |
| Component type | support spec |
| Atomic Design level | system |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]], [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|ui-primitives]], [[ApplicationShell/SemanticShell/05-frontend/style-system|style-system]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |
| Support reason | This note selects and constrains shadcn/Radix use behind shell wrappers; it is not a rendered screen or component. |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|ui-primitives]], [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]], [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], and [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]] |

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

N/A: This note selects and constrains shadcn/Radix use behind shell wrappers; it is not a rendered screen or component. Wireframes are provided by consuming rendered specs: [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|ui-primitives]], [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]], [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], and [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]].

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
| Color | Raw shadcn/Radix styling is admitted only inside shell wrappers that map to SemanticShell CSS variables. |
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
| Consuming rendered specs | [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|ui-primitives]], [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api|ui-primitive-api]], [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], and [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]] | If this support rule changes, consumers must update controls, state, styling, or acceptance criteria that rely on it. |
| Direct support dependencies | [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]], [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|ui-primitives]], [[ApplicationShell/SemanticShell/05-frontend/style-system|style-system]] | Dependency changes require reviewing this note's support rules and generated-file boundary. |

### Acceptance criteria

- [ ] This note is explicitly classified as `support spec / not a rendered component`.
- [ ] Every visual subsection has an explicit N/A reason or points to consuming rendered specs.
- [ ] Consuming rendered specs are linked from `Component identity` and dependency sections.
- [ ] The controls, table/tree/list, and overlay manifests use the standard table headers.
- [ ] Generated-file usage is limited to this note's generated-files manifest and listed dependencies.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/shadcn Primitives`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/shadcn Primitives`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm any remaining failures are outside this assigned file set.

## Spec amendment — Shadcn Tabs adoption — 2026-05-21

SemanticShell adopts the shadcn Tabs composition as the source pattern for its shell Tabs wrapper. See [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs]].

Required wrapper policy:

- The shell wrapper maps shadcn/Radix Tabs slots to SemanticShell tokens and selectors.
- The shell wrapper is the only permitted import point for Settings and product-contributed tabs.
- Settings uses line-style horizontal tabs on desktop.
- Vertical orientation may be used for narrow or side-tab layouts only when the consuming spec declares it.
- Icons in tabs are allowed only when the controls manifest names the icon and accessible label.
- Disabled tabs are allowed and must expose an accessible disabled reason.

Implementation packet dependency:

- A future implementation packet that changes Settings must add the shadcn Tabs dependency or local generated component through the shell primitive layer, not inside a product/client contribution.

## Spec amendment — Shadcn Data Table and Dropdown Menu adoption — 2026-05-21

SemanticShell adopts shadcn Data Table and Dropdown Menu patterns behind shell wrappers.

References:

- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu]]

Required wrapper policy:

- DataTable wrapper composes shell table primitives and TanStack table behavior through a SemanticShell API.
- DropdownMenu wrapper maps shadcn/Radix menu composition to SemanticShell tokens, variants, selectors, focus return, and destructive item rules.
- User Management must use these wrappers for the Users table and row actions.
- Product/client modules may contribute table/menu models but must not render raw shadcn or TanStack components in active paths.
