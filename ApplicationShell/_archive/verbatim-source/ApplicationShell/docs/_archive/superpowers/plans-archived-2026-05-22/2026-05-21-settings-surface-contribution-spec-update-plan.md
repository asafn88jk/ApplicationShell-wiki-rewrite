# Settings Surface Contribution Spec Update Plan — 2026-05-21

Status: spec-only update completed; corrected by user-management ownership amendment on 2026-05-21. Implementation intentionally untouched.

## Goal

Amend SemanticShell specs so Settings becomes a shell-owned tabbed surface with declarative client/product tab contributions, shadcn/Radix-backed Tabs wrappers, non-blocking overlay behavior, and explicit visual/behavioral acceptance criteria.

## Scope

- Spec and documentation only.
- No implementation repo code edits.
- No generated runtime files.
- No Playwright/e2e execution in this spec pass.

## Required outcomes

- [x] Define Settings contribution model.
- [x] Replace modal-only Settings spec with tabbed Settings surface behavior.
- [x] Add shadcn Tabs curated resource and shell wrapper requirements.
- [x] Add primitive rules for Tabs and closed Dialog non-blocking behavior.
- [x] Add OverlayHost rules that forbid invisible pointer-blocking overlays.
- [x] Reconcile Management/User Management placement, default selection, Panel, and SecondarySideBar requirements.
- [x] Preserve Settings as preferences/configuration, not user/admin CRUD.

## Implementation packet prerequisites for a future code pass

- [ ] Add shell `Tabs` primitive wrapper backed by shadcn/Radix Tabs.
- [ ] Refactor Settings to `OverlayHost -> SettingsSurface -> Tabs`.
- [ ] Add `SettingsRegistry` and product contribution adapters.
- [ ] Fix Dialog primitive so `open=false` renders no pointer-blocking overlay.
- [ ] Ensure all modal overlays are owned by OverlayHost stack descriptors.
- [ ] Add tests for focus trap, focus return, inactive closed dialog hit testing, Settings tab keyboard navigation, and client tab registration.
- [ ] Add policy tests blocking product raw settings UI and unapproved user/admin CRUD tabs.

## Files updated

- `ApplicationShell/SemanticShell/03-architecture/settings-contribution-model.md`
- `ApplicationShell/SemanticShell/03-architecture/workbench-contribution-model.md`
- `ApplicationShell/SemanticShell/05-frontend/settings-modal.md`
- `ApplicationShell/SemanticShell/05-frontend/components/activity-bar.md`
- `ApplicationShell/SemanticShell/05-frontend/shell-frame.md`
- `ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md`
- `ApplicationShell/SemanticShell/05-frontend/ui-primitives.md`
- `ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md`
- `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs.md`
- `ApplicationShell/SemanticShell/05-frontend/resources/README.md`
- `ApplicationShell/LeumitDB/05-frontend/management-screens.md`
- `ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout.md`
- `ApplicationShell/LeumitDB/05-frontend/user-management-contribution.md`

## Correction amendment — first-class Shell User Management

User correction accepted:

- [x] User Management is not a LeumitDB contribution.
- [x] User Management is a first-class SemanticShell component with backend machinery.
- [x] User Management opens from admin-only TopBar user icon.
- [x] Users tab uses shadcn/TanStack-style DataTable and DropdownMenu row context actions.
- [x] User Management uses the same OverlayHost/modal infrastructure as Settings.
- [x] Future product-specific access matrices are contributed as User Management tabs, not Settings tabs.

Additional files created/updated for this correction:

- `ApplicationShell/SemanticShell/03-architecture/user-management-model.md`
- `ApplicationShell/SemanticShell/04-contracts/user-management-contract.md`
- `ApplicationShell/SemanticShell/05-frontend/user-management-surface.md`
- `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table.md`
- `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu.md`
- `ApplicationShell/SemanticShell/05-frontend/components/top-bar.md`
- `ApplicationShell/LeumitDB/05-frontend/current-activity-model.md`


## Reconciliation amendment — stale LeumitDB ownership references purged

After the first-class Shell User Management correction, the following additional contradictions were reconciled:

- [x] `management.activity` no longer declares `userManagement.list`.
- [x] Management no longer contains Administration/Users or `/management/users` authority.
- [x] LeumitDB login/user-management frontend note is marked as historical/support-only for base user management.
- [x] LeumitDB users contract pack is marked host-adapter/legacy for shell user persistence and session identity.
- [x] LeumitDB backend user-management spec is marked host adapter/persistence bridge; shell user-management contract owns base admin CRUD semantics.
- [x] Backend command-handler spec delegates base user CRUD command semantics to the SemanticShell user-management contract.
- [x] Frontend support docs now point rendered shell user-management UI to SemanticShell specs.
- [x] UI component validator baseline gaps for CodeMirror and Graph Surface Host were closed with complete binding sections and generated-file manifests.

Additional files reconciled:

- `ApplicationShell/LeumitDB/04-contracts/users.md`
- `ApplicationShell/LeumitDB/04-contracts/users/spec.md`
- `ApplicationShell/LeumitDB/04-contracts/users/requirements.md`
- `ApplicationShell/LeumitDB/05-frontend/product-shell-configuration.md`
- `ApplicationShell/LeumitDB/05-frontend/login-and-user-management.md`
- `ApplicationShell/LeumitDB/05-frontend/frontend-root.md`
- `ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md`
- `ApplicationShell/LeumitDB/05-frontend/theme-usage.md`
- `ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md`
- `ApplicationShell/LeumitDB/06-backend/backend-root.md`
- `ApplicationShell/LeumitDB/06-backend/user-management/spec.md`
- `ApplicationShell/LeumitDB/06-backend/command-handlers/spec.md`
- `ApplicationShell/LeumitDB/06-backend/README.md`
- `ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md`
- `ApplicationShell/SemanticShell/05-frontend/graph-surface-host.md`

## Verification performed

- [x] `git diff --check`
- [x] `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell --max-errors 120`
- [x] `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/resources --max-errors 120`
- [x] Grep check for stale active `Administration -> Users`, `userManagement.list`, `/management/users`, and LeumitDB-owned admin-user-management authority strings.
