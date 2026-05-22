---
id: semantic-shell-frontend-root
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/plans/implementation-roots-codegen-rollout.md
  - ApplicationShell/frontend/README.md
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/05-frontend/ui-binding.md
  - ApplicationShell/SemanticShell/05-frontend/theme-system.md
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
testingDeps:
  - ApplicationShell frontend package created
  - SemanticShell shell components implemented
  - SemanticShell surface host registry implemented
---

# SemanticShell Frontend Root

SemanticShell frontend code is the reusable platform package rooted at:

```text
ApplicationShell/frontend/src/semantic-shell/**
```

It owns the shell frame, reusable shell components, UI primitive wrappers, state/event seams, built-in editor surface hosts, graph host, theme, settings, overlays, and registration APIs consumed by product contributions.

## Boundary rules

- SemanticShell code is product-neutral.
- SemanticShell must not import from `ApplicationShell/frontend/src/leumitdb/**`.
- SemanticShell imports generated product-neutral contracts from `ApplicationShell/frontend/src/generated/contracts/semantic-shell/**`.
- Product contributions configure the platform through declared activities, bindings, commands, and adapters; they do not replace shell regions.
- Shared visuals flow through shell-owned UI primitive wrappers and theme CSS variables.

## Package path map

| Planned path | Responsibility | Backing spec |
|---|---|---|
| `ApplicationShell/frontend/src/semantic-shell/index.ts` | public platform exports for product contributions | [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]] |
| `ApplicationShell/frontend/src/semantic-shell/app/AppShell.tsx` | root shell layout and provider composition | [[ApplicationShell/SemanticShell/05-frontend/components/app-shell|app-shell]] |
| `ApplicationShell/frontend/src/semantic-shell/components/TopBar.tsx` | app identity, global commands, contribution tray | [[ApplicationShell/SemanticShell/05-frontend/components/top-bar|top-bar]] |
| `ApplicationShell/frontend/src/semantic-shell/components/ActivityBar.tsx` | activity switcher | [[ApplicationShell/SemanticShell/05-frontend/components/activity-bar|activity-bar]] |
| `ApplicationShell/frontend/src/semantic-shell/components/ExplorerPane.tsx` | active activity tree host | [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane|explorer-pane]] |
| `ApplicationShell/frontend/src/semantic-shell/components/EditorArea.tsx` | active editor surface region | [[ApplicationShell/SemanticShell/05-frontend/components/editor-area|editor-area]] |
| `ApplicationShell/frontend/src/semantic-shell/components/SecondarySideBar.tsx` | contextual secondary selection region | [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar|secondary-side-bar]] |
| `ApplicationShell/frontend/src/semantic-shell/components/Panel.tsx` | progress, validation, diagnostics, results tabs | [[ApplicationShell/SemanticShell/05-frontend/components/panel|panel]] |
| `ApplicationShell/frontend/src/semantic-shell/components/OverlayHost.tsx` | modals, dialogs, command payload forms | [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host|overlay-host]] |
| `ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.tsx` | blocking command and operation progress | [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog|operation-dialog]] |
| `ApplicationShell/frontend/src/semantic-shell/components/CommandBar.tsx` | command button/action rendering | [[ApplicationShell/SemanticShell/05-frontend/components/command-bar|command-bar]] |
| `ApplicationShell/frontend/src/semantic-shell/components/ContextMenuHost.tsx` | context menu command rendering | [[ApplicationShell/SemanticShell/05-frontend/components/context-menu-host|context-menu-host]] |
| `ApplicationShell/frontend/src/semantic-shell/ui/**` | shell-owned primitive wrappers over shadcn/Radix where suitable | [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|ui-primitives]] |
| `ApplicationShell/frontend/src/semantic-shell/bindings/**` | UI binding registry and target resolution | [[ApplicationShell/SemanticShell/05-frontend/ui-binding|ui-binding]] |
| `ApplicationShell/frontend/src/semantic-shell/contributions/**` | workbench contribution and activity registries | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract|workbench-contribution-contract]] |
| `ApplicationShell/frontend/src/semantic-shell/state/**` | shell store, selection state, layout state, server-state cache keys | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract|state-management-contract]] |
| `ApplicationShell/frontend/src/semantic-shell/events/**` | shell event bus and event dispatch bridge | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract|event-bus-contract]] |
| `ApplicationShell/frontend/src/semantic-shell/commands/**` | command registry, command dispatch, validation target bridge | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract|command-validation-contract]] |
| `ApplicationShell/frontend/src/semantic-shell/validation/**` | validation target mapping and issue display helpers | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract|command-validation-contract]] |
| `ApplicationShell/frontend/src/semantic-shell/overlays/**` | overlay state stores and operation dialog bridge | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract|operation-overlay-contract]] |
| `ApplicationShell/frontend/src/semantic-shell/panels/**` | panel tab registry and result presenters | [[ApplicationShell/SemanticShell/05-frontend/components/panel|panel]] |
| `ApplicationShell/frontend/src/semantic-shell/theme/**` | ThemeProvider, theme types, CSS variable bridge, surface theme hook | [[ApplicationShell/SemanticShell/05-frontend/theme-system|theme-system]] |
| `ApplicationShell/frontend/src/semantic-shell/settings/**` | SettingsModal sections and settings state | [[ApplicationShell/SemanticShell/05-frontend/settings-modal|settings-modal]] |

## Editor surface host map

| Planned path | Responsibility |
|---|---|
| `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.ts` | register and resolve host definitions by editor surface kind |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx` | resolve active binding and render the matching host |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx` | common loading, empty, error, dirty, command, and validation frame |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.tsx` | JSON Forms-style details host with shell controls |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.tsx` | TanStack Table-based row/cell editor host |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx` | CodeMirror 6 host for code surfaces |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/code/codeSurfaceProfiles.ts` | language/profile registration seam for code hosts |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx` | React Flow graph host |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphAdapters.ts` | constrained node/edge adapter interfaces |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSelectionBridge.ts` | graph selection to shell secondary-selection bridge |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphChangeDispatcher.ts` | graph layout/change dispatch to command/runtime seams |

The graph host remains generic. Product graph behavior enters only through product graph surface bindings and adapters.

## Planned tests

Vitest paths planned under the same package root:

```text
ApplicationShell/frontend/src/semantic-shell/components/AppShell.test.tsx
ApplicationShell/frontend/src/semantic-shell/components/ExplorerPane.test.tsx
ApplicationShell/frontend/src/semantic-shell/components/SecondarySideBar.test.tsx
ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.test.tsx
ApplicationShell/frontend/src/semantic-shell/ui/*.test.tsx
ApplicationShell/frontend/src/semantic-shell/state/shellStore.test.ts
ApplicationShell/frontend/src/semantic-shell/events/ShellEventBus.test.ts
ApplicationShell/frontend/src/semantic-shell/commands/CommandRegistry.test.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.test.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
ApplicationShell/frontend/src/semantic-shell/theme/themeContract.test.ts
```

Playwright E2E paths are planned under:

```text
ApplicationShell/frontend/e2e/semantic-shell/*.spec.ts
```

## Related specs

- [[ApplicationShell/SemanticShell/05-frontend/shell-components]]
- [[ApplicationShell/SemanticShell/05-frontend/ui-binding]]
- [[ApplicationShell/SemanticShell/05-frontend/theme-system]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/frontend/README|ApplicationShell frontend root]]

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]
Task row: `IRT-247`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.frontend.root.open` | SemanticShell Frontend Root | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.frontend.root.open` | `data-testid="shell.frontend.root.open"; aria-label="Open SemanticShell Frontend Root"` |
| `shell.frontend.root.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.frontend.root.refresh` | `data-testid="shell.frontend.root.refresh"` |
| `shell.frontend.root.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.frontend.root.filter.local` | `data-testid="shell.frontend.root.search"` |
| `shell.frontend.root.list` | SemanticShell Frontend Root list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.frontend.root.select` | `data-testid="shell.frontend.root.list"; role="tree" or role="table"` |
| `shell.frontend.root.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.frontend.root.apply` | `data-testid="shell.frontend.root.primary"` |
| `shell.frontend.root.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.frontend.root.select` | `data-testid="shell.frontend.root.details"` |
| `shell.frontend.root.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.frontend.root.cancel` | `data-testid="shell.frontend.root.cancel"` |
| `shell.frontend.root.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.frontend.root.submit` | `data-testid="shell.frontend.root.submit"` |
| `shell.frontend.root.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.frontend.root.error"; role="alert"` |
| `shell.frontend.root.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.frontend.root.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.frontend.root.open` | ActivityBar/Explorer/menu selection | `FrontendRootContribution.open` | `local shell selection` | `none` | `FrontendRootViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.frontend.root.refresh` | Refresh button or initial load | `FrontendRootApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `FrontendRootView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.frontend.root.validate` | Field blur, form submit, or explicit validate command | `FrontendRootApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `FrontendRootCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.frontend.root.apply` | Primary action / Apply / Save / Compile | `FrontendRootApi.apply` | `POST SemanticShell command runtime service` | `FrontendRootCommandInput` | `FrontendRootCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.frontend.root.cancel` | Cancel button or Escape | `FrontendRootDialog.cancel` | `local UI-only` | `none` | `FrontendRootViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-247-001: SemanticShell Frontend Root has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-247-002: Missing items `IR-03, IR-04, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-247-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-247-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/05-frontend/frontend-root.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/frontend-root.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/frontend-root.md` plus row `IRT-247` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-247`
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
| GF-IRT-247-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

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
| Component name | SemanticShell Frontend Root |
| Component type | support spec |
| Atomic Design level | system |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/ui-binding|ui-binding]], [[ApplicationShell/SemanticShell/05-frontend/theme-system|theme-system]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |
| Support reason | This note defines package boundaries, imports, registries, and planned tests; rendered root behavior is covered by AppShell and shell-frame specs. |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/components/app-shell|AppShell]], [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], and [[ApplicationShell/frontend/README|ApplicationShell frontend root]] |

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

N/A: This note defines package boundaries, imports, registries, and planned tests; rendered root behavior is covered by AppShell and shell-frame specs. Wireframes are provided by consuming rendered specs: [[ApplicationShell/SemanticShell/05-frontend/components/app-shell|AppShell]], [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], and [[ApplicationShell/frontend/README|ApplicationShell frontend root]].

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
| Color | Root styling is limited to the single global stylesheet and ThemeProvider attributes governed by style-system and theme-system. |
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
| Consuming rendered specs | [[ApplicationShell/SemanticShell/05-frontend/components/app-shell|AppShell]], [[ApplicationShell/SemanticShell/05-frontend/shell-frame|shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]], and [[ApplicationShell/frontend/README|ApplicationShell frontend root]] | If this support rule changes, consumers must update controls, state, styling, or acceptance criteria that rely on it. |
| Direct support dependencies | [[ApplicationShell/SemanticShell/05-frontend/shell-components|shell-components]], [[ApplicationShell/SemanticShell/05-frontend/ui-binding|ui-binding]], [[ApplicationShell/SemanticShell/05-frontend/theme-system|theme-system]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts|editor-surface-hosts]] | Dependency changes require reviewing this note's support rules and generated-file boundary. |

### Acceptance criteria

- [ ] This note is explicitly classified as `support spec / not a rendered component`.
- [ ] Every visual subsection has an explicit N/A reason or points to consuming rendered specs.
- [ ] Consuming rendered specs are linked from `Component identity` and dependency sections.
- [ ] The controls, table/tree/list, and overlay manifests use the standard table headers.
- [ ] Generated-file usage is limited to this note's generated-files manifest and listed dependencies.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/SemanticShell Frontend Root`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/SemanticShell Frontend Root`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm any remaining failures are outside this assigned file set.
