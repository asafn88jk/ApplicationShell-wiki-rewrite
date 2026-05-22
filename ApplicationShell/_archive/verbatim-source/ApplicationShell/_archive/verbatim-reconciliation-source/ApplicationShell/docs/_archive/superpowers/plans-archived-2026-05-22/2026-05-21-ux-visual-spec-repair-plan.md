# UX Visual Spec Repair Plan — 2026-05-21

## Supersession note — SemanticShell User Management correction — 2026-05-21

This plan contains historical implementation-repair baseline text. Its User Management placement section is superseded by [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], and [[ApplicationShell/docs/superpowers/plans/2026-05-21-settings-surface-contribution-spec-update-plan]]. User Management is now first-class SemanticShell TopBar/OverlayHost UI, not `management.activity -> Administration -> management.users`.

Branch: `feature/ux-visual-spec-deviation-audit-2026-05-21`
Status: **complete for mandatory non-Playwright implementation closure — 2026-05-21 21:16 IDT**
Primary implementation repo: `[[implementations/leumitdb]]`

## Input evidence

- `[[ApplicationShell/docs/qa/ux-visual-spec-deviation-audit-2026-05-21.md]]`
- `[[ApplicationShell/docs/qa/ux-visual-spec-deviation-multi-agent-findings-2026-05-21.md]]`
- `[[ApplicationShell/docs/qa/ux-visual-spec-repair-plan-qa-review-2026-05-21.md]]`
- `[[ApplicationShell/docs/qa/ux-visual-spec-adherence-subagent-sweep-2026-05-21.md]]`
- `pnpm run lint` executed from `[[implementations/leumitdb]]` on 2026-05-21 18:48 IDT: **failed** in `check:shell-policy` with 33 findings.
- Subagent read-only verification on 2026-05-21: `pnpm --dir implementations/leumitdb run check:shell-policy -- --json` failed with 33 findings; `pnpm --dir implementations/leumitdb run check:semgrep` failed with 202 blocking findings.

## Objective

Bring `[[implementations/leumitdb]]` frontend behavior, visual structure, shell region use, settings/dialog ownership, product contribution shape, and enforcement gates into alignment with SemanticShell and LeumitDB specs **without inventing new product requirements**.

Primary principle: repair shared shell infrastructure and contribution contracts first, then product activity models, then visual cleanup, then policy hardening.

## Current gate decision

**MANDATORY CLOSURE PASSED** as of 2026-05-21 21:16 IDT for the non-Playwright/e2e scope.

Final evidence is appended in the meta-orchestrator closeout section below and persisted in:

- `implementations/leumitdb/ApplicationShell/docs/stories/2026-05-21-ux-visual-spec-repair-completion-story.md`
- `implementations/leumitdb/docs/reports/2026-05-21-ux-visual-spec-repair-verification-report.md`

Historical blocker telemetry remains in this plan so the failure baseline is not erased. The optional Playwright/e2e/browser screenshot gate was not run and is not claimed.

## Non-goals

- Do not push or create PRs from QA/orchestrator personas; remote operations are DevOps-owned.
- Do not change IBM i/backend connection semantics except where needed to expose spec-required UI state.
- Do not add a product-local LeumitDB theme provider.
- Do not introduce raw Radix/headless/shadcn imports outside shell primitive wrappers.
- Do not replace dense operational tables with cards.
- Do not move User Management into Settings unless the specs are formally changed; current specs do not allow that.
- Do not hide lint/semgrep failures with broad suppressions.

## Non-negotiable spec decisions confirmed by sweep

### User Management placement

Confirmed placement:

```text
Primary:   management.activity -> Administration -> management.users
Shortcut:  admin-only current-user menu item selects management.activity + management.users
Route:     /management/users may route into the same surface and forbidden state
Forbidden: standalone users.activity / user-admin.activity / User Admin ActivityBar item
Forbidden: User Management as a Settings tab under current specs
```

Required implications:

- `management.users` is visible only when `currentUser.admin === true`.
- Non-admin direct route/forced selection renders `userManagement.forbidden` without destructive controls.
- Generic shell code must not hardcode LeumitDB IDs such as `management.activity`, `management.users`, or `leumitdb.users.open`; product contribution code must provide those commands/targets.

### Settings scope

Settings are shell-owned appearance/layout/provider preferences. Current concrete Settings scope is Appearance controls. Product/admin CRUD is not a setting.

Allowed settings work:

- Appearance tab.
- Theme/color mode, density, accent, UI font size, editor font size, reduced motion, high contrast borders.
- Future product settings only if a successor spec declares schema + section and the setting affects provider behavior or preferences, not CRUD.

### Cards/native controls

Operational workbenches use shell regions, trees, dense tables, editors, graphs, inspectors, panels, and overlays. Direct card page layouts, nested cards, product-local visual systems, product native controls, direct shell primitive imports from product contribution files, and contribution-owned React rendering are policy violations unless an exact spec-backed exception exists.

## Static-analysis baseline — 2026-05-21

Command executed from the implementation repository:

```text
cd implementations/leumitdb
pnpm run lint
```

Result: **failed** in `check:shell-policy` after `lint:frontend` passed.

The implementation repo now includes stronger static-analysis assets:

- `[[implementations/leumitdb/tools/policy-check/checker.mjs]]`
- `[[implementations/leumitdb/tools/policy-check/policy-check.test.mjs]]`
- `[[implementations/leumitdb/.semgrep.yml]]`
- `[[implementations/leumitdb/semgrep]]`
- `[[implementations/leumitdb/scripts/semgrep-rule-test.mjs]]`

### Current lint-blocking findings grouped by repair lane

| Lane | Rule(s) | Count / evidence | Blocking files | Required response |
|---|---|---:|---|---|
| Command registry hardening | `COMMAND-001` | 1 | `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/commandRuntime.ts]]` | Add `COMMAND_REGISTRY`, `isRegisteredCommandId`, `assertRegisteredCommandId`; validate command IDs before render/dispatch. |
| User Management visibility/flows | `USERMGMT-003`, `DIALOG-001`, `CONTROL-001` | 3+ | `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx]]`, `[[implementations/leumitdb/frontend/src/clients/leumitdb/contributions/user-admin/UserManagementContribution.tsx]]` | Hide Users node for non-admins; remove native confirm; move create/reset/delete flows to shell dialog/overlay models. |
| Product native controls | `CONTROL-001`, semgrep native-control rules | 6+ shell-policy findings; semgrep also blocks | `leumitWorkbenchModel.tsx`, `LoginScreen.tsx`, `UserManagementContribution.tsx` | Remove product-owned `<form>`, `<ol>`, `<li>` and direct native controls, or create exact spec-backed auth-only exception. |
| Direct contribution UI | semgrep `no-jsx-in-contributions`, `no-react-state-in-contributions`, `no-shell-control-primitives-in-client-ui` | Included in 202 semgrep findings | Metadata/VDB contribution files | Contributions export declarative builders/models only or move React examples to test-only fixtures outside active import graph. |
| Variant and secondary shell state | `LAYOUT-005` | 2 | `[[implementations/leumitdb/frontend/src/shell/components/EditorArea.tsx]]`, `[[implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.tsx]]` | Add surface-set/variant model and secondary selection wiring. |
| Operation dialog contract | `DIALOG-001` | 2+ | `[[implementations/leumitdb/frontend/src/shell/components/OperationDialog.tsx]]`, User Management confirm | Add close policy; deny close while running; remove native modals. |
| Overlay stack ownership | `DIALOG-001`, semgrep modal rules | gap verified by subagent | `[[implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx]]` | OverlayHost owns settings, operation, confirmation, command-payload, and error dialogs. |
| Panel contribution model | `PANEL-001` | 1 | `[[implementations/leumitdb/frontend/src/shell/components/Panel.tsx]]` | Return null/collapse when no tabs/content exist. |
| Dense table contract | `TABLE-001` | 1 | `[[implementations/leumitdb/frontend/src/shell/editor-surfaces/types.ts]]` | Add table fields: `valuePath`, `selectionMode`, `sort`, `filters`, `contextMenu`, keyboard/secondary selection model. |
| Settings selectors/primitives | `SETTINGS-002` | 8+ | `[[implementations/leumitdb/frontend/src/shell/settings/SettingsModal.tsx]]`; also SemanticShell settings drift | Use `shell.settings.appearance.*` selectors and required primitives. |
| CSS selector determinism/card cleanup | `LAYOUT-004`, semgrep card rules | 10+ | `[[implementations/leumitdb/frontend/src/shell/theme/tokens.css]]`, `[[implementations/leumitdb/frontend/src/styles.css]]` | De-duplicate shell frame selectors; remove/quarantine workbench card CSS; distinguish token-scope selectors from frame-layout selectors. |

## Implementation checkpoint — ignite slice, 2026-05-21 19:54 IDT

Branch state after the first execution slice:

- `pnpm run check:shell-policy`: **passed**, 690 files scanned, 0 findings.
- `pnpm --filter @leumitdb/frontend typecheck`: **passed**.
- Focused Vitest suite: **passed**, 7 files / 48 tests.
- Full frontend test suite: **passed**, 18 files / 86 tests.
- Frontend build: **passed** with existing chunk-size warning.
- `pnpm run test:policy`: **passed**, 15 policy tests.
- `pnpm run semgrep:validate`: **passed**.
- `pnpm run semgrep:test`: **passed**, 40 expected findings across 18 rules.
- `pnpm run lint`: **failed intentionally on remaining Semgrep blockers** after frontend ESLint, shell-policy, and dependency-cruiser passed.

Static-analysis reliability repair:

- `check:semgrep` now runs Semgrep with `--jobs 1` in `[[implementations/leumitdb/package.json]]`.
- Reason: default Semgrep parallel engine repeatedly failed in this environment with `io_uring_queue_init` allocation errors before returning useful findings.
- Result: `pnpm run lint` now reaches a deterministic Semgrep result instead of an engine failure.

Semgrep blocker baseline after the slice: **200 blocking findings**.

| Semgrep rule | Count | Repair lane |
|---|---:|---|
| `leumitdb.no-jsx-in-contributions` | 83 | Wave 7: pure declarative contributions; move JSX to shell hosts/model descriptors. |
| `leumitdb.no-react-state-in-contributions` | 28 | Wave 7: move runtime state/effects into app binding or shell runtime. |
| `leumitdb.no-raw-editor-surface-actions` | 27 | Wave 4/8: replace raw action literals with registered command factory/binding. |
| `leumitdb.no-inline-workbench-command-construction` | 24 | Wave 5/8: centralize product command descriptors/handlers in registry. |
| `leumitdb.no-shell-host-or-registry-in-contributions` | 12 | Wave 7: contributions declare surface definitions only; shell/app owns host registries. |
| `leumitdb.no-missing-capability-placeholders` | 11 | Wave 5: implement, hide, or story-defer missing Function Pack/Management/metadata/VDB flows. |
| `leumitdb.no-shell-control-primitives-in-client-ui` | 5 | Wave 4/7: replace client primitive imports with shell model hosts or exact exceptions. |
| `leumitdb.no-react-import-in-contributions` | 4 | Wave 7: remove React imports from contribution model builders. |
| `leumitdb.no-component-exports-in-contributions` | 3 | Wave 7: remove exported React components from contribution modules. |
| `leumitdb.no-generic-surface-command-forwarding` | 2 | Wave 8: resolve surface commands through explicit registered handlers. |
| `leumitdb.no-client-fallback-command-handler` | 1 | Wave 8: remove unknown-command fallback path while preserving safe validation. |

Completed in this slice:

- Command registry hardening.
- Admin-only `management.users` visibility and generic shell current-user action contribution.
- OperationDialog close policy and disabled header/footer close controls.
- User delete shell confirmation dialog replacing `window.confirm`.
- Native product `<form>`, `<ol>`, and `<li>` shell-policy removals in current app surfaces.
- Table dense-contract type fields and shell table `valuePath` support.
- Shell editor surface-set/variant type contracts and secondary selection wiring.
- Panel collapse/null rendering.
- Settings selector namespace alignment.
- Deterministic shell selector CSS ownership and token selectors.

Next repair priority:

1. Remove component/JSX/state exports from contribution modules by introducing shell-owned contribution hosts.
2. Replace inline `toWorkbenchCommand({...})` and raw editor action literals with command registry factories.
3. Hide/implement missing-capability placeholders rather than exposing disabled live commands.
4. Finish route-level `/management/users` behavior and shell-freeze regression coverage.
5. Continue OverlayHost descriptor-stack work for create/reset/delete dialogs and command payload/error overlays.

## Wave 0 — Process, story gate, and spec reconciliation

No implementation code changes start before this wave is complete.

| Task | Owner | Files | Acceptance |
|---|---|---|---|
| Create or link successor implementation story/packet. | @sm/@po, orchestrator support | `ApplicationShell/docs/stories/` | Story has acceptance criteria, task checklist, File List, quality gates, and references this plan. No code starts without this. |
| Protect pre-existing nested repo changes. | Orchestrator + DevOps | `[[implementations/leumitdb]]` | Existing uncommitted backend/package/script/static-analysis changes are not overwritten, reverted, or cleaned. |
| Reconcile User Management placement in specs. | Architect + UX + QA | `[[ApplicationShell/LeumitDB/05-frontend/user-management-contribution.md]]`, `[[ApplicationShell/LeumitDB/05-frontend/management-screens.md]]`, `[[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout.md]]`, `[[ApplicationShell/LeumitDB/05-frontend/current-activity-model.md]]` | Specs explicitly agree: no standalone Users activity; no Settings tab; admin-only Management node + menu shortcut + route. |
| Reconcile Management default/tree conflict. | Architect + PO | Same Management specs | Decide and document whether default Management selection remains `serverInstance` while menu/route select `management.users`; current spec evidence favors `serverInstance` default. |
| Reconcile Management runtime scope. | Architect + product | `management-layout.md`, `management-screens.md`, backend/user-management specs | Management tree includes required runtime/server/saved-state surfaces and admin Users node, or specs are updated with explicit deferrals. |
| Reconcile Function Packs scope. | Architect + PO | `[[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md]]`, `[[ApplicationShell/LeumitDB/03-architecture/activity-model.md]]` | Function Packs is admin-only; either real `functionPack.form`/`functionSource.code` surfaces are in scope, or a story-backed deferral hides/blocks it correctly. |
| Reconcile status/runtime tree adornments. | Architect + UX | `activity-model.md`, `connections-layout.md`, legacy activity status docs | Ban standalone runtime/status explorer nodes; explicitly decide whether profile-level active/status adornments are allowed. |
| Reconcile Settings entrypoint conflict. | Orchestrator + architect | `[[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md]]`, `[[ApplicationShell/SemanticShell/05-frontend/components/activity-bar.md]]`, `[[ApplicationShell/SemanticShell/05-frontend/settings-modal.md]]` | LeumitDB no longer implies TopBar settings if SemanticShell owns ActivityBar settings; Settings content remains shell-owned. |
| Confirm visual default theme decision. | UX + PO | `[[ApplicationShell/LeumitDB/diagrams/prompts/google-stitch-editor-surface-variants.md]]`, theme specs | Decide whether light Stitch prompt is normative default or mock-only; record before changing runtime default. |
| Fix activity-count documentation drift. | Architect | `[[ApplicationShell/LeumitDB/03-architecture/activity-model.md]]` | “Four activities” typo corrected or justified; Function Packs appears consistently in layout links. |

## Wave 1A — Lint/semgrep unblock control wave

This wave turns every current gate blocker into an explicit early task. It may be split into multiple implementation stories, but it must be executed before product visual polish.

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Add command registry hardening. | worker-command-runtime | `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/commandRuntime.ts]]`, command tests | `COMMAND_REGISTRY`, `isRegisteredCommandId`, `assertRegisteredCommandId` exist; invalid command IDs fail before render/dispatch; `COMMAND-001` passes. |
| Add rule-ID acceptance map to story. | QA + worker-policy | Story + policy docs | Story maps every current shell-policy and semgrep blocker to a task or exact exception. |
| Run policy/semgrep baseline and persist counts. | QA | `[[implementations/leumitdb]]` | Current `check:shell-policy` and `check:semgrep` outputs are captured in story before changes, including 33 and 202 counts. |
| Move `TABLE-001`, `SETTINGS-002`, `LAYOUT-004`, `CONTROL-001`, `DIALOG-001`, `PANEL-001`, `USERMGMT-003` into first implementation milestone. | Orchestrator | This plan + story | No lint-blocking rule remains only in a late advisory wave. |
| Define native-control/card exception contract. | Architect + QA | policy checker ApplicationShell/docs/tests | Any exception has exact file/path, selector/control, spec citation, owner, reason, expiry/review date, and negative test. No broad product surface allowlist. |
| Decide auth-only login exception or shell auth form host. | Architect + UX | `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/LoginScreen.tsx]]`, auth specs | Login native form/card is either converted to shell/auth host or documented as narrow non-workbench exception with policy/test coverage. |

## Wave 1B — User Management placement, responsiveness, and shell decoupling

This wave directly addresses the missed live-risk finding: switching to User Management must not freeze the shell, and placement must match specs.

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Remove/quarantine standalone `users.activity` legacy paths. | worker-activity-model | `[[ApplicationShell/frontend/src/leumitdb/product/leumitDbActivityCatalog.ts]]`, `[[ApplicationShell/frontend/src/leumitdb/product/activityRegistry.test.tsx]]`, active tests | No active or legacy registry/test requires `users.activity` / `User Admin` as ActivityBar item unless marked test-only/stale. |
| Keep User Management out of Settings. | worker-settings-policy | Settings ApplicationShell/docs/tests, policy tests | Regression test proves User Management is not registered as a settings tab; future product setting tabs require schema/section and non-CRUD scope. |
| Hide `management.users` for non-admins. | worker-user-admin | `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx]]` | Non-admin Management tree lacks Users; admin tree includes Users; `USERMGMT-003` passes. |
| Preserve direct forbidden behavior. | worker-user-admin | `App.tsx`, route/select handling, tests | Forced `/management/users` or forced selection by non-admin renders `userManagement.forbidden` with no create/reset/delete controls. |
| Implement `/management/users` route into same Management surface. | worker-routing | `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/App.tsx]]`, shell selection adapter | Route selects `management.activity + management.users` for admin; unauth redirects/login state; non-admin forbidden. |
| Decouple generic shell from LeumitDB IDs. | worker-shell-menu | `[[implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.tsx]]`, `[[implementations/leumitdb/frontend/src/shell/components/CurrentUserMenu.tsx]]`, product shell adapter | Shell accepts contributed user-menu actions/selection targets. No generic shell string references to `management.users`, `management.activity`, or `leumitdb.users.open`. |
| Fix current-user menu label and ARIA. | worker-shell-menu | `CurrentUserMenu.tsx`, tests | Button label/aria is `Current user: {username}`; admin-only Manage users item remains a shortcut, not a new activity. |
| Add shell-freeze regression tests. | worker-qa | ProductShell/user-admin tests, optional Playwright | Clicking Manage users and selecting Users leaves ActivityBar/Explorer/Editor responsive; background is blocked only while OverlayHost dialogs are open. |

## Wave 2 — OverlayHost, OperationDialog, and modal ownership

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Add `closePolicy`, allowed close elements, actions, terminal state, and auto-close metadata to `ShellOperationDialogModel`. | worker-shell-overlay | `[[implementations/leumitdb/frontend/src/shell/components/OperationDialog.tsx]]`, operation tests | Running operations with `blocked-while-running` cannot close via Close, Escape, backdrop, or `onOpenChange(false)`; terminal states can close. |
| Open OperationDialog before awaiting long operations. | worker-product-adapter | `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx]]` | Deferred-promise tests show dialog appears while command is running, progress/logs update, terminal result enables close. |
| Make OverlayHost own the modal stack. | worker-shell-overlay | `[[implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx]]`, overlay store/context | OverlayHost owns settings, operation, confirmation, command payload, error descriptors, backdrop policy, focus trap, and focus return. No document-click listener for settings. |
| Replace product-injected arbitrary overlay children with descriptors. | worker-shell-overlay | `SemanticWorkbench.tsx`, ProductShell model | Product code dispatches shell overlay descriptors; shell renders approved overlay kinds. |
| Replace `window.confirm` delete flow. | worker-user-admin | `[[implementations/leumitdb/frontend/src/clients/leumitdb/contributions/user-admin/UserManagementContribution.tsx]]`, user-admin tests | Delete opens shell confirmation dialog named `Delete user`; `window.confirm` spy can throw without failing test; focus returns. |
| Move create/reset password flows into dialogs. | worker-user-admin | same | Create/reset use shell dialogs with confirm-password validation, clear secret fields on cancel/success, no inline password field in table rows. |
| Add blocked-background/focus tests. | worker-qa | OverlayHost/OperationDialog tests | While modal open, background shell controls do not fire; Escape/backdrop follow policy; focus first/return behavior covered. |

## Wave 3 — Shell state: surface sets, variants, secondary selection, panel

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Introduce `EditorSurfaceSet` / `EditorSurfaceVariant` model. | worker-shell-editor | `[[implementations/leumitdb/frontend/src/shell/workbench/types.ts]]`, `EditorArea.tsx`, editor surface hosts | Shell tracks `activeVariantId` keyed by activity + selected node; dirty/blocked variant switches are modeled. |
| Render shell-owned variant switcher in EditorArea. | worker-shell-editor | `EditorArea.tsx`, styles/tests | Metadata set shows `Graph | Objects`; VDB variants render per spec. |
| Implement exact VDB variant sets. | worker-product-surfaces | `leumitWorkbenchModel.tsx`, VDB model builders | L1: `Fields | Preview SQL`; Namespace: `Objects | Fields | Graph`; L2: `Fields | Graph | SQL | Preview`; L3: `SQL | Preview`. |
| Wire `onSecondarySelect` through shell store. | worker-shell-editor | `SemanticWorkbench.tsx`, `EditorSurfaceHost.tsx`, state files | Table rows/cells, graph nodes/edges, form fields, code ranges update SecondarySideBar; variant switches clear/replace secondary selection as specified. |
| Replace static `activity.secondarySideBar`. | worker-shell-editor | workbench types/components | SecondarySideBar resolves by active activity + surface + secondary selection, not a static activity prop. |
| Add activity-specific SecondarySideBar renderers. | worker-product-surfaces | product model builders | Metadata and VDB show selected graph/table/code/form details; Connections default secondary is closed/empty guidance; Management user/runtime details are contextual. |
| Collapse Panel when no contributed content exists. | worker-shell-layout | `[[implementations/leumitdb/frontend/src/shell/components/Panel.tsx]]`, `SemanticWorkbench.tsx`, layout tests | `PANEL-001` passes; activities with no tabs do not consume bottom space; collapse state only applies when tabs exist. |
| Track active panel tab in shell layout state. | worker-shell-layout | state/types/tests | Active tab persists per activity/node where appropriate and resets when contributions disappear. |

## Wave 4 — Dense table host and product surface alignment

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Extend `TableSurfaceColumn` with required `valuePath`. | worker-table | `[[implementations/leumitdb/frontend/src/shell/editor-surfaces/types.ts]]` | `TABLE-001` value-path requirement passes; columns without value path fail tests. |
| Extend `TableSurfaceModel` interactions. | worker-table | types + `TableSurfaceHost.tsx` | Model includes `selectionMode`, selected row/cell, `sort`, `filters`, `columnVisibility`, `contextMenuCommands`, diagnostics/validation target mapping, keyboard-navigation contract. |
| Implement dense table UX in shell host. | worker-table | `TableSurfaceHost.tsx`, styles/tests | Sticky headers, row/cell focus, multi-select where declared, keyboard row navigation, sort/filter controls, context-menu dispatch, secondary selection. |
| Make VDB and Metadata filters interactive or explicitly disabled. | worker-product-surfaces | Metadata/VDB model builders | Filter controls update table models; read-only fake filters are removed or disabled with visible/spec-backed reason. |
| Move product log lists into shell Panel/List/ScrollArea models. | worker-product-surfaces | `leumitWorkbenchModel.tsx`, shell panel/list host | Product-owned `<ol>/<li>` removed; logs render through shell-owned components. |
| Move product forms to shell FormSurface/Dialog models. | worker-product-surfaces | Metadata root editor, VDB root editor, User Management create flow | Product-owned `<form>` removed from app/contribution files, or exact auth-only exception exists. |

## Wave 5 — Product activity model completion and runtime data propagation

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Implement or reconcile Management runtime surfaces. | worker-management | `leumitWorkbenchModel.tsx`, management APIs/tests | Management has `serverInstance.form`, `savedState.form`, Avatica/JDBC status, start/stop/activate/restore/delete commands, and Panel logs/results as specified or explicitly deferred. |
| Fix Management default selection. | worker-management | same | Default selection follows reconciled spec, likely `serverInstance`; Manage users shortcut/route still selects `management.users`. |
| Remove/spec-authorize `management.maintenance`. | worker-management | same | Unsupported Maintenance placeholder is removed or backed by a spec/story. |
| Propagate active runtime connection. | worker-connections-runtime | `connectionProfiles.ts`, `metadataCatalog.ts`, `virtualDatabases.ts`, workbench bootstrap | Workbench loads current active connection, refreshes after connect/disconnect, and passes it to Metadata/VDB states. |
| Align command disabled predicates. | worker-connections-runtime | command builders/tests | Metadata import/refresh and VDB preview/publish use the same active-connection predicate across toolbar/context menu/editor. |
| Repair Function Packs visibility and shape. | worker-function-packs | Function Packs model/tests | Non-admin users do not see Function Packs. Admin sees real `functionPack.form`/`functionSource.code` or a story-backed hidden/blocked deferral. |
| Quarantine legacy `activityApiStatus` explorer paths. | worker-cleanup | `ApplicationShell/frontend/src/leumitdb/product/*`, fixtures/tests | No fallback `*.status` explorer nodes or `activityApiStatus` node class remain in active/legacy tests unless explicitly marked stale fixture. |
| Reconcile active/status tree adornments. | worker-ux-product | Connections model/spec/tests | No standalone runtime/status explorer nodes; profile-level status/active adornment follows reconciled rule. |

## Wave 6 — Settings compliance and primitive API completion

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Align implementation SettingsModal selectors. | worker-settings | `[[implementations/leumitdb/frontend/src/shell/settings/SettingsModal.tsx]]`, tests | Selectors use `shell.settings.appearance.colorMode`, `.density`, `.accent`, `.uiFontSize`, `.editorFontSize`, `.reducedMotion`, `.highContrastBorders`; `SETTINGS-002` passes. |
| Replace settings controls with required primitives. | worker-primitives | `[[implementations/leumitdb/frontend/src/shell/ui/primitives.tsx]]`, settings modal | Theme/density use `SegmentedControl`; accent uses `SwatchGroup`; font sizes use `Stepper`; booleans use `Switch`. |
| Fix font-size bounds. | worker-settings | `ThemeProvider.tsx` | UI font size clamps to spec range; editor font size clamps to spec range. |
| Align SemanticShell reference settings implementation. | worker-semanticshell-settings | `[[ApplicationShell/frontend/src/semantic-shell/settings]]`, `themeStorage.ts` | Appearance tab has seven controls/selectors; persistence key follows spec (`semantic-shell.appearance.v1`) or spec is amended. |
| Remove User Management from settings regression risk. | worker-settings-policy | tests/policy docs | Test proves user/admin CRUD is not a Settings tab; Settings modal contains only approved sections. |
| Complete primitive disposition list. | worker-primitives | primitive exports/docs/tests | `AlertDialog`, `ScrollArea`, `EmptyState`, `StatusBadge`, `SegmentedControl`, `Stepper`, `SwatchGroup` are implemented or explicitly deferred by spec amendment. |

## Wave 7 — CSS/token cleanup, card cleanup, and direct UI purge

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| De-duplicate shell frame selectors. | worker-style | `[[implementations/leumitdb/frontend/src/styles.css]]`, `[[implementations/leumitdb/frontend/src/shell/theme/tokens.css]]` | Frame/layout selectors are unique. Theme token selectors are either policy-allowed exact patterns or moved to compliant scheme. `LAYOUT-004` passes. |
| Remove/quarantine `profileCard*` workbench CSS. | worker-style | `styles.css` | No profile/card workbench CSS remains active; no product card layout can be reintroduced unnoticed. |
| Classify or convert auth/blocked-state cards. | worker-style + architect | `LoginScreen.tsx`, blocked state CSS | `loginScreen__card` / `productBlocked__card` are either non-workbench exceptions with tests or converted to shell/auth/empty-state primitives. |
| Purge direct React contribution UI. | worker-cleanup | `metadata-catalog/index.tsx`, `virtual-databases/index.tsx`, contribution files | Contribution files export declarative model builders only, or React examples move to test-only fixtures outside active import graph. Semgrep contribution rules pass. |
| Remove direct shell control primitive imports from client UI. | worker-cleanup | client/contribution files | Product/client code declares models; shell hosts render controls. Semgrep `no-shell-control-primitives-in-client-ui` passes. |
| Remove product native JSX controls. | worker-cleanup | product/app/contribution files | Semgrep `no-product-native-jsx-controls` and `CONTROL-001` pass without broad suppressions. |

## Wave 8 — Enforcement hardening and regression tests

| Task | Suggested subagent | Files | Acceptance |
|---|---|---|---|
| Add policy for no generic-shell product IDs. | worker-policy | policy checker/semgrep/tests | `SemanticWorkbench`/generic shell cannot hardcode LeumitDB activity/node/command IDs. |
| Add policy for no standalone user activity. | worker-policy | policy checker/semgrep/tests | `users.activity`, `user-admin.activity`, `user-admin.root`, `User Admin` activity placement fails unless in archived fixture. |
| Add settings-not-CRUD guard. | worker-policy | policy checker/semgrep/tests | User/admin CRUD cannot be registered as Settings tab without spec-backed settings schema. |
| Add active-runtime predicate tests. | worker-qa | product tests | Import/refresh/preview/publish disabled state is consistent before/after connect/disconnect. |
| Add accessibility smoke tests. | worker-a11y | frontend tests | ActivityBar/tree/tabs/dialog keyboard navigation, focus return, and blocked background behavior covered. |
| Add cross-spec activity consistency check. | worker-policy/spec | ApplicationShell/docs/spec tests or script | Activity registration IDs, layout docs, role visibility, and legacy fixtures stay aligned. |
| Add no runtime/status explorer node regression. | worker-policy | tests | No `.status` explorer nodes or `activityApiStatus` product node class in active trees unless spec explicitly allows. |
| Add screenshot/visual comparison checklist. | QA + UX | story/report | Final QA captures representative screens for Connections, Metadata, VDB, Management/User Management, Settings, OperationDialog. |

## Required verification gates

Run from `[[implementations/leumitdb]]` after each implementation slice where applicable, and all before final QA:

```text
pnpm run test:policy
pnpm run check:shell-policy
pnpm run semgrep:validate
pnpm run semgrep:test
pnpm run check:semgrep
pnpm run lint
pnpm run check:architecture
pnpm --filter @leumitdb/frontend typecheck
pnpm --filter @leumitdb/frontend test
pnpm --filter @leumitdb/frontend build
pnpm run contracts:check
pnpm run check:dev-env
pnpm run check:backend
```

Recommended aggregate gate before handoff:

```text
pnpm run check:frontend
pnpm run check:backend
pnpm run check
```

Optional only after frontend/backend are running and story requests browser coverage:

```text
pnpm run check:e2e
```

Run from vault root only if a root package manifest/scripts are present:

```text
npm run lint
npm run typecheck
npm test
```

Current known root state: vault root has no root `package.json` for these commands. If still true, record exact non-applicability in the story/report instead of treating root npm failures as product failures.

## Orchestrator sequencing

1. Complete Wave 0 and create/link a story before code changes.
2. Complete Wave 1A so every known lint/semgrep blocker is represented by a first milestone task.
3. Execute Wave 1B before broader visual repairs because User Management placement/shell freeze risk is user-visible and spec-critical.
4. Execute Wave 2 before product dialog repairs; product flows need shell overlay infrastructure.
5. Execute Wave 3 before deep Metadata/VDB/Management visuals; product surfaces need surface-set/secondary/panel primitives.
6. Execute Waves 4 and 5 in parallel only if file ownership is disjoint.
7. Execute Wave 6 and Wave 7 with policy tests updated in the same PR/slice to prevent reintroductions.
8. Execute Wave 8 continuously; policy gaps discovered during implementation should become tests before closing the story.
9. Final QA compares specs, screenshots, keyboard behavior, and all gates.

## Suggested parallel ownership

| Workstream | Owns | Avoids |
|---|---|---|
| shell-overlay | OverlayHost, OperationDialog, shell dialog primitives | Product UserManagement business API changes |
| shell-editor | EditorArea, surface-set/variant state, SecondarySideBar, Panel | Product-specific data transformation except adapter contracts |
| product-user-admin | Management Users node, route, user admin dialogs/tests | Generic shell ID handling after contract is provided |
| product-runtime | Active runtime connection, Metadata/VDB predicates, Management runtime surfaces | Overlay internals |
| settings-primitives | SettingsModal, ThemeProvider, primitive wrappers | User/admin CRUD placement |
| policy | checker, semgrep, architecture rules, tests | Product behavior except fixtures for rules |
| style-cleanup | CSS/token/card cleanup | State/model logic |

## Open decisions that must close before implementation

- Should `management.activity` default selection remain `serverInstance` while admin menu/route selects `management.users`? Current specs mostly say yes, but some User Management docs emphasize direct selection.
- Is Function Packs in this repair packet as real surfaces, or should it be admin-hidden/blocked behind an explicit deferred story?
- Are connection profile active/status adornments allowed as row adornments, or should all runtime status leave the tree entirely?
- Is the light-theme Stitch prompt normative runtime default, or only mock/reference art?
- Which inactive legacy `ApplicationShell/frontend/src/leumitdb/product/*` files are authoritative, archived, or test-only?
- Should `OperationDialog` use `role="alertdialog"` for all blocking operations, or `dialog` with alert regions only for terminal failures?
- Which missing primitives are mandatory now versus formal spec-amendment candidates?

## Definition of done for this repair program

- A valid story exists and tracks checklist + File List.
- No standalone User Management activity exists in active or non-archived registries.
- User Management is admin-only under Management, not Settings.
- Generic shell contains no LeumitDB-specific IDs.
- OverlayHost owns all modals/dialogs and OperationDialog blocks close while running.
- Metadata/VDB/Management surfaces use shell variants, dense tables, SecondarySideBar, and Panel according to specs.
- Settings uses required appearance controls/selectors.
- Product/client/contribution code does not render forbidden native controls, card workbench layouts, or direct shell primitive UI.
- All required implementation gates pass from `[[implementations/leumitdb]]`.
- Final QA report records screenshots/keyboard checks and links gate outputs.

---

# Authoritative granular implementation checklist

This section is the executable contractor checklist. It supersedes the earlier wave tables when assigning work. Keep every checkbox synchronized with the successor story File List and QA evidence.

## Nested contractor execution model

### Command structure

- [ ] **Orchestrator / Integration Lead** owns sequencing, merge order, final synthesis, and conflict resolution.
- [ ] **QA Lead** owns acceptance criteria, risk gates, review assignment, and final gate recommendation.
- [ ] **Architecture Lead** owns spec reconciliation, shell/product boundary decisions, and allowed exception approvals.
- [ ] **Policy Lead** owns shell-policy, semgrep, architecture checks, and regression rules.
- [ ] **Shell Platform Lead** owns shared shell files and can split into nested contractors:
  - [ ] Overlay contractor: OverlayHost, OperationDialog, dialogs, focus stack.
  - [ ] Editor contractor: EditorArea, surface sets, variants, SecondarySideBar.
  - [ ] Panel contractor: Panel contribution/collapse model.
  - [ ] Primitives contractor: Dialog, AlertDialog, Form, ScrollArea, SegmentedControl, Stepper, SwatchGroup.
  - [ ] Settings contractor: SettingsModal, ThemeProvider, settings selectors.
- [ ] **Product LeumitDB Lead** owns product model builders and can split into nested contractors:
  - [ ] User Management contractor.
  - [ ] Management Runtime contractor.
  - [ ] Connections/active runtime contractor.
  - [ ] Metadata Catalog contractor.
  - [ ] Virtual Databases contractor.
  - [ ] Function Packs contractor.
- [ ] **Cleanup Lead** owns legacy/quarantine work and CSS/card cleanup.
- [ ] **Review Lead** owns independent code review contractors and makes sure reviewers do not review their own code.

### Contractor operating rules

- [ ] Each contractor receives a bounded file ownership list before coding.
- [ ] Each contractor writes tests with its changes unless explicitly assigned to a paired QA contractor.
- [ ] Each contractor updates the story File List for every file it edits.
- [ ] Contractors must not revert or overwrite work from other contractors.
- [ ] Shared files require a named integration owner before concurrent work starts.
- [ ] Contractors return: files changed, tests added/updated, commands run, remaining risks.
- [ ] Review contractors run after each contractor slice, not only at the end.
- [ ] Any spec ambiguity becomes a Wave 0 decision item before code changes.
- [ ] Any exception to policy requires Architecture Lead + QA Lead approval and a negative policy test.
- [ ] Implementation contractors do not push; DevOps-only remote operations remain unchanged.

### Nested subagent pattern required for implementation

For each implementation slice, the Integration Lead should use this nested pattern:

- [ ] Spawn **builder contractor** for the bounded code change.
- [ ] Spawn **test contractor** for focused tests when tests can be written without touching builder-owned files.
- [ ] Spawn **review contractor** after builder returns, with read-only scope over the diff.
- [ ] Integration Lead applies/reconciles review findings.
- [ ] QA Lead verifies slice gates and updates the story checklist.

### Parallelization map

Safe parallel groups after Wave 0 decisions are complete:

- [ ] Group A: command registry + policy checker tests.
- [ ] Group B: OverlayHost/OperationDialog shell infrastructure.
- [ ] Group C: Settings selectors/primitives.
- [ ] Group D: User Management placement and route, after shell menu contract is decided.
- [ ] Group E: Table model/types and Panel collapse, if shared workbench type edits are coordinated.
- [ ] Group F: CSS/card cleanup and legacy fixture quarantine.

Do not parallelize without explicit integration ownership:

- [ ] `[[implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.tsx]]`
- [ ] `[[implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx]]`
- [ ] `[[implementations/leumitdb/frontend/src/shell/editor-surfaces/types.ts]]`
- [ ] `[[implementations/leumitdb/frontend/src/shell/ui/primitives.tsx]]`
- [ ] `[[implementations/leumitdb/frontend/src/styles.css]]`

## Wave 0 granular checklist — process and spec reconciliation

### Story and branch hygiene

- [ ] Create/link successor story in `ApplicationShell/docs/stories/`.
- [ ] Add story acceptance criteria copied from this plan's Definition of Done.
- [ ] Add story task checklist referencing these wave sections.
- [ ] Add story File List section before code starts.
- [ ] Add story QA Results section.
- [ ] Add story risk section for shell freeze, policy failures, and spec conflicts.
- [ ] Record current branch name in the story.
- [ ] Record nested repo status of `[[implementations/leumitdb]]` before implementation.
- [ ] Mark pre-existing nested repo changes as protected.
- [ ] Confirm no contractor is allowed to run `git reset`, `git clean`, or broad revert in `[[implementations/leumitdb]]`.

### Spec reconciliation decisions

- [ ] Update or decision-log User Management placement: Management node + menu shortcut + route, not standalone activity, not Settings.
- [ ] Update or decision-log Management default selection: likely `serverInstance`; menu/route selects `management.users`.
- [ ] Update or decision-log Management tree shape: runtime/server/saved-state surfaces plus admin-only Users node.
- [ ] Update or decision-log whether `management.maintenance` is removed, hidden, or backed by a story.
- [ ] Update or decision-log Function Packs: implement real admin-only surfaces or hide/defer with explicit story.
- [ ] Update or decision-log status/runtime tree adornments: standalone status nodes banned; decide profile-level badges.
- [ ] Update or decision-log settings entrypoint: ActivityBar/OverlayHost settings, not TopBar product settings.
- [ ] Update or decision-log light theme default vs mock-only Stitch prompt.
- [ ] Fix activity-count drift in `[[ApplicationShell/LeumitDB/03-architecture/activity-model.md]]` or record deferral.
- [ ] Add Function Packs to layout/spec index consistency or record deferral.

### Wave 0 reviews

- [ ] Architecture Lead reviews spec decisions.
- [ ] QA Lead reviews story acceptance criteria.
- [ ] Product/PO reviews scope and deferrals.
- [ ] Policy Lead confirms no planned exception is broad or permanent.

## Wave 1A granular checklist — lint/semgrep unblock foundation

### Baseline capture

- [ ] Run `cd implementations/leumitdb && pnpm run check:shell-policy`.
- [ ] Capture current shell-policy finding count in story.
- [ ] Run `cd implementations/leumitdb && pnpm run check:semgrep`.
- [ ] Capture current semgrep finding count in story.
- [ ] Run `cd implementations/leumitdb && pnpm run semgrep:validate`.
- [ ] Run `cd implementations/leumitdb && pnpm run semgrep:test`.
- [ ] Record failures and expected blockers before code changes.

### Command registry contractor checklist

- [ ] Add `COMMAND_REGISTRY` to `commandRuntime.ts`.
- [ ] Add `isRegisteredCommandId(commandId)`.
- [ ] Add `assertRegisteredCommandId(commandId)`.
- [ ] Use assertion before command render.
- [ ] Use assertion before command dispatch.
- [ ] Add test for valid registered command.
- [ ] Add test for invalid command rejected before dispatch.
- [ ] Add test for invalid command rejected before render.
- [ ] Update policy checker fixture if needed.
- [ ] Verify `COMMAND-001` is gone.

### Policy/semgrep contractor checklist

- [ ] Map every current `check:shell-policy` rule ID to a story task.
- [ ] Map semgrep `no-jsx-in-contributions` findings to cleanup tasks.
- [ ] Map semgrep `no-product-native-jsx-controls` findings to form/list/table host tasks.
- [ ] Map semgrep `no-shell-control-primitives-in-client-ui` findings to declarative model tasks.
- [ ] Map semgrep `no-product-card-workbench-surface` findings to CSS/card tasks.
- [ ] Add policy fixture for no generic-shell LeumitDB IDs.
- [ ] Add policy fixture for no standalone User Management activity.
- [ ] Add policy fixture for User Management not being a Settings tab.
- [ ] Add negative test for broad native-control allowlist rejection.
- [ ] Add positive test for exact shell-owned native control allowance.

### Exception contract checklist

- [ ] Define exact suppression syntax for every allowed exception.
- [ ] Require rule ID in exception.
- [ ] Require owner in exception.
- [ ] Require reason in exception.
- [ ] Require expiry/review date in exception.
- [ ] Require exact file/path scope in exception.
- [ ] Require spec citation in exception.
- [ ] Require negative test that exception does not generalize.
- [ ] Decide whether login/auth is converted or exceptioned.
- [ ] Decide whether blocked-state card is converted or exceptioned.

## Wave 1B granular checklist — User Management placement and shell responsiveness

### Shell/product menu contract

- [ ] Define generic current-user-menu contribution model.
- [ ] Remove hardcoded `leumitdb.users.open` from generic shell component.
- [ ] Remove hardcoded `Manage users` label from generic shell component.
- [ ] Remove hardcoded `management.activity` from generic shell workbench code.
- [ ] Remove hardcoded `management.users` from generic shell workbench code.
- [ ] Add product-provided menu action for admin Manage users.
- [ ] Add product-provided selection target for `management.activity + management.users`.
- [ ] Add test that generic shell has no LeumitDB ID strings.
- [ ] Add test that ProductShell contributes Manage users for admin.
- [ ] Add test that ProductShell omits Manage users for non-admin.

### User Management activity placement

- [ ] Verify active activity ID list has no `users.activity`.
- [ ] Verify active activity ID list has no `user-admin.activity`.
- [ ] Quarantine or update legacy `ApplicationShell/frontend/src/leumitdb/product/leumitDbActivityCatalog.ts`.
- [ ] Quarantine or update legacy activity registry tests requiring `users.activity`.
- [ ] Add regression test: no ActivityBar button for User Management/User Admin.
- [ ] Add regression test: Management ActivityBar button still exists for authorized users.
- [ ] Add regression test: Admin can open Management / Users from tree.
- [ ] Add regression test: Admin menu shortcut selects Management / Users.
- [ ] Add regression test: User Management does not appear in Settings tabs.

### Admin visibility and route

- [ ] Filter `management.users` tree node by `currentUser.admin`.
- [ ] Ensure non-admin direct forced selection renders `userManagement.forbidden`.
- [ ] Ensure forbidden state has no create button.
- [ ] Ensure forbidden state has no reset controls.
- [ ] Ensure forbidden state has no delete controls.
- [ ] Implement `/management/users` route parsing.
- [ ] Unauthenticated `/management/users` goes to login/unauthenticated state.
- [ ] Admin `/management/users` selects `management.activity + management.users`.
- [ ] Non-admin `/management/users` renders forbidden state.
- [ ] Add tests for all route states.

### Shell freeze regression

- [ ] Add test clicking current-user menu Manage users leaves ActivityBar responsive.
- [ ] Add test selecting Management / Users leaves Explorer responsive.
- [ ] Add test switching away from Users after opening it works.
- [ ] Add test returning to Users after switching away works.
- [ ] Add test failed user list load does not freeze shell.
- [ ] Add test user-admin forbidden state does not freeze shell.
- [ ] Add test overlay open blocks background only while overlay is open.
- [ ] Add optional browser/e2e smoke for the reported live freeze path.

### User Management region integration

- [ ] Add selected-user SecondarySideBar model.
- [ ] Add empty selected-user guidance.
- [ ] Add user command result Panel tab/model.
- [ ] Add user error Panel routing.
- [ ] Remove inline reset password row input.
- [ ] Move reset password to shell dialog.
- [ ] Move create user to shell dialog or shell form surface.
- [ ] Move delete confirmation to shell AlertDialog.

## Wave 2 granular checklist — OverlayHost and OperationDialog

### OverlayHost infrastructure

- [ ] Define overlay descriptor union: settings.
- [ ] Define overlay descriptor union: operation.
- [ ] Define overlay descriptor union: confirmation.
- [ ] Define overlay descriptor union: command payload form.
- [ ] Define overlay descriptor union: error.
- [ ] Add overlay stack state.
- [ ] Add overlay open action.
- [ ] Add overlay close request action.
- [ ] Add overlay force close action for terminal states.
- [ ] Add opener/focus-return tracking.
- [ ] Remove document click listener for settings.
- [ ] Replace arbitrary overlay children with descriptor rendering.
- [ ] Add invalid descriptor shell error rendering.
- [ ] Add tests for stack order.
- [ ] Add tests for focus first element.
- [ ] Add tests for focus return.
- [ ] Add tests for backdrop policy.
- [ ] Add tests for Escape policy.

### OperationDialog model

- [ ] Add `closePolicy` field.
- [ ] Add `blocked-while-running` close policy value.
- [ ] Add terminal close-enabled derivation.
- [ ] Add actions array.
- [ ] Add optional cancel command/action.
- [ ] Add success auto-close metadata.
- [ ] Add output/log scroll region semantics.
- [ ] Add progress/running state semantics.
- [ ] Add conflict group or background-blocking metadata if required.
- [ ] Update OperationDialog rendering for disabled close.
- [ ] Update OperationDialog `onOpenChange(false)` to obey policy.
- [ ] Update Close button to obey policy.
- [ ] Update Escape/backdrop behavior to obey policy.
- [ ] Add running blocked-close unit test.
- [ ] Add terminal close-enabled unit test.
- [ ] Add Escape denied while running test.
- [ ] Add backdrop denied while running test.
- [ ] Add output/log scroll test.

### Product operation usage

- [ ] Open IBM i test dialog before awaiting backend promise.
- [ ] Open IBM i connect dialog before awaiting backend promise.
- [ ] Stream/update progress/log/terminal state.
- [ ] Disable conflicting connection commands while operation runs.
- [ ] Terminal success updates active connection state.
- [ ] Terminal failure routes diagnostics to OperationDialog and Panel if specified.
- [ ] Add deferred-promise test for test connection.
- [ ] Add deferred-promise test for connect.
- [ ] Add background command blocked test.

## Wave 3 granular checklist — surface variants, secondary selection, Panel

### Surface-set model

- [ ] Add `EditorSurfaceSet` type.
- [ ] Add `EditorSurfaceVariant` type.
- [ ] Add `activeVariantId` to shell state.
- [ ] Add variant default resolution.
- [ ] Add variant persistence key by activity + node.
- [ ] Add dirty/blocked variant switch hook.
- [ ] Add variant switch action.
- [ ] Add variant switch UI in EditorArea.
- [ ] Add tests for variant default.
- [ ] Add tests for variant switching.
- [ ] Add tests for primary selection preserved across variant switch.
- [ ] Add tests for secondary selection cleared/replaced across variant switch.

### Required product variants

- [ ] Metadata set renders `Graph | Objects`.
- [ ] Metadata graph variant opens by default where spec says graph.
- [ ] Metadata objects variant renders table model.
- [ ] VDB L1 renders `Fields | Preview SQL`.
- [ ] VDB namespace renders `Objects | Fields | Graph`.
- [ ] VDB L2 renders `Fields | Graph | SQL | Preview`.
- [ ] VDB L3 renders `SQL | Preview`.
- [ ] Add tests for each variant set.
- [ ] Add tests for unsupported selection state.

### SecondarySideBar wiring

- [ ] Add `secondarySelection` to workbench selection state.
- [ ] Add `activeSurfaceId` to selection context.
- [ ] Pass `onSecondarySelect` from `EditorSurfaceHost` to shell state.
- [ ] Emit secondary selection from table row.
- [ ] Emit secondary selection from table cell where declared.
- [ ] Emit secondary selection from graph node.
- [ ] Emit secondary selection from graph edge.
- [ ] Emit secondary selection from form field where declared.
- [ ] Emit secondary selection from code range/identifier where declared.
- [ ] Replace static activity SecondarySideBar with resolver.
- [ ] Add metadata graph node secondary test.
- [ ] Add metadata table row/cell secondary test.
- [ ] Add VDB field secondary test.
- [ ] Add VDB graph secondary test.
- [ ] Add Management user secondary test.

### Panel model

- [ ] Make Panel return null when no tabs/content.
- [ ] Ensure workbench layout removes bottom space when Panel null.
- [ ] Add collapsed state only when tabs exist.
- [ ] Track active panel tab per activity/node where needed.
- [ ] Remove empty placeholder tabs from Connections unless explicit content exists.
- [ ] Route operation logs/results to Panel only when specified.
- [ ] Add tests for no-panel layout.
- [ ] Add tests for tab contribution appearance.
- [ ] Add tests for active tab persistence/reset.

## Wave 4 granular checklist — dense tables and form/list host migration

### Table model fields

- [ ] Add required `valuePath` to table column type.
- [ ] Add optional accessor separate from `valuePath` if needed.
- [ ] Add `selectionMode` to table model.
- [ ] Add selected row state contract.
- [ ] Add selected cell state contract.
- [ ] Add sort model.
- [ ] Add filter model.
- [ ] Add column visibility model.
- [ ] Add context menu command model.
- [ ] Add keyboard navigation model.
- [ ] Add validation target mapping.
- [ ] Add diagnostics target mapping.
- [ ] Update all table model builders with `valuePath`.
- [ ] Add policy test for missing `valuePath`.
- [ ] Add policy test for missing `selectionMode`/`sort`/`contextMenu` where required.

### Table host UX

- [ ] Implement sticky header.
- [ ] Implement row focus.
- [ ] Implement cell focus where declared.
- [ ] Implement keyboard up/down navigation.
- [ ] Implement Enter/Space selection.
- [ ] Implement multi-select where declared.
- [ ] Implement sort interactions.
- [ ] Implement filter row interactions.
- [ ] Implement column visibility controls if in scope.
- [ ] Implement context menu dispatch.
- [ ] Emit secondary selection on row/cell selection.
- [ ] Add accessibility labels.
- [ ] Add tests for all core table interactions.

### Product native control migration

- [ ] Replace Metadata root product `<form>` with shell FormSurface/Dialog model.
- [ ] Replace VDB root product `<form>` with shell FormSurface/Dialog model.
- [ ] Replace User Management create `<form>` with shell dialog/form model.
- [ ] Replace Login `<form>` or classify exact auth exception.
- [ ] Replace connection log `<ol>/<li>` with shell Panel/List/ScrollArea model.
- [ ] Remove product native `<label>`/`input`/`select`/`button` where semgrep flags them.
- [ ] Add tests proving `CONTROL-001` count is zero or exact exceptions only.
- [ ] Add semgrep tests proving product native controls are blocked.

## Wave 5 granular checklist — product activity model and runtime data

### Management runtime

- [ ] Implement or restore `serverInstance` node.
- [ ] Implement or restore `savedState` nodes.
- [ ] Ensure runtime status is editor/panel content, not standalone status tree node.
- [ ] Implement `serverInstance.form` surface model.
- [ ] Implement `savedState.form` surface model.
- [ ] Add Avatica/JDBC status display.
- [ ] Add published VDB selector if in scope.
- [ ] Add JDBC URL preview if in scope.
- [ ] Add start Avatica command.
- [ ] Add stop Avatica command.
- [ ] Add activate compiled schema command.
- [ ] Add restore saved state command.
- [ ] Add delete saved state command.
- [ ] Remove or spec-authorize `management.maintenance`.
- [ ] Add Management default selection test.
- [ ] Add Management runtime command tests.

### Active runtime connection propagation

- [ ] Load current active connection during workbench bootstrap.
- [ ] Store active runtime connection in shell/product state.
- [ ] Refresh active runtime after connect.
- [ ] Refresh active runtime after disconnect.
- [ ] Pass active runtime to Metadata state.
- [ ] Pass active runtime to VDB state.
- [ ] Align Metadata toolbar disabled predicates.
- [ ] Align Metadata context menu disabled predicates.
- [ ] Align VDB preview disabled predicates.
- [ ] Align VDB publish disabled predicates.
- [ ] Add import disabled before connect test.
- [ ] Add import enabled after connect test.
- [ ] Add disconnect disables tests.

### Function Packs

- [ ] Hide Function Packs for non-admins.
- [ ] Add admin sees Function Packs test.
- [ ] Add non-admin does not see Function Packs test.
- [ ] Implement `functionPack.form` or mark deferred in story.
- [ ] Implement `functionSource.code` or mark deferred in story.
- [ ] Remove `operator` access from legacy role requirements or quarantine legacy file.
- [ ] Replace missing-capability placeholder if in scope.
- [ ] If deferred, ensure placeholder is admin-only and visibly disabled with reason.

### Legacy/status cleanup

- [ ] Remove/quarantine legacy `activityApiStatus` node class.
- [ ] Remove/quarantine fallback `*.status` explorer nodes.
- [ ] Remove/quarantine legacy “Active runtime connection” explorer fixture.
- [ ] Add no `.status` explorer node test.
- [ ] Add no `activityApiStatus` active node-class test.
- [ ] Reconcile profile active/status row adornment.
- [ ] Add test for reconciled active/status behavior.

## Wave 6 granular checklist — Settings and primitives

### Settings selectors and controls

- [ ] Rename color mode selector to `shell.settings.appearance.colorMode`.
- [ ] Rename density selector to `shell.settings.appearance.density`.
- [ ] Rename accent selector to `shell.settings.appearance.accent`.
- [ ] Rename UI font selector to `shell.settings.appearance.uiFontSize`.
- [ ] Rename editor font selector to `shell.settings.appearance.editorFontSize`.
- [ ] Rename reduced motion selector to `shell.settings.appearance.reducedMotion`.
- [ ] Rename high contrast selector to `shell.settings.appearance.highContrastBorders`.
- [ ] Ensure open selector/command is `shell.settings.open`.
- [ ] Ensure close selector/command is `shell.settings.close`.
- [ ] Ensure Appearance tab selector matches spec.
- [ ] Add selector tests.
- [ ] Verify `SETTINGS-002` passes.

### Primitive implementation

- [ ] Implement/approve `Dialog` primitive.
- [ ] Implement/approve `AlertDialog` primitive.
- [ ] Implement/approve `ScrollArea` primitive.
- [ ] Implement/approve `EmptyState` primitive.
- [ ] Implement/approve `StatusBadge` primitive.
- [ ] Implement/approve `SegmentedControl` primitive.
- [ ] Implement/approve `Stepper` primitive.
- [ ] Implement/approve `SwatchGroup` primitive.
- [ ] Replace settings theme/density Select with SegmentedControl.
- [ ] Replace accent Select with SwatchGroup.
- [ ] Replace number Input controls with Stepper.
- [ ] Keep booleans on Switch.
- [ ] Add primitive unit tests.
- [ ] Add settings integration tests.

### Theme provider/settings persistence

- [ ] Clamp UI font size to spec range.
- [ ] Clamp editor font size to spec range.
- [ ] Confirm persistence key for implementation shell.
- [ ] Align SemanticShell reference settings implementation.
- [ ] Update SemanticShell SettingsModal to Appearance tab if in scope.
- [ ] Update SemanticShell theme storage key if in scope or record deferral.
- [ ] Add migration/backward compatibility if changing persisted key.

## Wave 7 granular checklist — CSS, cards, contribution UI purge

### CSS/token cleanup

- [ ] Inventory duplicate `.shell-root` selectors.
- [ ] Separate token-scope selectors from frame-layout selectors.
- [ ] Decide exact allowed token selector pattern.
- [ ] Remove duplicate shell frame selectors from `styles.css`.
- [ ] Remove duplicate shell frame selectors from `tokens.css` or policy-allow exact token selectors.
- [ ] Add style/policy test for duplicates.
- [ ] Verify `LAYOUT-004` passes.

### Card cleanup

- [ ] Remove/quarantine `profileCardGrid` CSS.
- [ ] Remove/quarantine `profileCard` CSS.
- [ ] Remove/quarantine unused card CSS selectors.
- [ ] Classify `loginScreen__card` as auth-only exception or convert.
- [ ] Classify `productBlocked__card` as blocked-state exception or convert.
- [ ] Add semgrep/policy test for no workbench-card surface.
- [ ] Add visual smoke for login/blocked state if exceptioned.

### Direct contribution UI purge

- [ ] Identify React components in Metadata contribution files.
- [ ] Move Metadata React components to shell hosts or test-only fixtures.
- [ ] Replace Metadata contribution direct primitive imports with declarative models.
- [ ] Identify React components in VDB contribution files.
- [ ] Move VDB React components to shell hosts or test-only fixtures.
- [ ] Replace VDB contribution direct primitive imports with declarative models.
- [ ] Remove React state from contribution files.
- [ ] Remove shell host/registry imports from contribution files.
- [ ] Verify semgrep contribution rules pass.

## Wave 8 granular checklist — code review, gates, final QA

### Slice-level review protocol

- [ ] Each builder contractor submits file list and commands run.
- [ ] Review contractor checks diff for spec adherence.
- [ ] Review contractor checks no broad policy suppression.
- [ ] Review contractor checks tests fail before/fail after where applicable or validates regression intent.
- [ ] QA Lead records slice gate result in story.
- [ ] Integration Lead resolves review comments before next dependent slice.

### Required command gates

- [ ] `cd implementations/leumitdb && pnpm run test:policy`
- [ ] `cd implementations/leumitdb && pnpm run check:shell-policy`
- [ ] `cd implementations/leumitdb && pnpm run semgrep:validate`
- [ ] `cd implementations/leumitdb && pnpm run semgrep:test`
- [ ] `cd implementations/leumitdb && pnpm run check:semgrep`
- [ ] `cd implementations/leumitdb && pnpm run lint`
- [ ] `cd implementations/leumitdb && pnpm run check:architecture`
- [ ] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck`
- [ ] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend test`
- [ ] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend build`
- [ ] `cd implementations/leumitdb && pnpm run contracts:check`
- [ ] `cd implementations/leumitdb && pnpm run check:dev-env`
- [ ] `cd implementations/leumitdb && pnpm run check:backend`
- [ ] `cd implementations/leumitdb && pnpm run check:frontend`
- [ ] `cd implementations/leumitdb && pnpm run check`
- [ ] Optional: `cd implementations/leumitdb && pnpm run check:e2e`

### Root command handling

- [ ] Check whether vault root has `package.json`.
- [ ] If root package exists, run `npm run lint`.
- [ ] If root package exists, run `npm run typecheck`.
- [ ] If root package exists, run `npm test`.
- [ ] If root package does not exist, record non-applicability in story/report.

### Final UX/visual QA

- [ ] Capture Connections screen.
- [ ] Capture IBM i test/connect OperationDialog running state.
- [ ] Capture IBM i test/connect OperationDialog terminal success/failure state.
- [ ] Capture Metadata Graph variant.
- [ ] Capture Metadata Objects variant.
- [ ] Capture VDB L1 variants.
- [ ] Capture VDB namespace variants.
- [ ] Capture VDB L2 variants.
- [ ] Capture VDB L3 variants.
- [ ] Capture Management default/runtime screen.
- [ ] Capture admin Management Users screen.
- [ ] Capture non-admin Management without Users node.
- [ ] Capture forbidden direct User Management route.
- [ ] Capture Settings Appearance tab.
- [ ] Capture modal focus-return behavior evidence or test output.
- [ ] Final QA compares screenshots to relevant specs.
- [ ] Final QA writes gate decision.

## Contractor review matrix

| Slice | Builder contractor | Test contractor | Review contractor | Required independent review focus |
|---|---|---|---|---|
| Command registry | command-runtime | policy-tests | policy-review | Invalid command IDs cannot render/dispatch. |
| User menu decoupling | shell-menu | product-shell-tests | shell-boundary-review | Generic shell has no LeumitDB IDs. |
| User Management visibility/route | user-admin | route-tests | qa-user-flow-review | Admin/non-admin/route behavior and no freeze. |
| OverlayHost stack | shell-overlay | overlay-tests | a11y-dialog-review | Focus, Escape/backdrop, stack, background blocking. |
| OperationDialog | shell-overlay | operation-tests | qa-operation-review | Running blocked-close and terminal close. |
| Table model/host | table-host | table-tests | accessibility-review | Keyboard, value paths, context menu, secondary selection. |
| Surface variants | shell-editor | variant-tests | ux-review | Exact variant labels and state transitions. |
| Runtime propagation | runtime-product | command-predicate-tests | product-review | Connect/disconnect state consistency. |
| Settings | settings-primitives | settings-tests | ux-a11y-review | Selectors, primitives, persistence, focus. |
| CSS/cards | style-cleanup | policy-style-tests | visual-review | No card workbench drift, no selector duplication. |
| Semgrep cleanup | contribution-cleanup | semgrep-tests | architecture-review | Contributions are declarative, no direct UI. |

---

## Contractor Lead B execution checkpoint — 2026-05-21 21:05 IDT

Scope: App command registry, login/auth surface, `leumitWorkbenchModel.tsx` command construction/user-management integration, and `frontend/src/clients/leumitdb/contributions/user-admin/**` in `implementations/leumitdb`.

### Baseline evidence

- [x] Ran targeted semgrep against Contractor B write set before remediation.
- [x] Baseline blockers in B scope: **101**.
  - `leumitdb.no-shell-control-primitives-in-client-ui`: 3
  - `leumitdb.no-client-fallback-command-handler`: 1
  - `leumitdb.no-missing-capability-placeholders`: 11
  - `leumitdb.no-inline-workbench-command-construction`: 24
  - `leumitdb.no-generic-surface-command-forwarding`: 2
  - `leumitdb.no-react-import-in-contributions`: 1
  - `leumitdb.no-component-exports-in-contributions`: 1
  - `leumitdb.no-react-state-in-contributions`: 16
  - `leumitdb.no-jsx-in-contributions`: 42

### Remediation completed

- [x] Moved login UI rendering to shell-owned generic auth host.
- [x] Removed product-client direct shell primitive imports from `LoginScreen.tsx`.
- [x] Moved user-management UI rendering/state/dialog/table controls to shell-owned generic user-management host.
- [x] Converted `frontend/src/clients/leumitdb/contributions/user-admin/**` to declarative/model-only exports.
- [x] Replaced inline `toWorkbenchCommand({ ... })` construction with registered descriptor helper/factory flow.
- [x] Removed generic `toDescriptorFromSurfaceCommand` forwarding.
- [x] Replaced missing-capability/fallback live UI strings in Contractor B scope with registered, explicit command descriptors or hidden unavailable activities.
- [x] Preserved admin-only `management.users` visibility.
- [x] Preserved no Settings tab behavior.
- [x] Hid/remediated Function Packs placeholder activity until backed by a real implementation packet.
- [x] Removed user-management JSX/hooks/component exports from client contribution folder.
- [x] Cleaned remaining semgrep blockers discovered by full frontend scan after the B-scope pass.

### Post-remediation verification

- [x] Targeted B-scope semgrep after remediation: **0 findings**.
- [x] Full frontend semgrep after cleanup: **0 findings**.
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck` — passed.
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend test` — passed, 18 files / 86 tests.
- [x] `cd implementations/leumitdb && pnpm run lint:frontend` — passed.
- [x] `cd implementations/leumitdb && pnpm run check:shell-policy` — passed, 695 files scanned.
- [x] `cd implementations/leumitdb && pnpm run test:policy` — passed, 15 tests.
- [x] `cd implementations/leumitdb && pnpm run lint` — passed, including dependency-cruiser and semgrep.
- [x] `cd implementations/leumitdb && pnpm run check` — passed, including frontend gates and backend Maven tests.
- [x] Vault root package gate checked: no root `package.json`; root `npm run lint/typecheck/test` not applicable.

### Remaining blockers in Contractor B scope

- [x] **None.** Contractor B targeted semgrep findings are zero.
- [x] **No known live UI fallback unknown-command handler remains in this scope.** Registered commands without executable handlers now fail closed instead of rendering a fallback placeholder.
- [x] **No known user-management contribution UI remains.** Contribution folder is model/declarative only.

### Handoff notes

- Function Packs remains hidden rather than presented as a missing-capability placeholder. Re-enable only when a real implementation packet supplies concrete model, commands, surface spec, tests, and shell-policy exceptions if needed.
- Metadata/VDB unsupported surface actions now resolve through explicit disabled descriptors instead of generic forwarding. Future feature work should add registered command factories first, then wire executable handlers.
- Shell-owned `auth` and `user-management` hosts are intentionally generic and product-free; product code supplies only labels/model/actions.
- Any future user/admin/auth UI must extend the shell host contracts or a new shell-owned host, not contribution-level JSX/hooks/native controls.


---

## Meta-orchestrator final closeout — 2026-05-21 21:16 IDT

### Contractor execution chain

- [x] Contractor Lead A completed contribution-purity/surface-model cleanup with focused Semgrep, integration, and test subagent lanes.
- [x] Contractor Lead B completed command-runtime/auth/user-admin remediation with command registry, auth extraction, user-admin purity, and policy QA subagent lanes.
- [x] Contractor Lead C completed verification/story/report baseline with policy, Semgrep, and contracts audit lanes.
- [x] Meta-orchestrator integrated contractor outputs without broad reset/revert.

### Final mandatory gate checklist

- [x] `cd implementations/leumitdb && pnpm run test:policy`
- [x] `cd implementations/leumitdb && pnpm run check:shell-policy`
- [x] `cd implementations/leumitdb && pnpm run semgrep:validate`
- [x] `cd implementations/leumitdb && pnpm run semgrep:test`
- [x] `cd implementations/leumitdb && pnpm run check:semgrep`
- [x] `cd implementations/leumitdb && pnpm run lint`
- [x] `cd implementations/leumitdb && pnpm run check:architecture`
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck`
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend test`
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend build`
- [x] `cd implementations/leumitdb && pnpm run contracts:check`
- [x] `cd implementations/leumitdb && pnpm run check:dev-env`
- [x] `cd implementations/leumitdb && pnpm run check:backend`
- [x] `cd implementations/leumitdb && pnpm run check:frontend`
- [x] `cd implementations/leumitdb && pnpm run check`
- [x] Root package check: no root `package.json`; root `npm run lint/typecheck/test` N/A.
- [x] Optional `cd implementations/leumitdb && pnpm run check:e2e` recorded as **not run**; no Playwright/E2E signoff is claimed.

### Final evidence summary

- [x] Semgrep live findings: **0** (18 rules, 65 frontend targets scanned).
- [x] Shell policy: **0 findings** (695 files scanned).
- [x] dependency-cruiser: **0 dependency violations** (88 modules / 122 dependencies).
- [x] Vitest frontend: **18 files / 86 tests passed**.
- [x] Maven backend: **77 tests passed**.
- [x] Aggregate `pnpm run check`: **passed**.

### Persisted closeout records

- [x] `implementations/leumitdb/ApplicationShell/docs/stories/2026-05-21-ux-visual-spec-repair-completion-story.md`
- [x] `implementations/leumitdb/docs/reports/2026-05-21-ux-visual-spec-repair-verification-report.md`
- [x] `implementations/leumitdb/docs/reports/2026-05-21-contractor-a-contribution-purity-surface-model-cleanup.md`

### Scope honesty guard

- [x] Historical baseline failure telemetry is preserved rather than erased.
- [x] Mandatory static/component/backend gates are complete.
- [x] Browser visual-regression/Playwright screenshots are not represented as complete because that optional gate was not run in this closure.
