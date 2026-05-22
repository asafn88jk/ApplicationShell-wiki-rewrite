# Shell User Management Remediation Backlog Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Repair the SemanticShell-owned User Management overlay so it is usable, command-routed, policy-enforced, and protected from the regressions observed on 2026-05-22.

**Architecture:** User Management remains a first-class SemanticShell surface opened by the admin-only TopBar affordance and hosted by OverlayHost. The shell owns modal behavior, DataTable behavior, dropdown/popover portals, command execution, and lint/policy enforcement; LeumitDB supplies only the typed API adapter and current principal bridge. All command-looking UI must execute through a registered shell command runtime path, not local callbacks that merely carry `data-command-id`.

**Tech Stack:** React, TypeScript, Vite, Radix Dialog, shell UI primitives, shell DataTable/DropdownMenu wrappers, Vitest/Testing Library, custom `tools/policy-check`, Semgrep.

---

## Status and scope

Created: 2026-05-22 00:35 IDT
Current root repo branch: `master`
Current implementation repo branch: `main`
Primary implementation repo: `[[implementations/leumitdb]]`

This backlog is intentionally **not executed yet**. It records defects, root causes, policy gaps, and repair tasks for later implementation after more complaints are collected.

## User-reported defects captured

- [ ] Close, Refresh, and New user buttons appear broken in the User Management overlay.
- [ ] Table controls do not work and are unnecessary for the current minimal user list.
- [ ] Clicking Actions opens/clips into a scroll area instead of displaying a usable row action menu.
- [ ] User ID appears glued to username, e.g. `admin18c...`, instead of being hidden or styled as secondary metadata.
- [ ] Clicking outside the modal closes the modal.
- [ ] Commands/wiring are partly missing or implemented at the wrong layer.
- [ ] Need global prevention for fake command identity: controls with `commandId` / `data-command-id` but no registered command runtime execution.
- [ ] Need shell-generic configurable DataTable controls: row checkboxes, actions, toolbar controls, filters, column controls, pagination.
- [ ] Need lint/Semgrep/policy guards against nested dialog/modal/dropdown/popover regressions and overlay behavior drift.

## Normative decisions already confirmed

- [x] User Management is SemanticShell-owned.
- [x] User Management is opened from the admin-only TopBar affordance.
- [x] User Management is hosted by OverlayHost.
- [x] User Management is not a LeumitDB activity.
- [x] User Management is not a Management explorer node.
- [x] User Management is not a Settings tab.
- [x] LeumitDB may bridge typed API data but must not own base user CRUD UI.

Relevant specs:

- `[[ApplicationShell/SemanticShell/05-frontend/user-management-surface.md]]`
- `[[ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md]]`
- `[[ApplicationShell/SemanticShell/05-frontend/components/top-bar.md]]`
- `[[ApplicationShell/LeumitDB/05-frontend/user-management-contribution.md]]`
- `[[ApplicationShell/SemanticShell/06-backend/command-runtime/spec.md]]`
- `[[ApplicationShell/SemanticShell/05-frontend/frontend-shell/spec.md]]`

---

## Current root-cause summary

### RC-001 — User Management uses OverlayHost, but OverlayHost/Dialog lacks enforceable close policy

Observed: clicking outside closes the modal.

Current cause:

- `[[implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx]]` passes `onOpenChange={setIsUserManagementOpen}` directly to `Dialog`.
- `[[implementations/leumitdb/frontend/src/shell/ui/primitives.tsx]]` wraps Radix Dialog without a global outside-dismiss policy.
- There is no shell-level default that blocks backdrop/outside click for modal surfaces.

Required direction:

- Dialog close behavior must be modeled by shell close policy.
- Outside pointer dismiss should be blocked by default for shell modal surfaces.
- Escape/header close should be configurable and blocked during pending mutations.

### RC-002 — DropdownMenu is positioned inside table cell and clipped by scroll/overflow containers

Observed: clicking Actions opens a scroll/clipped region instead of a usable menu.

Current cause:

- `[[implementations/leumitdb/frontend/src/shell/ui/primitives.tsx]]` `DropdownMenu` renders menu content as an absolutely positioned child of `.ui-dropdownMenu`.
- User table lives inside dialog body/table frame with overflow behavior.
- No portal/floating layer is used for dropdowns/popovers.

Required direction:

- Shell DropdownMenu/Popover must render through a shell floating layer or portal owned by OverlayHost/shell UI.
- Row action menus must not be clipped by DataTable/table/dialog scroll containers.

### RC-003 — Username column renders raw `id` as subtext unconditionally

Observed: `admin` visually concatenates with UUID/hash-like text.

Current cause:

- `[[implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx]]` renders:
  - `strong` with `row.username`
  - `span` with `row.id`
- CSS rule `.userAdminTable td span` no longer applies because current component uses `DataTable` / `.ui-dataTable`, not `.userAdminTable`.
- There is no table column config deciding whether identifier subtext is hidden, secondary, copy-only, or visible.

Required direction:

- Username cell should render primary username only by default.
- User ID should be available through explicit row action, details, tooltip, or optional secondary text controlled by table config.
- Policy should detect raw identifier displayed in primary user label column without explicit config.

### RC-004 — DataTable features are hardcoded and not shell-configurable

Observed: filters/table controls are unnecessary and may feel dead.

Current cause:

- `UserManagementSurfaceHost` always renders Search, Status, Role controls.
- `DataTable` primitive has no feature model for toolbar controls, row selection, row actions, column visibility, pagination, sorting, or filtering.
- Current table state is ad hoc in `UserManagementSurfaceHost` rather than shell DataTable state.

Required direction:

- DataTable should accept a generic shell-level feature config.
- User Management should choose minimal controls based on config/spec; optional controls hidden unless enabled.

### RC-005 — Command-looking controls bypass command runtime

Observed: controls show command IDs but execute local callbacks or appear dead/brittle.

Current cause:

- `Button` accepts both `commandId` and arbitrary `onClick`.
- `DropdownMenu` items include `id` and local `onSelect` callback.
- `UserManagementSurfaceHost` calls local `handleCreateUser`, `handleToggleEnabled`, `handleToggleAdmin`, `handleResetPassword`, `confirmDeleteUser` directly.
- These local functions call typed APIs directly through `api`, not through an explicit shell command dispatcher/registry.
- Existing policy only checks that command-looking controls have `data-testid="shell.command.button"`; it does not prove runtime dispatch.

Required direction:

- Command-presenting controls must use registered command descriptors and a shell execution path.
- Local callbacks are allowed only as command registry handlers, not on rendered command controls.
- Policy/Semgrep/runtime tests must reject fake command identity.

### RC-006 — Nested dialogs create focus/dismissal risk

Observed: create/reset/delete dialogs live inside the User Management dialog.

Current cause:

- `UserManagementSurfaceHost` renders `Dialog` for create, reset, delete inside the outer User Management `Dialog` content.
- OverlayHost does not maintain a typed overlay stack for user-management subdialogs.
- No lint rule detects nested Dialog usage outside approved overlay stack.

Required direction:

- OverlayHost should own modal stack descriptors: `user-management`, `confirm`, `command-payload`, `error`.
- Create/reset/delete should be overlay descriptors, not nested Radix Dialogs inside the surface.
- Policy should reject nested `Dialog` in shell surface bodies unless explicitly stack-owned.

---

## File responsibility map

### Shell UI primitives

- `implementations/leumitdb/frontend/src/shell/ui/primitives.tsx`
  - Owns `Dialog`, `Button`, `DataTable`, `DropdownMenu`, and future table/floating primitives.
  - Must stop allowing fake command identity and clipped dropdowns.

- `implementations/leumitdb/frontend/src/shell/ui/styles.css`
  - Owns shell primitive visual layout.
  - Must style DataTable and floating menus without product-specific selectors.

### Overlay stack

- `implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx`
  - Owns opening, closing, close policy, focus return, modal stack, and floating layer host.

- `implementations/leumitdb/frontend/src/shell/components/OverlayHost.test.tsx` or `implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.test.tsx`
  - Should verify outside click policy, Escape policy, focus return, and nested overlay stack behavior.

### User Management shell surface

- `implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
  - Owns rendering the shell user-management surface content.
  - Must become declarative/config-driven and dispatch through shell commands.

- `implementations/leumitdb/frontend/src/shell/user-management/model.ts`
  - Owns shell user-management command IDs, list model, and row action descriptors.
  - Should be extended to support configurable table model and command descriptors.

- `implementations/leumitdb/frontend/src/shell/user-management/user-management.test.tsx` or existing shell tests
  - Should cover all real interactions: close, outside click, Refresh, New user, create, row actions, reset, delete, filters hidden/visible.

### LeumitDB bridge

- `implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
  - Should only provide principal, typed API adapter, and shell user-management config.
  - Must not render/own base user CRUD UI.

- `implementations/leumitdb/frontend/src/clients/leumitdb/api/users.ts`
  - Typed API adapter only.

### Static analysis

- `implementations/leumitdb/tools/policy-check/checker.mjs`
  - Add AST/text policy gates that are easier to express in Node.

- `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`
  - Add positive/negative fixtures for command identity, dialog nesting, table config, raw ID rendering, and dropdown portal requirements.

- `implementations/leumitdb/.semgrep.yml`
  - Add source-pattern rules for fake command identity, local row action callbacks, nested dialogs, non-portal dropdowns, and direct API mutation in UI surfaces.

- `implementations/leumitdb/semgrep/rules/leumitdb-ui-shell-contract.yml`
  - Mirror `.semgrep.yml` rules.

- `implementations/leumitdb/semgrep/tests/frontend/src/...`
  - Add Semgrep positive/negative fixtures.

---

## Backlog epics and tasks

### Epic A — Modal close policy and OverlayHost stack

#### Task A1: Add global shell Dialog close policy

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/ui/primitives.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/ui/styles.css` if selectors are needed
- Test: `implementations/leumitdb/frontend/src/shell/ui/dialog.test.tsx` or nearest existing shell primitive test

- [ ] Define a `ShellDialogClosePolicy` type with at least:
  - [ ] `explicit-only`
  - [ ] `escape-and-explicit`
  - [ ] `outside-and-escape-and-explicit`
- [ ] Make `explicit-only` the default for modal shell dialogs.
- [ ] Add `isBlockingClose?: boolean` or reuse `closeDisabled` for pending mutations.
- [ ] Ensure outside pointer down does not close when policy is `explicit-only`.
- [ ] Ensure Escape does not close when policy excludes Escape or close is blocked.
- [ ] Ensure header Close is disabled/blocked while `isBlockingClose` is true.
- [ ] Test outside click does not close by default.
- [ ] Test explicit Close still closes when not blocked.
- [ ] Test Escape behavior is policy-driven.
- [ ] Test blocked close keeps dialog open and does not fire close side effects.

#### Task A2: Refactor OverlayHost to own typed overlay stack descriptors

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/workbench/types.ts`
- Test: `implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.test.tsx`

- [ ] Replace document click listener open behavior with explicit button callback or command/overlay descriptor dispatch.
- [ ] Add overlay descriptor union for at least:
  - [ ] `user-management`
  - [ ] `confirm`
  - [ ] `command-payload`
  - [ ] `error`
- [ ] Model close policy per overlay descriptor.
- [ ] Ensure focus returns to the opener after close.
- [ ] Ensure background shell controls do not fire while blocking overlay is open.
- [ ] Add test for opening User Management from TopBar button without document-level click listener.
- [ ] Add test for focus return to TopBar Manage users button.
- [ ] Add test that outside click does not close User Management.

#### Task A3: Remove nested Dialogs from UserManagementSurfaceHost

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx`
- Test: `implementations/leumitdb/frontend/src/shell/user-management/user-management.test.tsx`

- [ ] Convert New user dialog request into a shell overlay descriptor.
- [ ] Convert Reset password dialog request into a shell overlay descriptor.
- [ ] Convert Delete user confirmation into a shell overlay descriptor.
- [ ] Ensure password drafts live in descriptor-local state and clear on cancel/success/unmount.
- [ ] Ensure confirmation dialogs are not rendered as children of the User Management dialog content.
- [ ] Add tests for create/reset/delete overlay stack behavior.

---

### Epic B — Shell floating menu and row actions

#### Task B1: Make DropdownMenu portal/floating-layer based

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/ui/primitives.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/ui/styles.css`
- Test: `implementations/leumitdb/frontend/src/shell/ui/dropdown-menu.test.tsx`

- [ ] Introduce a portal/floating implementation for `DropdownMenu` content.
- [ ] Ensure menu content is not a child of the table cell.
- [ ] Ensure menu content escapes dialog/table scroll clipping.
- [ ] Ensure menu positions relative to trigger.
- [ ] Ensure menu closes on outside click without closing parent modal.
- [ ] Ensure Escape closes menu and returns focus to trigger.
- [ ] Add regression test: dropdown inside scrollable DataTable renders visible menu outside clipping container.

#### Task B2: Replace row action callbacks with command descriptors

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/ui/primitives.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/model.ts`
- Test: `implementations/leumitdb/frontend/src/shell/user-management/user-management.test.tsx`

- [ ] Change row action model from `{ id, label, onSelect }` to `{ commandId, label, payload, disabled, disabledReason }`.
- [ ] Make `DropdownMenu` action items call a provided shell command dispatcher instead of local callbacks.
- [ ] Ensure row action menu item has `data-command-id` only when it routes through the dispatcher.
- [ ] Test clicking Enable/Disable dispatches `shell.users.enable` or `shell.users.disable` with user id payload.
- [ ] Test clicking Reset opens command-payload overlay through command result/descriptor.
- [ ] Test clicking Delete opens confirm overlay through command result/descriptor.

---

### Epic C — Generic shell DataTable configuration

#### Task C1: Define shell DataTable feature model

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/ui/primitives.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/editor-surfaces/types.ts` if shared with editor surfaces
- Test: `implementations/leumitdb/frontend/src/shell/ui/data-table.test.tsx`

- [ ] Add `DataTableFeatureConfig` with booleans/config for:
  - [ ] `rowSelection`
  - [ ] `rowActions`
  - [ ] `search`
  - [ ] `filters`
  - [ ] `columnVisibility`
  - [ ] `sorting`
  - [ ] `pagination`
  - [ ] `density`
- [ ] Add `DataTableToolbarConfig` for optional toolbar controls.
- [ ] Add `DataTablePaginationConfig` for page size/current page/total rows.
- [ ] Add `DataTableColumnConfig` for visible/hidden/sort/filter behavior.
- [ ] Add test that toolbar controls are hidden when disabled.
- [ ] Add test that row checkboxes are hidden when `rowSelection` is false.
- [ ] Add test that pagination is hidden when disabled.

#### Task C2: Apply DataTable config to User Management

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/model.ts`
- Test: `implementations/leumitdb/frontend/src/shell/user-management/user-management.test.tsx`

- [ ] Configure the minimal User Management table to hide unnecessary controls for the current small list.
- [ ] Keep filters only when explicitly enabled by `UserManagementSurfaceHostProps` or model config.
- [ ] Keep row actions only when row command descriptors exist.
- [ ] Add test that current minimal shell config hides unnecessary search/status/role controls if disabled.
- [ ] Add test that enabling filters renders Search/Status/Role with working local filtering.
- [ ] Add test that Actions trigger is absent when row actions are disabled.

#### Task C3: Fix username/user-id presentation

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/ui/styles.css`
- Test: `implementations/leumitdb/frontend/src/shell/user-management/user-management.test.tsx`

- [ ] Add explicit column option `showIdentifierSubtext?: boolean` or equivalent model property.
- [ ] Default to username only.
- [ ] Provide Copy user ID as an explicit row action when row actions are enabled.
- [ ] If identifier subtext is enabled, style it as secondary block text with truncation.
- [ ] Test that username cell text does not concatenate username and id by default.
- [ ] Test optional ID subtext is secondary/truncated when enabled.

---

### Epic D — Real command runtime wiring for User Management

#### Task D1: Add shell user-management command registry

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/model.ts`
- Create: `implementations/leumitdb/frontend/src/shell/user-management/commandRuntime.ts`
- Test: `implementations/leumitdb/frontend/src/shell/user-management/commandRuntime.test.ts`

- [ ] Define a registry for:
  - [ ] `shell.userManagement.open`
  - [ ] `shell.userManagement.close`
  - [ ] `shell.users.list`
  - [ ] `shell.users.new`
  - [ ] `shell.users.create`
  - [ ] `shell.users.enable`
  - [ ] `shell.users.disable`
  - [ ] `shell.users.grantAdmin`
  - [ ] `shell.users.revokeAdmin`
  - [ ] `shell.users.resetPassword`
  - [ ] `shell.users.delete`
  - [ ] `shell.users.copyId`
- [ ] Add `isRegisteredShellUserCommandId`.
- [ ] Add `assertRegisteredShellUserCommandId`.
- [ ] Add tests that every rendered user-management command ID is registered.

#### Task D2: Move API mutation calls behind command handlers

**Files:**
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/user-management/commandRuntime.ts`
- Modify: `implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
- Test: `implementations/leumitdb/frontend/src/shell/user-management/user-management.test.tsx`

- [ ] Make UserManagementSurfaceHost receive a command executor instead of directly calling API mutation functions from button handlers.
- [ ] Ensure API adapter is used only inside command handler setup/binding.
- [ ] Ensure Refresh runs through `shell.users.list` or equivalent registered command.
- [ ] Ensure New user opens command-payload overlay through `shell.users.new`.
- [ ] Ensure Create user submits through `shell.users.create`.
- [ ] Ensure row actions route through command handlers with payload `{ userId }`.
- [ ] Test each visible command dispatches through the executor.
- [ ] Test disabled commands do not invoke the executor and expose disabled reason.

#### Task D3: Runtime rendered-command smoke test

**Files:**
- Create: `implementations/leumitdb/frontend/src/shell/user-management/rendered-command-coverage.test.tsx`

- [ ] Render ProductShell as admin.
- [ ] Open User Management.
- [ ] Collect every `[data-command-id]` inside `shell.userManagement.overlay`.
- [ ] Assert each ID is registered in the shell user-management command registry.
- [ ] Assert no command-looking control has both direct local mutation callback and unregistered ID.
- [ ] Assert clicking each enabled command reaches the test command executor or opens the expected overlay descriptor.

---

### Epic E — Static-analysis and policy guards

#### Task E1: Policy rule — no fake command identity

**Files:**
- Modify: `implementations/leumitdb/tools/policy-check/checker.mjs`
- Modify: `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`

- [ ] Add rule `COMMAND-002`: JSX with `commandId` or `data-command-id` and direct `onClick`/`onSelect` local callback is forbidden unless it calls an approved dispatcher.
- [ ] Approved dispatcher names must be exact and narrow, e.g. `dispatchCommand`, `executeCommand`, `commandRuntime.dispatch`, `onCommand`.
- [ ] Negative fixture: `<Button commandId="shell.users.create" onClick={() => handleCreateUser()} />` fails.
- [ ] Positive fixture: `<CommandButton command={command} onCommand={dispatchCommand} />` passes.
- [ ] Positive fixture: plain non-command button without `commandId` may use local UI-only callback.

#### Task E2: Semgrep rule — no local row action callbacks

**Files:**
- Modify: `implementations/leumitdb/.semgrep.yml`
- Modify: `implementations/leumitdb/semgrep/rules/leumitdb-ui-shell-contract.yml`
- Add tests under: `implementations/leumitdb/semgrep/tests/frontend/src/shell/user-management/`

- [ ] Add rule `leumitdb.no-local-row-action-callbacks`.
- [ ] Flag `onSelect: () => handleToggleEnabled(row)` in row action arrays.
- [ ] Flag `onClick={() => api.updateUser(...)}` in shell surface files.
- [ ] Allow declarative action descriptors with `commandId` and `payload` only.
- [ ] Add Semgrep test fixtures for bad and good patterns.

#### Task E3: Policy rule — no nested dialogs outside OverlayHost stack

**Files:**
- Modify: `implementations/leumitdb/tools/policy-check/checker.mjs`
- Modify: `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`

- [ ] Add rule `DIALOG-002`: `Dialog` usage inside shell surface content files is forbidden unless file is `OverlayHost.tsx`, primitive implementation, or approved operation dialog wrapper.
- [ ] Negative fixture: `UserManagementSurfaceHost` rendering create/reset/delete `Dialog` fails.
- [ ] Positive fixture: `OverlayHost` rendering descriptor-based `Dialog` passes.

#### Task E4: Policy rule — no non-portal dropdown/popover in scrollable table contexts

**Files:**
- Modify: `implementations/leumitdb/tools/policy-check/checker.mjs`
- Modify: `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`

- [ ] Add rule `OVERLAY-001`: DropdownMenu/Popover primitive must include portal/floating implementation terms.
- [ ] Require terms like `Portal`, `createPortal`, or shell floating host in dropdown content implementation.
- [ ] Negative fixture: absolute menu content rendered inside primitive root fails.
- [ ] Positive fixture: portaled dropdown content passes.

#### Task E5: Policy rule — no raw ID in primary username display without explicit config

**Files:**
- Modify: `implementations/leumitdb/tools/policy-check/checker.mjs`
- Modify: `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`

- [ ] Add rule `USERMGMT-004`: user-management username column must not render `row.id` next to `row.username` unless `showIdentifierSubtext` or equivalent explicit config is present.
- [ ] Negative fixture: `<strong>{row.username}</strong><span>{row.id}</span>` fails.
- [ ] Positive fixture: username only passes.
- [ ] Positive fixture: explicit secondary ID config with truncation/copy affordance passes.

#### Task E6: Policy rule — DataTable controls must be model-configured

**Files:**
- Modify: `implementations/leumitdb/tools/policy-check/checker.mjs`
- Modify: `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`

- [ ] Add rule `TABLE-002`: shell DataTable toolbar/filter/pagination controls must be driven by `DataTableFeatureConfig` or equivalent model, not hardcoded around the table.
- [ ] Negative fixture: surface always renders Search/Status/Role next to table without feature config.
- [ ] Positive fixture: controls rendered through `features.toolbar.filters` or equivalent model passes.

#### Task E7: Policy rule — Dialog onOpenChange cannot be raw state setter

**Files:**
- Modify: `implementations/leumitdb/tools/policy-check/checker.mjs`
- Modify: `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`

- [ ] Add rule `DIALOG-003`: `onOpenChange={setX}` is forbidden for shell modal surfaces.
- [ ] Require `onOpenChange` to pass through close policy handler.
- [ ] Negative fixture: `<Dialog onOpenChange={setIsOpen} />` fails.
- [ ] Positive fixture: `<Dialog closePolicy="explicit-only" onOpenChange={handleDialogOpenChange} />` passes.

---

### Epic F — Interaction regression tests and browser evidence

#### Task F1: Add focused user-management interaction tests

**Files:**
- Create/modify: `implementations/leumitdb/frontend/src/shell/user-management/user-management.test.tsx`
- Modify: `implementations/leumitdb/frontend/src/clients/leumitdb/app/ProductShell.test.tsx`

- [ ] Test TopBar Manage users opens overlay.
- [ ] Test Close button closes overlay.
- [ ] Test outside click does not close overlay.
- [ ] Test Escape behavior follows close policy.
- [ ] Test Refresh invokes registered command/list reload.
- [ ] Test New user opens create overlay.
- [ ] Test Create user submits only through registered command handler.
- [ ] Test Actions menu opens visibly and is not clipped.
- [ ] Test Enable/Disable action dispatches registered command payload.
- [ ] Test Reset password opens overlay and clears password draft on close.
- [ ] Test Delete user opens confirm overlay and runs delete only after confirmation.
- [ ] Test username cell does not concatenate UUID by default.
- [ ] Test optional filters are hidden when disabled.

#### Task F2: Add browser/e2e smoke test for reported visual failures

**Files:**
- Create/modify: `implementations/leumitdb/frontend/e2e/user-management.spec.ts` or existing Playwright path

- [ ] Start frontend/backend test environment or mock API server according to existing e2e pattern.
- [ ] Login as admin.
- [ ] Open User Management.
- [ ] Screenshot overlay initial state.
- [ ] Verify Close works.
- [ ] Reopen overlay.
- [ ] Verify outside click does not close.
- [ ] Verify Actions menu is visible and not clipped.
- [ ] Verify username cell does not show UUID glued to username.
- [ ] Save screenshot evidence path in story/report.

---

## Prioritized implementation order for later execution

- [ ] **P0:** Add failing interaction tests for the exact user-reported defects before changing code.
- [ ] **P0:** Fix global Dialog close policy and outside-click behavior.
- [ ] **P0:** Fix DropdownMenu portal/clipping at shell primitive level.
- [ ] **P0:** Fix username/id presentation.
- [ ] **P1:** Add DataTable feature config and hide unnecessary controls by config.
- [ ] **P1:** Replace local row callbacks with command descriptors and shell executor.
- [ ] **P1:** Move create/reset/delete to OverlayHost descriptor stack.
- [ ] **P1:** Add runtime rendered-command coverage test.
- [ ] **P2:** Add Semgrep/policy rules for fake command identity, nested Dialog, non-portal dropdown, raw ID display, DataTable hardcoded controls, and raw `onOpenChange={setState}`.
- [ ] **P2:** Add Playwright/browser regression evidence.

---

## Verification gates for later execution

Run from `[[implementations/leumitdb]]` after implementation begins:

```bash
pnpm --filter @leumitdb/frontend exec vitest run src/shell/user-management/user-management.test.tsx src/shell/workbench/SemanticWorkbench.test.tsx src/clients/leumitdb/app/ProductShell.test.tsx
pnpm --filter @leumitdb/frontend typecheck
pnpm run test:policy
pnpm run check:shell-policy
pnpm run semgrep:validate
pnpm run semgrep:test
pnpm run check:semgrep
pnpm run lint
pnpm --filter @leumitdb/frontend test
pnpm --filter @leumitdb/frontend build
```

Expected interim reality:

- [ ] New failing tests should fail before implementation.
- [ ] After implementation, shell-policy should remain 0 findings.
- [ ] Semgrep should not increase; new rules should include positive and negative tests.
- [ ] Existing known Semgrep blockers unrelated to this feature must remain tracked separately and not be hidden.

---

## Open questions to resolve before execution

- [ ] Should User Management default minimal mode hide all filters for small user counts, or hide them unless explicitly enabled by config?
- [ ] Should user ID be completely hidden by default or available via row action `Copy user ID` only?
- [ ] Should Escape close the User Management overlay by default, or should only explicit Close close it?
- [ ] Should New user/reset/delete use one generic `command-payload` overlay descriptor or specialized `user-management-*` descriptors?
- [ ] Should DataTable be built on current primitives only, or formally adopt shadcn/TanStack table API shape now?
- [ ] Should command registry for shell user management live under `shell/user-management/commandRuntime.ts` or a generic `shell/commands` registry?

---

## No-op note

This file only persists the backlog and repair plan. No implementation code was changed as part of this note.

---

## Additional complaint batch — shell-wide product mock failures (2026-05-22 01:10 IDT)

This section records the later screenshots and complaint batch without changing code. Scope expanded from User Management to the whole LeumitDB/SemanticShell integration because the same failure modes repeat across Connections, Metadata Catalog, Virtual Databases/Calcite, panel layout, command wiring, and persistence.

### Newly captured user-reported defects

#### Connections activity

- [ ] Toast-like command feedback is rendered permanently in the top-left corner instead of as an expiring shell toast/status affordance.
- [ ] Connection explorer is visually and behaviorally a flat list, not the proper hierarchical shell tree required by specs.
- [ ] Connecting to a runtime server does not update action states: `Connect` remains available and `Disconnect` remains disabled/incorrect.
- [ ] Bottom panel tabs do not switch.
- [ ] Bottom panel is not resizeable.
- [ ] Bottom panel is not hideable/collapsible.
- [ ] No active connection indication is shown in the TopBar as required by specs.
- [ ] `Test` and `Connect` appear to respond only after multiple clicks.

#### Metadata Catalog activity

- [ ] Metadata explorer repeats the same flat-list problem instead of rendering a typed tree.
- [ ] `Set name` and `Display name` are both exposed in a confusing way and do not enforce practical uniqueness in the tree.
- [ ] `Input schema` and `Input table/view` are unclear domain concepts in the current form and likely represent misplaced import-source fields.
- [ ] A bottom-panel gap remains even when no panel is contributed; the shell should collapse the region if absent/hidden.
- [ ] Tree node types appear not to be wired to the correct metadata catalog editor surfaces.
- [ ] Metadata Catalog actions appear mock-like; buttons do not execute meaningful flows.
- [ ] Expected editor surfaces are not visible.
- [ ] Expected secondary sidebar / contextual explorer surface is not visible.
- [ ] Current Metadata Catalog implementation reads as a superficial mock rather than a product implementation.

#### Virtual Database / Calcite activity

- [ ] VDB/Calcite surface appears to be an ugly/static mock.
- [ ] Compile/publish/save/restore/delete workflows are not demonstrably functional from the UI.
- [ ] Calcite/SQL editing surface is not visibly implemented as a real shell code/editor contribution.

#### Cross-cutting data durability

- [ ] Restarting the backend server purges user data.
- [ ] Dev environment does not make ephemeral-vs-durable data mode visible to the user or tests.

---

## Additional root-cause findings from no-op inspection

### RC-007 — Product feedback is implemented as a persistent product overlay, not a shell toast/status primitive

Observed: messages such as `Connection profile created.` and `Runtime connection switched to PUB400.` remain permanently at the top-left of the app.

Current cause:

- `implementations/leumitdb/frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx` defines `CommandFeedbackOverlay` inside the product client model.
- The overlay is rendered as a raw `div.productCommandFeedback...` in the product `overlay` fragment.
- Feedback state is set after command completion but is not modeled as shell toast/status state and is not auto-cleared.
- There is no shell-owned toast queue with expiry, dismissal, severity, command attribution, or a11y policy.

Required direction:

- Move transient command feedback into a shell-owned toast/status primitive.
- Product clients should emit command results/events, not render their own persistent overlays.
- Toasts should auto-expire by default, support explicit dismissal, and be covered by tests.

### RC-008 — Shell root layout reserves bottom panel height even when the panel is absent

Observed: Metadata Catalog shows a large empty gap where the bottom panel would be, even when no useful panel is contributed.

Current cause:

- `implementations/leumitdb/frontend/src/shell/components/Panel.tsx` can return `null` when no tabs/children exist, but this alone does not collapse the shell grid row.
- `implementations/leumitdb/frontend/src/shell/ui/styles.css` defines the root grid with a fixed third row via `--shell-root-rows: 56px minmax(0, 1fr) clamp(220px, 30vh, 360px);`.
- The shell layout therefore reserves panel space independently of whether `Panel` renders content.

Required direction:

- Panel presence/visibility/collapsed state must feed the shell layout model.
- The root grid should switch to a two-row layout when the panel is absent or hidden.
- Resizing/collapsing/hiding must be shell state, not incidental CSS.

### RC-009 — Panel tabs are rendered as buttons but do not own or update active tab state

Observed: bottom panel tabs do not work.

Current cause:

- `implementations/leumitdb/frontend/src/shell/components/Panel.tsx` renders tab buttons and accepts `activeTabId`, but does not update shell state on tab click.
- There is no shell panel model for selected tab, collapsed/expanded state, height, resize handle, or persistence.

Required direction:

- Add a shell panel controller/model.
- Wire tab clicks to selected-tab state.
- Add resize and hide/collapse affordances per panel spec.
- Persist reasonable user layout state if specified by shell settings.

### RC-010 — Runtime connection state is not treated as a shell-level state source

Observed: after connecting, button states and TopBar indication do not update reliably.

Current cause hypothesis from inspection:

- Connection handlers in `leumitWorkbenchModel.tsx` call typed APIs and append operation logs, but the active runtime connection state used by button predicates and topbar indicators is not refreshed/invalidation-driven as a shell state source.
- Existing tests assert that an operation dialog/log appears, but do not assert Connect/Disconnect disabled-state transitions or TopBar active connection display.
- TopBar currently receives principal/session display, but there is no verified runtime connection contribution rendered there.

Required direction:

- Runtime connection must be a single shell-visible state source with subscriptions/invalidation after connect/disconnect.
- Connect/disconnect button disabled predicates must derive from that source.
- TopBar must render the active connection indicator from that source.
- Tests must assert state transitions after connect/disconnect, not just operation logging.

### RC-011 — Long-running command UX does not mark commands pending synchronously

Observed: `Test` and `Connect` appear to respond only after multiple clicks.

Likely cause:

- Command handlers perform async API work before the UI visibly enters a pending/operation state.
- Buttons are not disabled immediately on first click.
- Command runtime lacks a strict de-dupe/pending guard per command key and target.

Required direction:

- On first click, command runtime must synchronously mark the command invocation pending.
- Pending state should open/log operation feedback immediately, then await the backend.
- Duplicate clicks should be ignored or coalesced while pending.
- Tests should use deferred promises to prove first-click response and duplicate-click prevention.

### RC-012 — Explorer components render labels, but not the required typed tree contract

Observed: Connections and Metadata Catalog explorers are effectively lists.

Current cause hypothesis:

- Product tree builders provide items, but the rendered explorer does not enforce a full typed tree contract: branch/leaf roles, expansion, selection, icons, indentation, node kind, node action routing, and editor target wiring.
- Tests appear label-oriented and do not verify ARIA tree semantics, node type routing, or surface selection behavior.

Required direction:

- Define and enforce a shell `TreeModel` / `ExplorerTree` contract.
- Every node must have stable id, kind/type, label, optional children, expandability, selected state, and editor target descriptor.
- Renderer must expose proper `role="tree"`, `role="treeitem"`, `aria-expanded` for branches, keyboard navigation, and branch indentation.
- Product clients must not pass arbitrary flat nav lists where typed tree models are required.

### RC-013 — Metadata Catalog root form conflates catalog-set identity with import/input seed fields

Observed: `Set name`, `Display name`, `Input schema`, and `Input table/view` create a confusing root form.

Current cause hypothesis:

- The Metadata Catalog form appears to combine two different concepts:
  - metadata set identity/display properties;
  - IBM i import/source seed inputs.
- Tree uniqueness appears based on raw entered names without a clear canonical id/display-name policy.
- Node selection/editor routing is not making clear whether the user is editing a set, namespace, input SQL name, object, or graph node.

Required direction:

- Split metadata-set creation from import-source seeding unless specs explicitly require a combined wizard.
- Enforce canonical unique metadata set names/ids for tree labels and backend identity.
- Move input schema/table/view into an import wizard or source contribution with correct IBM i terminology.
- Map every tree node kind to a real editor surface.

### RC-014 — VDB/Calcite surfaces appear as placeholder form/state shells rather than real editor contributions

Observed: VDB/Calcite “nothing works” and looks like a static mock.

Current cause hypothesis:

- VDB screen exposes forms and status fields but lacks real editor/workflow surfaces for L1 mappings, augmented schemas, Calcite SQL, compile diagnostics, preview results, publish state, and field ranges.
- Command buttons likely call placeholders or unverified API paths.
- Code/editor surface contribution exists nominally but is not visibly integrated into the activity workflow.

Required direction:

- Treat VDB/Calcite as a real product workflow, not a static shell demo.
- Wire CodeMirror/SQL Calcite editor contribution through shell editor surface model.
- Compile/publish/preview commands must route through command runtime and backend APIs.
- Bottom panel tabs must show real diagnostics/preview/field-range data and be switchable/resizable/hideable.

### RC-015 — Backend uses in-memory H2, causing restart data loss

Observed: restarting the server purges users and other data.

Current cause:

- `implementations/leumitdb/backend/src/main/resources/application.yml` configures `spring.datasource.url: jdbc:h2:mem:leumitdb;...`.
- `implementations/leumitdb/scripts/dev-env.mjs` documents the dev server as using an in-memory H2 runtime.
- This is acceptable only if explicitly documented as an ephemeral demo mode, but it is not acceptable for current user expectations or development QA.

Required direction:

- Switch normal local dev to durable storage: file-backed H2 or Docker/Postgres profile.
- Make ephemeral mode opt-in and visibly labeled.
- Add restart-persistence tests/smokes for users, connections, metadata sets, and VDBs.

---

## Expanded backlog epics and tasks

### Epic G — Shell feedback/toast system

- [ ] Create shell-owned toast/status model with id, severity, message, optional command id, optional target id, created timestamp, expiry, and dismiss action.
- [ ] Replace `CommandFeedbackOverlay` product rendering with shell toast emission.
- [ ] Default successful command feedback to auto-expire.
- [ ] Keep errors visible until dismissed or until a configured timeout per spec.
- [ ] Ensure toast placement does not obscure TopBar or activity content.
- [ ] Add a11y roles: `status` for info/success, `alert` for errors.
- [ ] Add tests proving successful connection/profile messages disappear.
- [ ] Add policy rule forbidding product clients from rendering raw `productCommandFeedback`/toast overlays directly.

### Epic H — Explorer tree contract and typed node routing

- [ ] Define shell `ExplorerTreeModel` with stable node ids, node kinds, labels, children, expansion, selection, command actions, and editor target descriptors.
- [ ] Replace list-like explorer rendering with an accessible tree renderer.
- [ ] Implement keyboard navigation for tree nodes.
- [ ] Render branch/leaf hierarchy with proper indentation and icons.
- [ ] Connections: model `Connection profiles` as branch and profiles as leaf nodes with connection-specific actions.
- [ ] Metadata Catalog: model catalog root, sets, namespaces, SQL input names, objects, drafts, and published catalogs as distinct node kinds.
- [ ] VDB: model My VDBs, individual VDBs, L1 mappings, augmented schemas, and visible VDBs as distinct node kinds.
- [ ] Wire every node kind to a real editor/surface target.
- [ ] Add tests for ARIA tree semantics, expansion/collapse, selection, and editor routing.
- [ ] Add policy/static check rejecting explorer models rendered as flat button/list arrays where a tree is required.

### Epic I — Runtime connection state, TopBar indication, and first-click command responsiveness

- [ ] Create/identify a single runtime connection state source visible to shell, TopBar, and Connections activity.
- [ ] Refresh or invalidate runtime state immediately after connect/disconnect.
- [ ] Disable `Connect` when selected profile is already active/connected.
- [ ] Enable `Disconnect` only when selected profile is active/connected.
- [ ] Show active runtime connection in TopBar per spec.
- [ ] Show disconnected/inactive state in TopBar when no runtime connection exists.
- [ ] Mark `Test`, `Connect`, and `Disconnect` pending synchronously on first click.
- [ ] Prevent duplicate command invocations while the same command/target is pending.
- [ ] Add deferred-promise tests proving first click changes UI state immediately.
- [ ] Add tests proving multiple rapid clicks produce only one backend call.

### Epic J — Panel model, resize/hide/collapse, and layout collapse

- [ ] Introduce shell panel state: present, visible, collapsed, active tab, height.
- [ ] Wire panel tab clicks to active-tab state.
- [ ] Add hide/collapse affordance per spec.
- [ ] Add resize handle per spec.
- [ ] Persist panel height/visibility if required by settings model.
- [ ] Collapse shell grid bottom row when panel is absent or hidden.
- [ ] Remove empty panel gap in activities that do not contribute panel content.
- [ ] Add tests for tab switching.
- [ ] Add tests for hide/collapse behavior.
- [ ] Add tests or visual smoke for grid row collapse when no panel is contributed.

### Epic K — Metadata Catalog product workflow correction

- [ ] Re-read Metadata Catalog specs and extract required domain concepts before coding.
- [ ] Decide whether `display name` exists as a real user-facing concept; remove from primary form if not specified.
- [ ] Enforce canonical unique set name/id at creation time.
- [ ] Clarify or remove `Input schema` and `Input table/view` from the root metadata set form.
- [ ] If import inputs are required, move them to an explicit import/source wizard with correct IBM i naming.
- [ ] Implement real editor surfaces for metadata set, namespace, SQL input name, object list, object detail, drafts, and published catalog states as required by specs.
- [ ] Wire tree node type to editor surface target for every metadata node kind.
- [ ] Replace mock buttons with command-runtime-backed actions.
- [ ] Add backend/API verification for metadata commands.
- [ ] Add tests for creating a metadata set and seeing exactly one unique tree node.
- [ ] Add tests for selecting each metadata node kind and seeing the correct editor surface.

### Epic L — VDB / Calcite implementation correction

- [ ] Re-read VDB/Calcite specs and enumerate required activities, surfaces, commands, and panel tabs.
- [ ] Replace placeholder forms with real editor/workflow surfaces.
- [ ] Integrate real SQL/Calcite code editor surface through the shell editor model.
- [ ] Wire Compile command to backend compile endpoint and diagnostics model.
- [ ] Wire Publish command to backend publish endpoint and publish status model.
- [ ] Wire Save/Restore state commands to durable state APIs.
- [ ] Wire Delete through command runtime and confirmation overlay.
- [ ] Populate Preview Results panel tab from real preview/compile output.
- [ ] Populate Field Ranges panel tab from real field-range model.
- [ ] Add tests for compile/publish/preview flows.
- [ ] Add tests that disabled states reflect draft/compiled/published status.

### Epic M — Durable development data storage

- [ ] Replace default local dev `jdbc:h2:mem:` with durable file-backed H2 or a Docker/Postgres profile.
- [ ] Keep in-memory H2 only as an explicit ephemeral profile, not default local dev.
- [ ] Update dev script messaging to state whether data is durable or ephemeral.
- [ ] Ensure Flyway migrations run against durable dev storage.
- [ ] Add smoke test: create user, restart backend, user remains.
- [ ] Add smoke test: create connection profile, restart backend, profile remains.
- [ ] Add smoke test: create metadata set, restart backend, set remains.
- [ ] Add smoke test: create VDB, restart backend, VDB remains.
- [ ] Add ApplicationShell/docs/runbook entry explaining local data location and reset procedure.

### Epic N — Mock/placeholder prevention and review gates

- [ ] Add policy rule requiring every visible command button to have a registered command handler or explicit disabled reason.
- [ ] Add policy rule rejecting product-level fake/mock command handlers in production paths.
- [ ] Add policy rule rejecting activity surfaces with only static demo state when specs require backend-backed state.
- [ ] Add tests that fail if key activity buttons do not trigger backend/API calls or command runtime events.
- [ ] Add Semgrep pattern for raw top-level product overlays/toasts outside shell overlay/toast primitives.
- [ ] Add Semgrep pattern for explorer rendering as plain lists where shell tree model is required.
- [ ] Add static check that panel contribution absence collapses layout in rendered shell tests.
- [ ] Add QA checklist item: restart server must not purge normal dev data.
- [ ] Add QA checklist item: screenshots alone are insufficient; command and state transitions must be verified with interaction tests.

---

## Implementation sequencing update

- [ ] **Wave 0 — Spec extraction and shame audit:** Re-read shell, explorer, panel, metadata, VDB/Calcite, command runtime, persistence, and topbar specs; produce a traceability matrix from each user complaint to a spec clause and code owner.
- [ ] **Wave 1 — Shell primitives first:** Fix toast, tree, panel, command pending, dropdown portal, dialog close policy, and DataTable configurability before product feature patches.
- [ ] **Wave 2 — Connections real behavior:** Repair runtime connection state, button predicates, TopBar indicator, first-click responsiveness, and operation feedback.
- [ ] **Wave 3 — Metadata Catalog real behavior:** Replace mock/catalog seed form confusion with typed tree + real editor surfaces + real commands.
- [ ] **Wave 4 — VDB/Calcite real behavior:** Replace placeholder VDB/Calcite UI with real editor/workflow integration and panel outputs.
- [ ] **Wave 5 — Persistence:** Make local dev durable by default and add restart-persistence smoke tests.
- [ ] **Wave 6 — Static analysis and regression net:** Add Semgrep/policy/test gates for every failure mode found above.
- [ ] **Wave 7 — Visual/UX QA:** Run browser interaction tests and screenshot review across Connections, Metadata Catalog, VDB/Calcite, User Management, TopBar, Explorer, and Panel.
