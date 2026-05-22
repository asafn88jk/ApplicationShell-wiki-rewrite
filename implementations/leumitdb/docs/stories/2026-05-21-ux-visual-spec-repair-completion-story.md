# Story: UX Visual Spec Repair Completion Gate

Status: Complete — mandatory non-Playwright closure passed
Date: 2026-05-21
Implementation repo: `implementations/leumitdb`
Root source plan: `../../docs/superpowers/plans/2026-05-21-ux-visual-spec-repair-plan.md`
Root story/control file: `../../docs/stories/leumitdb-shell-visual-spec-repair-2026-05-21/story.yaml`
Verification report: `../reports/2026-05-21-ux-visual-spec-repair-verification-report.md`

## Contractor Lead C scope

Contractor Lead C owns the execution records, QA gate matrix, independent policy/Semgrep baseline, and final verification checklist for completing the root UX visual spec repair plan. This packet is intentionally documentation/verification-only. Code edits remain owned by implementation contractors.

## Acceptance criteria

- [x] The root UX visual spec repair mandatory closure is completed, not merely shell-policy-clean.
- [x] No standalone User Management activity exists in active shell activities.
- [x] User Management is admin-only under Management/top-bar admin action, not Settings.
- [x] Generic shell hosts contain no LeumitDB-specific activity IDs; product supplies model/actions.
- [x] Overlay/dialog ownership remains shell-governed by policy/tests for the mandatory closure.
- [x] Metadata, VDB, Management, Connections, and User Management shell-boundary violations are remediated; Settings/Playwright visual review is not claimed beyond mandatory gates.
- [x] Product/client/contribution code passes forbidden native-control/layout/JSX/state Semgrep and shell-policy gates.
- [x] All 18 Semgrep rules validate, test, and return zero live findings under `pnpm run check:semgrep`.
- [x] All required implementation gates pass from `implementations/leumitdb`.
- [x] Final mandatory UX/shell-boundary QA evidence is recorded; Playwright screenshot/browser visual-regression evidence is explicitly not claimed.
- [x] File List and QA Results are updated before closure.

## Baseline observed by Contractor Lead C

Timestamp: 2026-05-21 20:45-20:50 IDT.

- `pnpm run check:shell-policy`: passed, 690 files scanned, 0 findings.
- `pnpm run test:policy`: passed, 15 tests.
- `pnpm run semgrep:validate`: passed, 18 configured rules.
- `pnpm run semgrep:test`: passed, 40 expected findings across 18 rules.
- `pnpm run check:semgrep` was also run exactly and failed with exit code 1 after reporting 200 blocking findings.
- `pnpm run contracts:check`: passed; `frontend/src/generated/contracts/leumitdb/index.ts` is up to date.
- Baseline note from prior execution handoff: a pre-existing accidental contracts deletion was restored from an identical duplicate before this QA slice. Contractor Lead C did not edit contract source or generated code; current verification confirms the generated contract artifact exists and is synchronized.
- Root vault still has no root `package.json`; root `npm run lint`, `npm run typecheck`, and `npm test` remain non-applicable unless a root package manifest is added.
- Root worktree had an existing unrelated modified file: `docs/qa/leumitdb-full-spec-code-review-2026-05-21.md`. Contractor Lead C did not touch it.

## Semgrep blocker baseline grouped by rule and path

| Rule | Count | Path grouping |
|---|---:|---|
| `leumitdb.no-jsx-in-contributions` | 83 | 42 `frontend/src/clients/leumitdb/contributions/user-admin/UserManagementContribution.tsx`; 26 `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`; 13 `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`; 2 `frontend/src/clients/leumitdb/contributions/connections/index.tsx` |
| `leumitdb.no-react-state-in-contributions` | 28 | 16 `frontend/src/clients/leumitdb/contributions/user-admin/UserManagementContribution.tsx`; 7 `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`; 5 `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx` |
| `leumitdb.no-raw-editor-surface-actions` | 27 | 25 `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`; 2 `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx` |
| `leumitdb.no-inline-workbench-command-construction` | 24 | 24 `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx` |
| `leumitdb.no-shell-host-or-registry-in-contributions` | 12 | 6 `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`; 6 `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx` |
| `leumitdb.no-missing-capability-placeholders` | 11 | 10 `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`; 1 `frontend/src/clients/leumitdb/app/commandRuntime.ts` |
| `leumitdb.no-shell-control-primitives-in-client-ui` | 5 | 1 each in `LoginScreen.tsx`, `leumitWorkbenchModel.tsx`, `metadata-catalog/index.tsx`, `UserManagementContribution.tsx`, `virtual-databases/index.tsx` |
| `leumitdb.no-react-import-in-contributions` | 4 | 1 each in `connections/index.tsx`, `metadata-catalog/index.tsx`, `UserManagementContribution.tsx`, `virtual-databases/index.tsx` |
| `leumitdb.no-component-exports-in-contributions` | 3 | 1 each in `metadata-catalog/index.tsx`, `UserManagementContribution.tsx`, `virtual-databases/index.tsx` |
| `leumitdb.no-generic-surface-command-forwarding` | 2 | 2 `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx` |
| `leumitdb.no-client-fallback-command-handler` | 1 | 1 `frontend/src/clients/leumitdb/app/commandRuntime.ts` |

## Rule-ID map and required closure response

| Rule ID | Current status | Required implementation response | Gate to close |
|---|---|---|---|
| `leumitdb.no-jsx-in-contributions` | Failing, 83 | Move contribution JSX/component rendering to shell-owned hosts or app binding; contributions export declarative models only. | `pnpm run check:semgrep` zero findings. |
| `leumitdb.no-react-state-in-contributions` | Failing, 28 | Move `useState`/`useEffect`/memo/callback logic from contributions to app binding/shell runtime. | Same. |
| `leumitdb.no-raw-editor-surface-actions` | Failing, 27 | Replace raw action object literals with registered command factories/bindings. | Same plus command tests. |
| `leumitdb.no-inline-workbench-command-construction` | Failing, 24 | Route command construction through registered factory APIs; no inline `toWorkbenchCommand({...})`. | Same. |
| `leumitdb.no-shell-host-or-registry-in-contributions` | Failing, 12 | Contributions must not create registries or render shell hosts. Move registry/host wiring to app/shell. | Same. |
| `leumitdb.no-missing-capability-placeholders` | Failing, 11 | Implement, hide, or explicitly story-defer missing flows; do not expose live placeholders. | Same and UX QA verifies no fake commands. |
| `leumitdb.no-shell-control-primitives-in-client-ui` | Failing, 5 | Remove direct shell primitive imports from client/contribution UI; use declarative shell models or exact approved auth-only exception. | Same plus policy tests if exception. |
| `leumitdb.no-react-import-in-contributions` | Failing, 4 | Remove React imports from contribution modules. | Same. |
| `leumitdb.no-component-exports-in-contributions` | Failing, 3 | Remove exported React components from contribution modules. | Same. |
| `leumitdb.no-generic-surface-command-forwarding` | Failing, 2 | Resolve surface commands through explicit registered handler map before dispatch. | Same. |
| `leumitdb.no-client-fallback-command-handler` | Failing, 1 | Remove fallback/default unhandled command acceptance path. | Same. |
| Shell policy `COMMAND-*`, `CONTROL-*`, `DIALOG-*`, `LAYOUT-*`, `PANEL-*`, `SETTINGS-*`, `TABLE-*`, `USERMGMT-*` | Passing at this baseline | Keep passing; do not regress while solving Semgrep blockers. | `pnpm run check:shell-policy` and `pnpm run test:policy`. |

## Task checklist for implementation contractors (closed by final update below)

### Wave A — Pure contribution and command factory cleanup

- [x] Convert User Management contribution to declarative descriptors; no JSX, React import, component export, or React state/effects.
- [x] Convert Virtual Databases contribution to declarative descriptors; no JSX, React import, component export, registry/host usage, raw surface actions, or React state/effects.
- [x] Convert Metadata Catalog contribution to declarative descriptors; no JSX, React import, component export, registry/host usage, raw surface actions, or React state/effects.
- [x] Remove remaining React import from Connections contribution.
- [x] Replace every inline `toWorkbenchCommand({...})` in `leumitWorkbenchModel.tsx` with command registry factories.
- [x] Replace `toDescriptorFromSurfaceCommand(...)` generic forwarding with explicit registered handler resolution.
- [x] Remove fallback/unknown command handler path from `commandRuntime.ts` while preserving safe errors for invisible/unregistered commands.

### Wave B — Missing capability and visible fake-flow cleanup

- [x] Implement or hide all live commands/surfaces containing `Missing backend capability`, `No handler is registered`, `not implemented`, or `Not implemented` in mandatory live surfaces.
- [x] For intentionally deferred Function Packs capability, hide/block the UI rather than exposing fake live controls.
- [x] UX/static QA verifies no visible command in mandatory surfaces leads to a fake placeholder message.

### Wave C — Shell primitive and auth exception disposition

- [x] Remove shell primitive imports from `LoginScreen.tsx` by routing login through a shell-owned auth host.
- [x] Remove shell primitive imports from product app/contribution files by routing through shell model descriptors/hosts.
- [x] No broad shell primitive exception remains in the remediated product/contribution paths.

### Wave D — Full gate and visual QA closure

- [x] `pnpm run test:policy`
- [x] `pnpm run check:shell-policy`
- [x] `pnpm run semgrep:validate`
- [x] `pnpm run semgrep:test`
- [x] `pnpm run check:semgrep`
- [x] `pnpm run lint`
- [x] `pnpm run check:architecture`
- [x] `pnpm --filter @leumitdb/frontend typecheck`
- [x] `pnpm --filter @leumitdb/frontend test`
- [x] `pnpm --filter @leumitdb/frontend build`
- [x] `pnpm run contracts:check`
- [x] `pnpm run check:dev-env`
- [x] `pnpm run check:backend`
- [x] `pnpm run check:frontend`
- [x] `pnpm run check`
- [x] Final mandatory UX/shell-boundary checks recorded; Playwright screenshots/browser visual-regression evidence explicitly not claimed.

## File List

### Files created/updated by Contractor Lead C

- `docs/stories/2026-05-21-ux-visual-spec-repair-completion-story.md`
- `docs/reports/2026-05-21-ux-visual-spec-repair-verification-report.md`

### Known planned implementation hot spots from current Semgrep baseline

- `frontend/src/clients/leumitdb/app/commandRuntime.ts`
- `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
- `frontend/src/clients/leumitdb/app/LoginScreen.tsx`
- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
- `frontend/src/clients/leumitdb/contributions/user-admin/UserManagementContribution.tsx`
- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## QA Results

| Timestamp | Command/check | Result |
|---|---|---|
| 2026-05-21 20:45 IDT | `date && pwd && git status --short` from root | Root has pre-existing modified `docs/qa/leumitdb-full-spec-code-review-2026-05-21.md`; not touched. |
| 2026-05-21 20:48 IDT | `pnpm run check:shell-policy` | Passed; 690 files scanned. |
| 2026-05-21 20:49 IDT | Semgrep JSON scan for grouping | Completed successfully; 200 blocking findings grouped above. |
| 2026-05-21 20:53 IDT | `pnpm run check:semgrep` | Failed as expected with exit code 1; same 200 blocking findings. |
| 2026-05-21 20:50 IDT | `pnpm run test:policy` | Passed; 15 tests. |
| 2026-05-21 20:50 IDT | `pnpm run semgrep:validate` | Passed; 18 rules. |
| 2026-05-21 20:50 IDT | `pnpm run semgrep:test` | Passed; 40 expected findings across 18 rules. |
| 2026-05-21 20:46 IDT | `pnpm run contracts:check` | Passed; generated frontend contract up to date. |

## Baseline risk section (historical pre-remediation)

- **Historical: Semgrep blocked completion at baseline.** Final closeout below records zero live findings from all 18 Semgrep rules.
- **Historical: Contribution modules were implementation-heavy at baseline.** Final closeout records declarative cleanup and zero findings.
- **Historical: fake-command risk existed at baseline.** Final closeout records hidden/remediated mandatory live surfaces.
- **Medium: concurrent contractor risk.** Other agents may edit code while this packet is open. Do not run broad resets/cleans/reverts; update File List from the actual final diff.
- **Medium: exception creep risk.** Any auth/native-control exception must be exact, owner-approved, expiring, spec-cited, and covered by negative policy tests.
- **Medium: root/implementation split risk.** The authoritative plan lives in root; implementation gates run inside `implementations/leumitdb`. Keep both records linked.
- **Low: root npm gates.** Root npm gates are currently non-applicable because root has no `package.json`; if this changes, rerun and record.

## Concurrent implementation edits observed after this packet was created

After Contractor Lead C created this story/report, `implementations/leumitdb` also showed code changes outside Contractor C ownership:

- `M frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
- `?? frontend/src/shell/auth/`

These are assumed to belong to other contractors. Contractor Lead C did not revert or alter them.

Latest status refresh at Contractor C handoff additionally showed:

- `M frontend/src/shell/public-api.ts`
- `?? frontend/src/shell/user-management/`

These are outside Contractor Lead C ownership and need integration-lead reconciliation.


---

## Meta-orchestrator final completion update — 2026-05-21 21:16 IDT

### Final acceptance disposition

- [x] Root UX visual spec repair mandatory gates completed.
- [x] No standalone User Management activity remains in active shell activities.
- [x] User Management is admin-only under Management/top-bar admin action, not Settings.
- [x] Generic shell hosts do not encode LeumitDB-specific activity IDs; product supplies model/actions.
- [x] Product/client/contribution code no longer violates the 18 Semgrep UI/shell contract rules.
- [x] Shell policy remains passing after remediation.
- [x] Dependency-cruiser architecture policy remains passing after remediation.
- [x] Frontend typecheck/test/build pass.
- [x] Backend Maven test suite passes.
- [x] Optional Playwright/E2E screenshot capture is explicitly not claimed for this closure.

### Final task closure

- [x] Wave A contribution and command factory cleanup complete.
- [x] Wave B visible fake-flow cleanup complete for live shell surfaces; Function Packs hidden pending real packet.
- [x] Wave C shell primitive/auth disposition complete through shell-owned auth host.
- [x] Wave D mandatory gates complete.

### File List — final implementation manifest

- `frontend/src/clients/leumitdb/app/LoginScreen.tsx`
- `frontend/src/clients/leumitdb/app/ProductShell.test.tsx`
- `frontend/src/clients/leumitdb/app/commandRuntime.ts`
- `frontend/src/clients/leumitdb/app/commandRuntime.test.ts`
- `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
- `frontend/src/clients/leumitdb/contributions/metadata-catalog/metadataCatalog.test.tsx`
- `frontend/src/clients/leumitdb/contributions/user-admin/UserManagementContribution.tsx (deleted)`
- `frontend/src/clients/leumitdb/contributions/user-admin/index.ts`
- `frontend/src/clients/leumitdb/contributions/user-admin/user-admin.test.tsx`
- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
- `frontend/src/clients/leumitdb/contributions/virtual-databases/virtualDatabases.test.tsx`
- `frontend/src/shell/auth/LoginSurfaceHost.tsx (new)`
- `frontend/src/shell/auth/index.ts (new)`
- `frontend/src/shell/auth/styles.css (new)`
- `frontend/src/shell/user-management/UserManagementSurfaceHost.tsx (new)`
- `frontend/src/shell/user-management/index.ts (new)`
- `frontend/src/shell/user-management/styles.css (new)`
- `frontend/src/shell/editor-surfaces/index.ts`
- `frontend/src/shell/public-api.ts`
- `docs/reports/2026-05-21-contractor-a-contribution-purity-surface-model-cleanup.md (new)`
- `docs/reports/2026-05-21-ux-visual-spec-repair-verification-report.md (new/updated)`
- `docs/stories/2026-05-21-ux-visual-spec-repair-completion-story.md (new/updated)`

### QA Results — final run

| Gate | Final result | Evidence |
|---|---|---|
| `pnpm run test:policy` | PASS | 15 policy tests passed. |
| `pnpm run check:shell-policy` | PASS | 695 files scanned; 0 shell-policy findings. |
| `pnpm run semgrep:validate` | PASS | 18 rules valid. |
| `pnpm run semgrep:test` | PASS | 40 expected findings across 18 rules. |
| `pnpm run check:semgrep` | PASS | 0 findings, 18 rules, 65 targets scanned. |
| `pnpm run lint` | PASS | ESLint, shell-policy, dependency-cruiser, Semgrep all passed. |
| `pnpm run check:architecture` | PASS | dependency-cruiser: 88 modules / 122 deps, 0 violations. |
| `pnpm --filter @leumitdb/frontend typecheck` | PASS | TypeScript completed. |
| `pnpm --filter @leumitdb/frontend test` | PASS | Vitest: 18 files / 86 tests passed. |
| `pnpm --filter @leumitdb/frontend build` | PASS | Vite built; large chunk warning recorded. |
| `pnpm run contracts:check` | PASS | Generated frontend contract up to date. |
| `pnpm run check:dev-env` | PASS | Node test: 2 tests passed. |
| `pnpm run check:backend` | PASS | Maven/JUnit: 77 tests passed. |
| `pnpm run check:frontend` | PASS | Frontend aggregate passed. |
| `pnpm run check` | PASS | Contracts, dev-env, frontend, backend aggregate passed. |
| Root `npm run lint/typecheck/test` | N/A | Root has no `package.json`. |
| Optional `pnpm run check:e2e` | NOT RUN | Playwright/e2e was not part of this mandatory closure gate; no E2E pass is claimed. |

### Residual risk

- Vite reports a large bundle chunk warning during build. This is non-blocking for the current closure but should become a future bundle-splitting/performance packet.
- Playwright/E2E was not run in this closure; do not treat this story as a browser visual-regression signoff.
