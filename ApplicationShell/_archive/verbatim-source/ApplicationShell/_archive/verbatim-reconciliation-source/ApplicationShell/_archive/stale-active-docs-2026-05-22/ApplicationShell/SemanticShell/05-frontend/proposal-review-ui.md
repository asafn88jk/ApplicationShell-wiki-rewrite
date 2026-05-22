---
id: proposal-review-ui
status: draft
kind: frontend
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Proposal Review UI

Proposal review uses editor surface hosts selected by handoff contract.

User can preview, apply, or discard proposed change group.

## Purpose

Define the UI behavior for Proposal Review UI.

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
Task row: `IRT-250`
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
| `shell.proposal.review.ui.open` | Proposal Review UI | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.proposal.review.ui.open` | `data-testid="shell.proposal.review.ui.open"; aria-label="Open Proposal Review UI"` |
| `shell.proposal.review.ui.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.proposal.review.ui.refresh` | `data-testid="shell.proposal.review.ui.refresh"` |
| `shell.proposal.review.ui.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.proposal.review.ui.filter.local` | `data-testid="shell.proposal.review.ui.search"` |
| `shell.proposal.review.ui.list` | Proposal Review UI list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.proposal.review.ui.select` | `data-testid="shell.proposal.review.ui.list"; role="tree" or role="table"` |
| `shell.proposal.review.ui.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.proposal.review.ui.apply` | `data-testid="shell.proposal.review.ui.primary"` |
| `shell.proposal.review.ui.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.proposal.review.ui.select` | `data-testid="shell.proposal.review.ui.details"` |
| `shell.proposal.review.ui.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.proposal.review.ui.cancel` | `data-testid="shell.proposal.review.ui.cancel"` |
| `shell.proposal.review.ui.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.proposal.review.ui.submit` | `data-testid="shell.proposal.review.ui.submit"` |
| `shell.proposal.review.ui.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.proposal.review.ui.error"; role="alert"` |
| `shell.proposal.review.ui.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.proposal.review.ui.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.proposal.review.ui.open` | ActivityBar/Explorer/menu selection | `ProposalReviewUiContribution.open` | `local shell selection` | `none` | `ProposalReviewUiViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.proposal.review.ui.refresh` | Refresh button or initial load | `ProposalReviewUiApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ProposalReviewUiView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.proposal.review.ui.validate` | Field blur, form submit, or explicit validate command | `ProposalReviewUiApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ProposalReviewUiCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.proposal.review.ui.apply` | Primary action / Apply / Save / Compile | `ProposalReviewUiApi.apply` | `POST SemanticShell command runtime service` | `ProposalReviewUiCommandInput` | `ProposalReviewUiCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.proposal.review.ui.cancel` | Cancel button or Escape | `ProposalReviewUiDialog.cancel` | `local UI-only` | `none` | `ProposalReviewUiViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/proposal-review-ui.md` plus row `IRT-250` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-250`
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
| GF-IRT-250-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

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
| Component name | Proposal Review UI |
| Component type | editor |
| Atomic Design level | organism |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]], [[ApplicationShell/SemanticShell/02-flows/handoff-proposal-review-flow]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: shell-local component, no standalone product route. |
| ActivityBar | N/A unless a consuming activity exposes an entry. |
| ExplorerPane | N/A unless a consuming activity exposes a node. |
| EditorArea | Renders active proposal through a selected editor surface host. |
| SecondarySideBar | Shows selection details only when this component or consuming surface publishes secondary selection. |
| Panel | Preview/apply output routes to Panel when command result requests it. |
| OverlayHost/toast | Discard confirmation or blocking preview/apply progress uses OverlayHost/OperationDialog. |
| Session prerequisite | Inherited from host product. |
| Permissions | Contribution visibility and command state determine hidden, disabled, or forbidden behavior. |
| Unauthenticated behavior | Host product handles auth before SemanticShell mounts. |
| Unauthorized behavior | Render forbidden/disabled state without executing commands. |

### Wireframe

```text
EditorArea ProposalReviewSurface
┌ header: proposal title [Preview] [Apply] [Discard]
├ issue banner when blocking
├ editor surface host showing proposed changes
└ Panel receives preview/result output when routed.
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| Proposal header | Proposal id/title, state, action command bar | Preview, Apply, Discard | loaded, invalid, applying, discarded |
| Review body | Host-selected proposed change view | host labels | loading, empty, success, error |
| Issue summary | validation/backend rejection | alert icon and text | hidden, warning, error |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| shell.proposal.preview | Preview | button | Play | Proposal header | Runs preview without saving data. | Proposal loaded and preview command enabled. | Missing proposal, invalid state, running command, or forbidden. | declared preview command | Enter/Space | command button selector with `data-command-id`. |
| shell.proposal.apply | Apply | button | Check | Proposal header | Applies proposed change group. | Proposal valid, loaded, and user may apply. | Validation, permission, loading, or forbidden reason. | declared apply command | Enter/Space | command button selector, disabled description. |
| shell.proposal.discard | Discard | button | X | Proposal header | Discards proposal after confirmation when declared. | Proposal loaded and discard enabled. | No proposal, running command, or forbidden. | declared discard command | Enter/Space, Escape in confirmation | command button selector. |
| shell.proposal.issueBanner | Proposal issue | alert | AlertTriangle | Above review body | Shows blocking issue or rejection. | Issue exists. | N/A display state. | validation result | focusable alert | `data-testid="shell.proposal.issueBanner"`, `role="alert"`. |
| shell.proposal.body | Proposal body | editor region | none | Review body | Displays proposed changes using surface host. | Proposal model loaded. | Loading, empty, or error. | host selection/edit callback | host-specific | `data-testid="shell.proposal.body"`, `data-surface-id`. |
| shell.proposal.empty | No proposal | empty state | none | Review body | Explains no active proposal. | No proposal exists. | N/A display state. | N/A | N/A | `data-testid="shell.proposal.empty"`. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | none | N/A | N/A | N/A | N/A | Host selection/action inherited from editor-surface-hosts | N/A: proposal UI delegates tables, graphs, forms, and code views to editor surface hosts. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| proposal-discard-confirm | Discard command when confirmation is declared | Discard proposal | Cancel, Discard | Cancel | Escape/Cancel closes and restores focus | discard command or local confirmation event | Copy must state that the proposed change group is discarded, not saved data. |
| proposal-operation-dialog | Blocking preview/apply starts | Preview or Apply proposal | progress, logs, terminal action | dialog title | close when policy allows | operation overlay contract | N/A unless command declares destructive confirmation. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Active proposal id | backend saved proposal state plus shell selection | handoff completes | preview/apply/discard refresh | one active proposal in current scope | proposal flow test. |
| Proposal view model | server state cache | load active proposal | command result refresh | reset after discard/apply success | component test. |
| Preview output | command runtime and Panel | preview command | preview result | durable only when backend records it | command result test. |
| Selection in body | editor surface host and shell store | host load | host selection callback | reset on proposal close | selection test. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Preview | declared preview command | ProposalReview.preview | SemanticShell command runtime | proposal command input DTO | preview result DTO | output routes to Panel or surface result; saved data unchanged. | proposal remains visible with error. |
| Apply | declared apply command | ProposalReview.apply | SemanticShell command runtime | proposal apply input DTO | apply result DTO | backend saves through apply path and refreshes affected surfaces. | no partial UI save; error visible. |
| Discard | declared discard command | ProposalReview.discard | SemanticShell command runtime or local confirm | proposal id DTO | discard result DTO | proposal closes and focus returns. | proposal remains visible with rejection. |
| Validate | validation result | ProposalReview.validate | backend validation service when declared | proposal payload DTO | validation issue DTO array | Apply enabled when no blocking issues. | issue banner and disabled reason. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Apply disabled until proposal loaded and no blocking issue exists. |
| Backend validation | yes | Apply/preview/discard validate proposal id and command input. |
| Product-rule validation | yes | Product-specific rules enter only through proposal contract and command runtime. |
| Permission/security | yes | Forbidden apply/discard remains disabled or renders forbidden state. |
| CSRF/session | yes | Browser commands inherit host product session and CSRF policy. |
| SHACL/Jena | no | N/A: proposal review displays validation reports but does not own semantic shape evaluation. |
| No-secret logging | yes | Provider and command output must redact secrets. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Header commands are buttons; issue banner is alert when blocking. |
| Keyboard navigation | Header actions precede review body. |
| Focus order/restore | Discard confirmation restores focus to Discard. |
| Screen reader text | Disabled Apply reason is exposed. |
| Contrast/tokens | Shell alert and command variants. |
| Reduced motion | Overlay and host transitions respect reduced motion. |
| Disabled explanation | Apply, Preview, and Discard disabled reasons are visible or accessible. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | Surface header/body spacing from workbench. |
| Typography | UI font from theme. |
| Color | Shell command, alert, success, warning, danger variables. |
| Border/radius/elevation | Surface and overlay primitive styles. |
| Icon size | command icon size from primitive API. |
| Density | compact/regular host density. |
| States | no proposal, loading, invalid, previewing, applying, success, failure, forbidden. |
| Responsive behavior | Review body scrolls inside EditorArea. |
| Primitive source | Button, Alert, EmptyState, Dialog, and editor surface host wrappers. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | Update when handoff proposal generated targets change. |
| Handoff proposal contract | [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]] | Proposal shape changes update commands and body rendering. |
| Editor surface hosts | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] | Host behavior changes update proposal review rendering. |

### Acceptance criteria

- [ ] Loaded proposal exposes Preview, Apply, and Discard only through declared commands.
- [ ] Apply is disabled with reason when validation, permission, loading, or forbidden state blocks it.
- [ ] Preview does not mutate saved data.
- [ ] Apply/discard failures keep proposal visible with accessible error.
- [ ] Review body uses existing surface hosts.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/proposal-review-ui.md`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/proposal-review-ui.md`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm this assigned note has no validator errors.
4. When implementation exists, run the component or visual checks listed in this section.
