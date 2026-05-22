# Multi-Agent Plan: Connection Profile Shell-Owned Surface + Lint Hardening

**Repo:** `implementations/leumitdb`
**Created:** 2026-05-21 16:27 IDT
**Status:** Completed — executed and verified 2026-05-21 16:45 IDT
**Trigger:** Connections profile UI diverged from the explicit wireframe while mandatory gates still passed.

## 1. Problem statement

The current gates allow LeumitDB product code to hand-compose editor form layout with shell primitives and product CSS. That let these architecture violations pass lint:

- `ConnectionsRootEditor` owns a root/create form layout.
- `ConnectionProfileEditor` owns selected-profile form layout.
- `.activityFormGrid--connection` and `.connectionProfileForm*` encode profile form geometry in product/global CSS.
- Runtime app can show root `Connections` create screen even when profiles exist because shell selection does not reconcile after async tree/default-node changes.
- Connections panel leaks Virtual Database tabs.

This is unacceptable because layout management is shell responsibility. Product code must declare surfaces, fields, commands, and adapters; shell hosts render layout.

## 2. Required outcome

Implementing this plan must produce all of the following:

- [x] A blocking lint/policy gate that fails product-owned editor layout in LeumitDB app/contribution code.
- [x] Shell selection lifecycle reconciles stale defaults after async tree/default-node changes.
- [x] `form-details` shell host can render fieldsets, field rows, inline help/actions, and facts needed by the connection profile wireframe.
- [x] Connections selected profile editor is rendered through `EditorSurfaceHost` / `FormDetailsSurfaceHost`, not hand-laid-out product JSX.
- [x] Connections activity defaults to the first profile node when profiles exist.
- [x] Explorer shape matches `Connections -> Connection profiles -> profile-name *`.
- [x] Toolbar labels match the wireframe: `Save`, `Test`, `Connect`, `Disconnect`, `Delete`.
- [x] Default schema remains optional.
- [x] Effective JDBC URL is visible without clipping and follows the same rule as backend runtime URL.
- [x] Connections panel shows connection-scoped tabs only.
- [x] Mandatory gates pass after remediation.

## 3. Multi-agent roles and work packets

| Agent | Role | Responsibility | Write scope | Acceptance evidence |
|---|---|---|---|---|
| Architect agent | Boundary/design owner | Define shell-owned layout boundary, selection lifecycle, product declaration boundary. | This plan and architecture notes only. | Plan records shell vs product responsibilities and file manifest. |
| QA agent | Gate owner | Convert failure into hard lint and tests. | `tools/policy-check/**`, `package.json` only if scripts change. | Policy fixture fails before implementation and passes after; actual repo blocks future regressions. |
| Shell agent | Shell platform implementer | Selection reconciliation and `form-details` layout capability. | `frontend/src/shell/workbench/**`, `frontend/src/shell/editor-surfaces/**`. | Shell unit tests cover async default selection and declarative form layout. |
| Product agent | LeumitDB adapter implementer | Connections contribution/app migration to declarative shell surfaces and scoped panel tabs. | `frontend/src/clients/leumitdb/**`, `frontend/src/App.test.tsx`, `frontend/src/styles.css` cleanup. | Product tests render wireframe controls through shell host; no VDB tabs in Connections. |
| Backend diagnostics agent | Runtime verification owner | Verify optional schema/effective URL/backend diagnostics remain consistent. | Existing IBM i runtime/profile tests only if needed. | Backend tests for blank schema URL and effective URL diagnostics pass. |

## 4. Execution waves

### Wave 0 — RED evidence

- [x] Add policy-check tests that fail on:
  - product `className="connectionProfileForm"` / `activityFormGrid--connection` in `frontend/src/clients/leumitdb/**`;
  - product app code rendering `Input`, `Checkbox`, `Toolbar`, or `Button` for a `ConnectionProfileEditor`/`ConnectionsRootEditor` instead of using `EditorSurfaceHost`.
- [x] Add shell/product render tests that currently fail because runtime Connections selects root/create or hand layout.
- [x] Record RED command outputs in this plan.

### Wave 1 — Shell platform correction

- [x] Update `WorkbenchActivity.defaultNodeId` reconciliation in `SemanticWorkbench`.
- [x] Preserve explicit user selection when still valid.
- [x] Replace stale selected node when the previous node disappears or when previous default was an unloaded placeholder/root and a new default appears.
- [x] Extend `FormSurfaceModel` with optional declarative layout/facts metadata.
- [x] Render fieldsets/rows/facts in `FormDetailsSurfaceHost` using shell CSS.
- [x] Add shell tests.

### Wave 2 — Product migration

- [x] Change Connections tree to a root folder `Connection profiles` with profile children.
- [x] Set default node to first profile when present, otherwise root/folder empty state.
- [x] Register connection profile surface definitions with shell registry.
- [x] Route editor commands/change events from `EditorSurfaceHost` to existing command handlers/draft state.
- [x] Delete hand-laid-out selected profile JSX.
- [x] Replace root create screen with a shell-hosted empty/create state or make it unreachable by default when profiles exist.
- [x] Scope panel tabs by active activity/selection so VDB tabs do not appear in Connections.

### Wave 3 — Lint hardening

- [x] Add policy rule `LAYOUT-002`: product-owned editor surface layout classes are forbidden in `frontend/src/clients/leumitdb/**`.
- [x] Add policy rule `LAYOUT-003`: LeumitDB product app/contribution code cannot compose connection profile editor forms directly with shell primitives; connection profile UI must be declared and rendered by shell surface host.
- [x] Rule output must include file, line, rule id, severity, and actionable message.
- [x] Add policy tests and keep exception policy strict.

### Wave 4 — Verification

- [x] `pnpm run test:policy`
- [x] `pnpm run check:shell-policy`
- [x] `pnpm run check:architecture`
- [x] targeted frontend tests for Connections/ProductShell/App
- [x] `pnpm run lint`
- [x] `pnpm run typecheck`
- [x] `pnpm run test`
- [x] `pnpm run contracts:check`
- [x] `mvn -f backend/pom.xml test`
- [x] `pnpm run check`

## 5. File manifest

### Plan/report

- `docs/implementation-plans/connection-profile-shell-surface-lint-repair-2026-05-21.md`

### Lint/policy

- `tools/policy-check/checker.mjs`
- `tools/policy-check/policy-check.test.mjs`

### Shell platform

- `frontend/src/shell/workbench/SemanticWorkbench.tsx`
- `frontend/src/shell/workbench/SemanticWorkbench.test.tsx`
- `frontend/src/shell/editor-surfaces/types.ts`
- `frontend/src/shell/editor-surfaces/FormDetailsSurfaceHost.tsx`
- `frontend/src/shell/editor-surfaces/styles.css`
- `frontend/src/shell/editor-surfaces/editor-surfaces.test.tsx`

### LeumitDB product adapter

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
- `frontend/src/clients/leumitdb/contributions/connections/connectionsContribution.test.tsx`
- `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
- `frontend/src/clients/leumitdb/app/ProductShell.test.tsx`
- `frontend/src/App.test.tsx`
- `frontend/src/styles.css`

### Backend/runtime verification, if touched

- `backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcUrlBuilder.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/Jt400RuntimeConnectionTester.java`
- `backend/src/test/java/com/leumitdb/ibmi/runtime/Jt400RuntimeConnectionTesterTest.java`
- `backend/src/test/java/com/leumitdb/ibmi/runtime/RuntimeConnectionApiTest.java`

## 6. Dependency analysis

- Shell model/type changes must precede product declarative migration.
- Product migration must precede final policy pass because current product code intentionally violates the new rules.
- Panel scoping can be implemented independently, but final product tests verify it together with Connections activity.
- Backend effective URL rules must remain aligned with frontend `buildEffectiveJdbcUrl`; any URL change requires both frontend contribution tests and backend runtime tests.
- Policy checker must not whitelist current file names; it must encode the architectural boundary generically enough to block recurrence.

## 7. Acceptance criteria

- [x] No product-owned connection profile form layout class remains in `frontend/src/clients/leumitdb/**` or global CSS.
- [x] No hand-composed `ConnectionProfileEditor` form exists in product app code.
- [x] Connections selected profile editor is produced by shell `FormDetailsSurfaceHost` through `EditorSurfaceHost`.
- [x] Runtime tests prove the visible profile screen has the wireframe controls and toolbar.
- [x] Policy tests prove future violations are blocked.
- [x] Full mandatory verification passes.

## 8. Verification log

### RED evidence captured before implementation

- `pnpm run test:policy` failed on the new policy fixtures because `LAYOUT-002` / `LAYOUT-003` did not exist yet.
- `pnpm --filter @leumitdb/frontend test -- SemanticWorkbench.test.tsx editor-surfaces.test.tsx ProductShell.test.tsx` failed on the new expectations for async default selection reconciliation, shell-owned declarative form layout, and Connections default profile/panel scoping.

### Execution evidence

- Product-owned connection editor layout CSS was removed from app/global CSS.
- `ConnectionsRootEditor` and `ConnectionProfileEditor` now mount shell `EditorSurfaceHost` definitions only; they do not render form controls, fieldsets, or product layout classes directly.
- Shell `FormDetailsSurfaceHost` owns fieldsets, rows, controls, inline field actions, validation messages, facts, hints, and responsive layout.
- Connections contribution declares form fields/sections/facts/commands, including optional default schema and visible effective JDBC URL.
- Semantic workbench selection stores default/user selection source and reconciles stale async defaults.
- Connections activity owns connection-scoped panel tabs; Virtual Database tabs no longer leak into Connections.

### Final gates

| Command | Result | Evidence |
|---|---:|---|
| `pnpm run test:policy` | PASS | 9 policy tests passed. |
| `pnpm run check:shell-policy` | PASS | 682 files scanned; shell policy passed. |
| `pnpm run check:architecture` | PASS | dependency-cruiser found no violations across 84 modules / 119 dependencies. |
| `pnpm run typecheck` | PASS | TypeScript completed with no errors. |
| `pnpm run lint` | PASS | Frontend lint, shell policy, and architecture checks passed. |
| `pnpm run test` | PASS | 18 frontend test files / 75 tests passed. |
| `pnpm run contracts:check` | PASS | generated frontend contracts are up to date. |
| `pnpm --filter @leumitdb/frontend build` | PASS | Vite production build completed; only existing large-chunk warning emitted. |
| `mvn -f backend/pom.xml test` | PASS | 77 backend tests passed, 0 failures/errors. |
| `pnpm run check` | PASS | contracts, dev-env, frontend typecheck/lint/test/build, backend Maven tests all passed. |

### Residual policy note

The named product wrapper functions may still exist, but only as shell surface mounts/adapters. The blocking policy does not forbid a product adapter function name; it forbids direct product-owned form layout, forbidden connection form CSS classes, and direct composition of shell primitives inside those connection editor wrappers.
