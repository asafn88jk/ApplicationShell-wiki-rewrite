# Code Implementation Meta-Orchestrator Plan — 2026-05-21

Status: complete
Implementation repo: `implementations/leumitdb`
Spec repo: current vault root
Completion timestamp: 2026-05-21T23:53+03:00

## Mission

Implement the corrected Shell-owned User Management and Settings/User Management overlay contracts in the LeumitDB implementation repo without reintroducing product-owned user-admin UI or product-owned admin navigation.

## Scope

- Code changes occur in `implementations/leumitdb`.
- Specs/plans/evidence may be updated in the vault root.
- Use TDD where practical: tests first/alongside for user-management placement, route absence, TopBar affordance, OverlayHost behavior, API route ownership, and policy enforcement.
- Playwright/e2e remains out of this execution pass; component/unit/policy/lint/type/build/backend tests are the mandatory gates.

## Required product outcomes

- [x] User Management is opened from admin-only TopBar right-side Manage users icon.
- [x] User Management is rendered by shell/OverlayHost, not as a LeumitDB activity or ExplorerPane node.
- [x] Management activity has no Users node, no `userManagement.list`, no `/management/users` route behavior.
- [x] Users table uses shell table/data-table primitives and row context actions, not inline product row forms.
- [x] Reset password uses the shell modal/dialog path, not an inline table-cell form.
- [x] Create/reset/delete/update user actions call shell-owned `/api/semantic-shell/users` frontend API contract.
- [x] LeumitDB backend exposes semantic-shell aliases for login/session/admin user management while retaining legacy compatibility endpoints.
- [x] Policy gates prevent product-local user management UI or management activity navigation from returning.

## Contractor roles and findings

- [x] Contractor FE-A — frontend shell/workbench/overlay audit.
  - Finding: User Management had to be shell-owned from TopBar + OverlayHost; product-owned management activity and contribution package were invalid.
  - Implemented in `frontend/src/shell/workbench/*`, `frontend/src/shell/components/OverlayHost.tsx`, `frontend/src/shell/user-management/*`, and product binding in `frontend/src/clients/leumitdb/app/*`.
- [x] Contractor BE-B — backend/API ownership audit.
  - Finding: active frontend API must move to `/api/semantic-shell/*`; backend can provide aliases while retaining storage/service implementation.
  - Implemented semantic-shell CSRF/login/me/logout/users aliases and security matcher fixes.
- [x] Contractor QA-C — gate/policy audit.
  - Finding: old gates did not encode admin TopBar/overlay ownership strongly enough.
  - Implemented policy checker/test updates and ran full package gates.

## Execution checklist

- [x] Persist this plan.
- [x] Launch frontend contractor.
- [x] Launch backend contractor.
- [x] Launch QA/gates contractor.
- [x] Review contractor outputs.
- [x] Write/update tests for required behavior.
- [x] Implement frontend shell-owned user management.
- [x] Implement backend semantic-shell user/session aliases.
- [x] Remove product-owned user-management activity/route/code paths.
- [x] Harden policy gates against regression.
- [x] Run mandatory gates.
- [x] Persist completion report in this file.

## Implementation file manifest

### Shell workbench and overlay ownership

- `implementations/leumitdb/frontend/src/shell/workbench/types.ts`
  - Added `WorkbenchUserManagementConfig` and TopBar command source typing.
  - Dependency impact: consumed by `SemanticWorkbench`, `OverlayHost`, and product model binding.
- `implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.tsx`
  - Added admin-only right-side TopBar Manage users icon button (`data-testid="shell.userManagement.button"`).
  - Dependency impact: if TopBar command or auth semantics change, update shell tests and policy checker.
- `implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx`
  - Added user-management overlay rendering through shell dialog infrastructure (`data-testid="shell.userManagement.overlay"`).
  - Dependency impact: shared Escape/modal behavior with Settings overlay.
- `implementations/leumitdb/frontend/src/shell/workbench/index.ts`
  - Exported new config type.

### Shell user-management surface

- `implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
  - Converted user management to shell-hosted modal content with DataTable and row context actions.
  - Reset-password action now opens a dialog instead of writing inline controls into the table.
- `implementations/leumitdb/frontend/src/shell/user-management/model.ts`
  - Added shell command constants, admin guard, error mapping, and list model helper.
- `implementations/leumitdb/frontend/src/shell/user-management/index.ts`
  - Exported shell surface and model.

### Shell UI primitives

- `implementations/leumitdb/frontend/src/shell/ui/primitives.tsx`
  - Added `DataTable` and `DropdownMenu` primitives used by User Management.
- `implementations/leumitdb/frontend/src/shell/ui/styles.css`
  - Added shell-owned DataTable/DropdownMenu CSS.
- `implementations/leumitdb/frontend/src/shell/ui/index.ts`
  - Exported new primitives.

### LeumitDB product binding and removed invalid contribution

- `implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
  - Removed Management/User activity binding and current-user-menu Manage users navigation.
  - Wires shell `userManagement` config to the existing admin API adapter.
- `implementations/leumitdb/frontend/src/clients/leumitdb/app/ProductShell.tsx`
  - Passes `userManagement` into `SemanticWorkbench`.
- `implementations/leumitdb/frontend/src/clients/leumitdb/app/commandRuntime.ts`
  - Removed product-owned user-management command IDs.
- Removed `implementations/leumitdb/frontend/src/clients/leumitdb/contributions/user-admin/*`
  - Product-local user management contribution is no longer salvageable/valid.

### Frontend API paths

- `implementations/leumitdb/frontend/src/clients/leumitdb/api/http.ts`
  - CSRF endpoint now uses `/api/semantic-shell/csrf`.
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/auth.ts`
  - Login/me/logout now use `/api/semantic-shell/*`.
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/users.ts`
  - Admin user CRUD now uses `/api/semantic-shell/users`.

### Backend semantic-shell aliases

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/access/SelfUserController.java`
  - Adds `/api/semantic-shell` alias for CSRF/login/me/logout.
- `implementations/leumitdb/backend/src/main/java/com/leumitdb/access/AdminUserController.java`
  - Adds `/api/semantic-shell/users` alias for admin user management.
- `implementations/leumitdb/backend/src/main/java/com/leumitdb/access/SecurityConfig.java`
  - Uses explicit `AntPathRequestMatcher`/`OrRequestMatcher` coverage for `/api/leumitdb/**` and `/api/semantic-shell/**`, avoiding MVC matcher context failure in smoke tests.

### Regression tests and gates

- `implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.test.tsx`
  - Added admin TopBar button/open overlay and non-admin hidden checks.
- `implementations/leumitdb/frontend/src/clients/leumitdb/app/ProductShell.test.tsx`
  - Added product-level absence of Management activity and shell overlay behavior checks.
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/apiAdapters.test.ts`, `frontend/src/App.test.tsx`, `frontend/src/shell/*test.tsx`
  - Updated route expectations to semantic-shell endpoints.
- `implementations/leumitdb/backend/src/test/java/com/leumitdb/access/LoginSessionFlowTest.java`
  - Added semantic-shell session alias flow.
- `implementations/leumitdb/backend/src/test/java/com/leumitdb/access/AdminUserApiTest.java`
  - Added semantic-shell admin users alias coverage.
- `implementations/leumitdb/tools/policy-check/checker.mjs`
  - Added product-owned user-management placement and admin navigation regression checks.
- `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`
  - Added expected policy findings for invalid product user-management return paths.

## Verification evidence

All gates below completed successfully on 2026-05-21:

- [x] `pnpm --dir implementations/leumitdb run check`
  - Frontend contracts, env check, typecheck, lint, shell policy, dependency-cruiser, semgrep, tests, build.
  - Backend Maven test suite: 78 tests, 0 failures, 0 errors.
  - Note: Vite emitted only the existing chunk-size warning; build succeeded.
- [x] `pnpm --dir implementations/leumitdb --filter @leumitdb/frontend typecheck`
- [x] `pnpm --dir implementations/leumitdb --filter @leumitdb/frontend test -- --runInBand`
- [x] `pnpm --dir implementations/leumitdb run test:policy`
- [x] `pnpm --dir implementations/leumitdb run validate:shell-policy`
- [x] `pnpm --dir implementations/leumitdb run semgrep:validate`
- [x] `pnpm --dir implementations/leumitdb run semgrep:test`
- [x] `pnpm --dir implementations/leumitdb run check:semgrep`
- [x] `pnpm --dir implementations/leumitdb run check:architecture`
- [x] `pnpm --dir implementations/leumitdb run contracts:check`
- [x] `mvn -f implementations/leumitdb/backend/pom.xml -Dtest='com.leumitdb.access.AdminUserApiTest,com.leumitdb.access.LoginSessionFlowTest' test -q`
- [x] `mvn -f implementations/leumitdb/backend/pom.xml -Dtest=com.leumitdb.LeumitDbApplicationSmokeTest test -q`
- [x] `git -C implementations/leumitdb diff --check`

## Acceptance decision

Accepted for this pass. The implementation now matches the corrected architecture: Shell owns the user-management affordance, shell OverlayHost owns the modal surface, LeumitDB no longer exposes User Management as an activity, and policy/lint gates encode those boundaries.
