---
id: pane-rules
status: draft
kind: frontend
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Pane Rules

Pane rules keep the shell predictable.

## Rules

- One pane, one responsibility.
- ExplorerPane shows one manageable/displayable hierarchy for the active activity.
- ExplorerPane is horizontally resizable.
- EditorArea shows the active editor surface variant for the selected explorer node.
- SecondarySideBar hosts contributed secondary content for the active editor variant and secondary selection.
- SecondarySideBar is horizontally resizable and not shown without a matching secondary context.
- Panel shows explicit activity-contributed tabs for output, results, logs, diagnostics, validation, and non-blocking progress.
- Panel is vertically resizable and hidden when the active activity contributes no tabs.
- OperationDialog shows blocking in-progress command/operation feedback through OverlayHost.
- TopBar shows global app context, global commands, compact status, and contribution tray items.
- ActivityBar switches activities and contains the bottom settings entry.
- OverlayHost owns modal UI.

## Forbidden

- ExplorerPane mixing object tree with settings, diagnostics, jobs, or runtime status.
- Product contribution creating its own outer shell.
- EditorArea split into unrelated mini-apps.
- Cards as main workbench layout.
- Nested card grids.
- ActivityBar badges, cards, or verbose labels.
- SecondarySideBar with an independent navigation tree.
- Panel used as primary object editor.
- Panel tabs appearing without explicit activity contribution.
- Blocking operation progress hidden only in toast.
- Commands shown in UI but missing from command registry.
- Backend mutation directly from renderer code.

## Purpose

Define the UI behavior for Pane Rules.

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
Task row: `IRT-249`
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
| `shell.pane.rules.open` | Pane Rules | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.pane.rules.open` | `data-testid="shell.pane.rules.open"; aria-label="Open Pane Rules"` |
| `shell.pane.rules.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.pane.rules.refresh` | `data-testid="shell.pane.rules.refresh"` |
| `shell.pane.rules.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.pane.rules.filter.local` | `data-testid="shell.pane.rules.search"` |
| `shell.pane.rules.list` | Pane Rules list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.pane.rules.select` | `data-testid="shell.pane.rules.list"; role="tree" or role="table"` |
| `shell.pane.rules.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.pane.rules.apply` | `data-testid="shell.pane.rules.primary"` |
| `shell.pane.rules.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.pane.rules.select` | `data-testid="shell.pane.rules.details"` |
| `shell.pane.rules.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.pane.rules.cancel` | `data-testid="shell.pane.rules.cancel"` |
| `shell.pane.rules.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.pane.rules.submit` | `data-testid="shell.pane.rules.submit"` |
| `shell.pane.rules.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.pane.rules.error"; role="alert"` |
| `shell.pane.rules.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.pane.rules.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.pane.rules.open` | ActivityBar/Explorer/menu selection | `PaneRulesContribution.open` | `local shell selection` | `none` | `PaneRulesViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.pane.rules.refresh` | Refresh button or initial load | `PaneRulesApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `PaneRulesView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.pane.rules.validate` | Field blur, form submit, or explicit validate command | `PaneRulesApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `PaneRulesCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.pane.rules.apply` | Primary action / Apply / Save / Compile | `PaneRulesApi.apply` | `POST SemanticShell command runtime service` | `PaneRulesCommandInput` | `PaneRulesCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.pane.rules.cancel` | Cancel button or Escape | `PaneRulesDialog.cancel` | `local UI-only` | `none` | `PaneRulesViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/pane-rules.md` plus row `IRT-249` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-249`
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
| GF-IRT-249-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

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
| Component name | Pane Rules |
| Component type | support spec |
| Atomic Design level | system |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract|workbench-visual-contract]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |
| Support reason | This note defines allowed pane placement and forbidden ownership; the rendered pane surfaces are shell-frame and component specs. |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane|ExplorerPane]], [[ApplicationShell/SemanticShell/05-frontend/components/editor-area|EditorArea]], [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar|SecondarySideBar]], and [[ApplicationShell/SemanticShell/05-frontend/components/panel|Panel]] |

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

N/A: This note defines allowed pane placement and forbidden ownership; the rendered pane surfaces are shell-frame and component specs. Wireframes are provided by consuming rendered specs: [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane|ExplorerPane]], [[ApplicationShell/SemanticShell/05-frontend/components/editor-area|EditorArea]], [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar|SecondarySideBar]], and [[ApplicationShell/SemanticShell/05-frontend/components/panel|Panel]].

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
| Color | Pane borders, backgrounds, scroll containers, and resize handles inherit from shell-frame and style-system. |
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
| Consuming rendered specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane|ExplorerPane]], [[ApplicationShell/SemanticShell/05-frontend/components/editor-area|EditorArea]], [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar|SecondarySideBar]], and [[ApplicationShell/SemanticShell/05-frontend/components/panel|Panel]] | If this support rule changes, consumers must update controls, state, styling, or acceptance criteria that rely on it. |
| Direct support dependencies | [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract|workbench-visual-contract]] | Dependency changes require reviewing this note's support rules and generated-file boundary. |

### Acceptance criteria

- [ ] This note is explicitly classified as `support spec / not a rendered component`.
- [ ] Every visual subsection has an explicit N/A reason or points to consuming rendered specs.
- [ ] Consuming rendered specs are linked from `Component identity` and dependency sections.
- [ ] The controls, table/tree/list, and overlay manifests use the standard table headers.
- [ ] Generated-file usage is limited to this note's generated-files manifest and listed dependencies.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/Pane Rules`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/Pane Rules`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm any remaining failures are outside this assigned file set.
