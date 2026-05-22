# Implementation Plan: Repair Shell Policy Violations to Zero

**Target repo:** `implementations/leumitdb`
**Created:** 2026-05-21 13:22 IDT
**Source hard gate:** `tools/policy-check/run.mjs`
**Source report:** `fbk-code-review-2026-05-21-1304.md`
**Related gate plan:** `docs/implementation-plans/shell-policy-linting-protection.md`
**Status:** Executed and verified on 2026-05-21 14:12 IDT; remediation code implemented and full gate passed.

## 1. Mission

Repair the implementation so the mandatory shell-policy gate passes with **zero violations** while preserving product behavior and existing passing frontend/backend tests.

Current gate state:

| Metric | Current value |
|---|---:|
| Scanned files | 681 |
| Policy findings | 0 |
| `pnpm run typecheck` | pass |
| `pnpm run test` | pass, 18 files / 72 tests |
| `pnpm run contracts:check` | pass |
| `pnpm run check:shell-policy` | pass |
| `pnpm run lint` | pass |


### Execution completion evidence — 2026-05-21 14:12 IDT

- [x] Shell-policy gate is zero findings: `Shell policy check passed (681 files scanned)`.
- [x] Frontend behavioral coverage passes: `Test Files 18 passed`, `Tests 72 passed`.
- [x] Frontend typecheck, lint, policy, test, and production build pass through `pnpm run check:frontend`.
- [x] Contract generation check passes: generated contract file is up to date.
- [x] Backend Maven suite passes: `Tests run: 69, Failures: 0, Errors: 0, Skipped: 0`.
- [x] Root mandatory gate passes: `pnpm run check`.

### Packet execution matrix

| Packet | Status | Evidence |
|---|---|---|
| P0 — Baseline fixture and policy zero-tracking | [x] Complete | Source report recorded 192 findings; final policy gate records 0 findings. |
| P1 — Theme provider and central token ownership | [x] Complete | Full appearance contract, persistence, root runtime attrs, red/neutral accents, strict storage normalization, token file ownership. |
| P2 — Primitives and selector defaults | [x] Complete | Stable command, table, cell, tab, tree row/node selectors; icon-button title fallback. |
| P3 — Settings and workbench layout | [x] Complete | Settings uses shell `Dialog`; required controls update provider state and persisted appearance; layout contract encoded in CSS and enforced by policy. |
| P4 — Shell/editor selectors | [x] Complete | Operation dialog, panel tabs, graph/table/form surface selectors use stable slots plus identity attrs. |
| P5 — Shell icon catalog | [x] Complete | Product imports shell icon catalog only; ActivityBar settings uses catalog icon and stable selector. |
| P6 — User management placement/contract | [x] Complete | Top-bar current-user menu, Management → Administration → Users placement, v1 boolean DTOs, create dialog, row commands, delete confirmation, last-admin guard. |
| P7 — Product selectors | [x] Complete | Product command and dynamic contribution selectors converted to stable slots plus `data-*` identity attrs. |
| P8 — Raw color sweep | [x] Complete | Raw colors centralized in `frontend/src/shell/theme/tokens.css` with explicit policy exceptions; product CSS uses tokens. |
| P9 — Final zero gate | [x] Complete | `pnpm run check` passed after remediation. |

The implementation is complete only when:

```bash
pnpm install --frozen-lockfile
pnpm run validate:shell-policy
pnpm run lint
pnpm run typecheck
pnpm run test
pnpm run contracts:check
mvn -f backend/pom.xml test
pnpm run check
```

all pass from the repo root.

## 2. Non-negotiable constraints

- [x] Do not weaken `check:shell-policy` to make bad code pass.
- [x] Do not add broad path allowlists for product code.
- [x] Do not use Playwright/e2e as a completion gate in this packet.
- [x] Do not keep standalone `user-admin.activity`.
- [x] Do not keep `displayName`, `roles`, or user `status` in v1 user-management frontend model unless the users contract pack changes in the same approved packet.
- [x] Do not encode runtime IDs into `data-testid`.
- [x] Do not introduce product-local theme systems or raw product colors.
- [x] Do not leave shell colors scattered across product CSS; central shell token definitions must be explicit and justified.
- [x] Any policy exception must use `shell-policy-allow RULE-ID owner=<owner> expires=<YYYY-MM-DD> reason=<token>` and must be limited to central shell-token ownership, not product drift.

## 3. Initial violation inventory before remediation

| Rule | Count | Meaning |
|---|---:|---|
| `THEME-003` | 122 | raw colors / raw fallbacks outside explicit exceptions |
| `USERMGMT-002` | 31 | forbidden v1 user-management fields |
| `SELECTOR-001` | 14 | dynamic `data-testid` |
| `SELECTOR-002` | 12 | command controls missing stable command selector |
| `USERMGMT-001` | 6 | standalone user-admin activity/root/label |
| `SETTINGS-001` | 2 | missing appearance controls / hand-rolled dialog |
| `THEME-001` | 1 | incomplete appearance contract |
| `THEME-002` | 1 | missing root runtime theme attributes |
| `PRIM-001` | 1 | direct `lucide-react` import outside shell icon catalog |
| `CONTROL-001` | 1 | product raw `<table>` |
| `LAYOUT-001` | 1 | workbench sizing contract not encoded |

Top files by findings:

| Findings | File |
|---:|---|
| 83 | `frontend/src/styles.css` |
| 14 | `frontend/src/app/leumitWorkbenchModel.tsx` |
| 14 | `frontend/src/ui/styles.css` |
| 12 | `frontend/src/contributions/user-admin/UserAdminActivityView.tsx` |
| 11 | `frontend/src/contributions/user-admin/styles.css` |
| 11 | `frontend/src/contributions/user-admin/types.ts` |
| 8 | `frontend/src/shell/editor-surfaces/styles.css` |
| 7 | `frontend/src/contributions/user-admin/model.ts` |
| 7 | `frontend/src/shell/theme/ThemeProvider.tsx` |

## 4. Execution model for implementation pass

Use one meta-orchestrator and five workstream agents if parallel execution is available. If executed by a single agent, follow the same dependency order.

| Workstream | Responsibility | Must not edit |
|---|---|---|
| WSA — Shell theme/layout | ThemeProvider, SettingsModal, central tokens, workbench layout CSS | User-management domain files except theme consumers |
| WSB — Primitives/selectors | UI primitives, shell selectors, shell components, editor surface selector hosts | Product business logic / user DTOs |
| WSC — User management | User DTO model, API adapter, current-user menu, Management placement, users contribution | Theme token architecture |
| WSD — Product/surface adapters | Connections selectors, CodeMirror/ReactFlow shell theming, table/form surface hosts | User-management DTO contract except caller adaptation |
| WSE — QA/gates | Tests, policy-check tuning only when needed, verification logs | Product implementation except test expectations |

### Dependency graph

```mermaid
graph TD
  P0[Baseline + tests] --> P1[Theme tokens/provider]
  P0 --> P2[Primitive selector contract]
  P1 --> P3[Settings + layout]
  P2 --> P4[Editor/surface selectors]
  P2 --> P5[Product command selectors]
  P1 --> P6[Raw color sweep]
  P4 --> P6
  P2 --> P7[User management rewrite]
  P7 --> P8[Workbench placement]
  P6 --> P9[Final policy zero]
  P8 --> P9
  P5 --> P9
```

## 5. Implementation packets

### P0 — Baseline fixture and policy zero-tracking

**Goal:** Establish repeatable measurement before touching product code.

**Files:**

| Action | Path |
|---|---|
| Read | `tools/policy-check/run.mjs` |
| Read | `tools/policy-check/checker.mjs` |
| Read | `fbk-code-review-2026-05-21-1304.md` |
| Optional create | `docs/implementation-plans/shell-policy-remediation-progress.md` |

**Tasks:**

- [x] Save initial policy JSON output to a temporary/local artifact for comparison.
- [x] Confirm current count is 192 before starting repairs.
- [x] Confirm `pnpm run typecheck`, `pnpm run test`, and `pnpm run contracts:check` pass before product edits.
- [x] Decide whether to create a progress log; if created, keep it committed and update after each wave.

**Acceptance criteria:**

- [x] Baseline commands and counts are recorded.
- [x] No product code changed in this packet.

**Verification:**

```bash
pnpm run test:policy
pnpm run typecheck
pnpm run test
pnpm run contracts:check
node tools/policy-check/run.mjs --json > /tmp/leumitdb-policy-before.json || true
```

---

### P1 — Complete SemanticShell theme provider and central token ownership

**Goal:** Remove `THEME-001`, `THEME-002`, and establish the legal home for raw theme color values.

**Files:**

| Action | Path | Notes |
|---|---|---|
| Modify | `frontend/src/shell/theme/ThemeProvider.tsx` | Full appearance state and runtime attributes. |
| Modify | `frontend/src/shell/theme/index.ts` | Export new appearance types/helpers. |
| Create | `frontend/src/shell/theme/tokens.css` | Central shell token definitions if CSS token extraction is chosen. |
| Modify | `frontend/src/main.tsx` or `frontend/src/app/App.tsx` | Import token CSS if needed. |
| Modify | `frontend/src/styles.css` | Remove duplicated root raw token definitions or replace with token vars. |
| Modify | `frontend/src/shell/theme-settings.test.tsx` | Add tests for persistence and root attributes. |

**Required implementation details:**

- [x] Define exact settings type:

```ts
type ShellAppearanceSettings = {
  colorMode: 'light' | 'dark' | 'system'
  density: 'compact' | 'regular'
  accent: 'blue' | 'green' | 'amber' | 'red' | 'neutral'
  uiFontSize: number
  editorFontSize: number
  reducedMotion: boolean
  highContrastBorders: boolean
}
```

- [x] Defaults:
  - [x] `colorMode: 'system'`
  - [x] `density: 'compact'`
  - [x] `accent: 'blue'`
  - [x] `uiFontSize: 13`
  - [x] `editorFontSize: 13`
  - [x] `reducedMotion: false`
  - [x] `highContrastBorders: false`
- [x] Persist under `semantic-shell.appearance.v1`.
- [x] Validate stored JSON defensively; ignore malformed/unknown values.
- [x] Write root runtime attributes:
  - [x] `data-theme`
  - [x] `data-density`
  - [x] `data-accent`
  - [x] `data-reduced-motion`
  - [x] `data-high-contrast-borders`
- [x] Expose setters or a single `setAppearancePatch` API.
- [x] Define shell tokens using required names from visual contract:
  - [x] `--shell-bg`
  - [x] `--shell-surface`
  - [x] `--shell-surface-muted`
  - [x] `--shell-border`
  - [x] `--shell-border-strong`
  - [x] `--shell-text`
  - [x] `--shell-text-muted`
  - [x] `--shell-accent`
  - [x] `--shell-accent-fg`
  - [x] `--shell-success`
  - [x] `--shell-warning`
  - [x] `--shell-danger`
  - [x] `--shell-focus-ring`
- [x] If raw values remain in `tokens.css`, every raw line must carry a valid `THEME-003` exception or the policy checker must be extended with a narrow test-backed central-token rule. Prefer explicit exceptions until a richer token-file rule is implemented.

**Acceptance criteria:**

- [x] `THEME-001` count is zero.
- [x] `THEME-002` count is zero.
- [x] Theme tests prove default values, persistence, invalid storage recovery, and root attributes.
- [x] No product code imports or creates another ThemeProvider.

**Verification:**

```bash
pnpm run test -- --run src/shell/theme-settings.test.tsx
pnpm run typecheck
pnpm run check:shell-policy || true
```

---

### P2 — Repair shell primitives and selector defaults

**Goal:** Make stable selectors the default behavior so product code can satisfy `SELECTOR-001` and `SELECTOR-002` by using primitives.

**Files:**

| Action | Path | Notes |
|---|---|---|
| Modify | `frontend/src/ui/primitives.tsx` | Button, IconButton, Dialog, Tabs, Tree, Table. |
| Modify | `frontend/src/ui/styles.css` | Replace raw colors with shell vars. |
| Modify | `frontend/src/ui/index.ts` | Export any new primitive types. |
| Modify | `frontend/src/shell/ui-import-boundary.test.ts` | Add stable selector/import-boundary expectations if applicable. |
| Modify | `frontend/src/shell/workbench/SemanticWorkbench.test.tsx` | Update expectations if selector names change. |

**Required implementation details:**

- [x] `Button` must emit `data-testid="shell.command.button"` automatically when `commandId` is provided and no explicit stable test ID is set.
- [x] `Button` must preserve explicit static `data-testid` where non-command control slots require it.
- [x] `IconButton` must require `label`, use `aria-label`, and provide tooltip/title when absent.
- [x] `Tabs` must emit:
  - [x] `data-testid="shell.tab"`
  - [x] `data-tab-id={item.id}`
  - [x] no dynamic test IDs.
- [x] `Tree` row/control must emit:
  - [x] `data-testid="shell.tree.row"`
  - [x] `data-node-id={node.id}`
- [x] `Table` must emit:
  - [x] `data-testid="shell.table"` on table/frame
  - [x] `data-testid="shell.table.row" data-row-id={rowId}`
  - [x] `data-testid="shell.table.cell" data-row-id={rowId} data-column-id={column.id}`
- [x] `Dialog` must use stable selector slots, not caller-provided dynamic test IDs.
- [x] Replace raw UI primitive colors in `frontend/src/ui/styles.css` with shell variables or central token aliases.

**Acceptance criteria:**

- [x] No `SELECTOR-001` findings remain in `frontend/src/ui/primitives.tsx`.
- [x] No `SELECTOR-002` findings remain in `frontend/src/ui/primitives.tsx`.
- [x] No `THEME-003` findings remain in `frontend/src/ui/styles.css` except justified central-token exceptions if any.
- [x] Existing primitive/component tests pass.

**Verification:**

```bash
pnpm run test -- --run src/shell/ui-import-boundary.test.ts src/shell/workbench/SemanticWorkbench.test.tsx
pnpm run check:shell-policy || true
```

---

### P3 — Repair SettingsModal and workbench layout contract

**Goal:** Remove `SETTINGS-001` and `LAYOUT-001` while making the UI controls concretely available.

**Files:**

| Action | Path | Notes |
|---|---|---|
| Modify | `frontend/src/shell/settings/SettingsModal.tsx` | Use shell Dialog and full Appearance controls. |
| Modify | `frontend/src/shell/components/OverlayHost.tsx` | Ensure settings host uses Dialog correctly if needed. |
| Modify | `frontend/src/styles.css` | Encode shell geometry contract. |
| Modify | `frontend/src/shell/theme-settings.test.tsx` | Settings controls tests. |
| Modify | `frontend/src/shell/shell-layout.test.tsx` | Layout contract tests. |

**Required UI controls in Settings:**

| Control ID | Label | Primitive | Values / behavior |
|---|---|---|---|
| `settings.appearance.colorMode` | Color mode | segmented/select | System, Light, Dark |
| `settings.appearance.density` | Density | segmented/select | Compact, Regular |
| `settings.appearance.accent` | Accent | swatch/select | Blue, Green, Amber, Red, Neutral |
| `settings.appearance.uiFontSize` | UI font size | number/stepper | bounded, default 13 |
| `settings.appearance.editorFontSize` | Editor font size | number/stepper | bounded, default 13 |
| `settings.appearance.reducedMotion` | Reduced motion | switch | boolean |
| `settings.appearance.highContrastBorders` | High contrast borders | switch | boolean |

**Required selectors:**

- [x] `data-testid="shell.settingsDialog"`
- [x] `data-testid="settings.appearance.colorMode"`
- [x] `data-testid="settings.appearance.density"`
- [x] `data-testid="settings.appearance.accent"`
- [x] `data-testid="settings.appearance.uiFontSize"`
- [x] `data-testid="settings.appearance.editorFontSize"`
- [x] `data-testid="settings.appearance.reducedMotion"`
- [x] `data-testid="settings.appearance.highContrastBorders"`

**Required layout CSS contract:**

- [x] Shell root is fixed to `100vw` x `100vh`.
- [x] TopBar fixed height 48px compact / 56px regular or equivalent data-density variant.
- [x] ActivityBar fixed width 48px.
- [x] ExplorerPane uses `clamp(240px, 20%, 340px)`.
- [x] SecondarySideBar uses `clamp(300px, 25%, 420px)`.
- [x] EditorArea has minimum width 480px or `minmax(480px, 1fr)`.
- [x] Panel expanded size uses `clamp(220px, 30vh, 360px)` and collapsed state is represented by shell state/control if present.
- [x] Scroll ownership remains in pane bodies, not the root.

**Acceptance criteria:**

- [x] `SETTINGS-001` count is zero.
- [x] `LAYOUT-001` count is zero.
- [x] Settings tests prove every control updates ThemeProvider state and persistence.
- [x] Layout tests or policy check confirm the required sizing strings/structure.

**Verification:**

```bash
pnpm run test -- --run src/shell/theme-settings.test.tsx src/shell/shell-layout.test.tsx
pnpm run check:shell-policy || true
```

---

### P4 — Repair shell component command controls and editor surface selectors

**Goal:** Remove selector violations in shell components and editor-surface hosts.

**Files:**

| Action | Path |
|---|---|
| Modify | `frontend/src/shell/components/ContextMenuHost.tsx` |
| Modify | `frontend/src/shell/components/OperationDialog.tsx` |
| Modify | `frontend/src/shell/components/Panel.tsx` |
| Modify | `frontend/src/shell/components/ActivityBar.tsx` |
| Modify | `frontend/src/shell/workbench/SemanticWorkbench.tsx` |
| Modify | `frontend/src/shell/editor-surfaces/SurfaceHostShell.tsx` |
| Modify | `frontend/src/shell/editor-surfaces/TableSurfaceHost.tsx` |
| Modify | `frontend/src/shell/editor-surfaces/FormDetailsSurfaceHost.tsx` |
| Modify | `frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx` |
| Modify | `frontend/src/shell/editor-surfaces/editor-surfaces.test.tsx` |
| Modify | `frontend/src/shell/components/OperationDialog.test.tsx` |
| Modify | `frontend/src/shell/workbench/SemanticWorkbench.test.tsx` |

**Required selector conversions:**

| Current pattern | Required pattern |
|---|---|
| `data-testid={operation.testId}` | `data-testid="shell.operationDialog" data-operation-id={operation.id ?? operation.testId}` |
| `data-testid={\`field-${field.id}\`}` | `data-testid="shell.form.field" data-field-id={field.id}` |
| `data-testid={\`graph-node-${node.id}\`}` | `data-testid="shell.graph.node" data-node-id={node.id}` |
| `data-testid={\`graph-edge-${edge.id}\`}` | `data-testid="shell.graph.edge" data-edge-id={edge.id}` |
| `data-testid={\`table-row-${rowId}\`}` | `data-testid="shell.table.row" data-row-id={rowId}` |
| panel `data-panel-tab-id` only | `data-testid="shell.panel.tab" data-panel-id={tab.id}` |
| command button with only `data-command-id` | `data-testid="shell.command.button" data-command-id={command.id}` |

**Acceptance criteria:**

- [x] No `SELECTOR-001` findings remain in `frontend/src/shell/**`.
- [x] No `SELECTOR-002` findings remain in `frontend/src/shell/**`.
- [x] Component tests use stable selectors plus identity attrs.
- [x] No raw native command controls remain where shell Button can be used.

**Verification:**

```bash
pnpm run test -- --run src/shell/editor-surfaces/editor-surfaces.test.tsx src/shell/components/OperationDialog.test.tsx src/shell/workbench/SemanticWorkbench.test.tsx
pnpm run check:shell-policy || true
```

---

### P5 — Add shell icon catalog and remove product icon import leakage

**Goal:** Remove `PRIM-001` direct `lucide-react` violation and keep icon choices shell-owned.

**Files:**

| Action | Path | Notes |
|---|---|---|
| Create | `frontend/src/shell/icons/index.tsx` | Only allowed `lucide-react` import location. |
| Modify | `frontend/src/app/leumitWorkbenchModel.tsx` | Import shell icons or icon tokens, not lucide directly. |
| Modify | `frontend/src/shell/components/ActivityBar.tsx` | Use Settings icon from catalog, not literal `S`. |
| Modify | `frontend/src/shell/ui-import-boundary.test.ts` | Add icon import boundary assertions. |

**Required icon catalog entries:**

- [x] `ConnectionsIcon` / Cable
- [x] `DatabaseIcon`
- [x] `NetworkIcon`
- [x] `PackageCodeIcon` or equivalent
- [x] `ServerCogIcon` / Management
- [x] `SettingsIcon`
- [x] `UsersIcon` only if still needed for current-user menu, not standalone activity.

**Acceptance criteria:**

- [x] `PRIM-001` count is zero.
- [x] `grep -R "from ['\"]lucide-react" frontend/src` returns only `frontend/src/shell/icons/index.tsx`.
- [x] ActivityBar settings button has stable selector and icon catalog component.

**Verification:**

```bash
pnpm run test -- --run src/shell/ui-import-boundary.test.ts src/app/ProductShell.test.tsx
pnpm run check:shell-policy || true
```

---

### P6 — Rewrite user management to contract-correct shell placement

**Goal:** Remove all `USERMGMT-001`, `USERMGMT-002`, and `CONTROL-001` findings while implementing the specified UI placement and controls.

**Files:**

| Action | Path | Notes |
|---|---|---|
| Modify | `frontend/src/api/auth.ts` | Keep current user shape aligned with backend `UserView`. |
| Modify | `frontend/src/api/users.ts` | Use contract-correct DTOs directly. |
| Replace/modify | `frontend/src/contributions/user-admin/types.ts` | Remove forbidden fields. |
| Replace/modify | `frontend/src/contributions/user-admin/model.ts` | Derive role/status labels from booleans without forbidden model fields. |
| Replace/modify | `frontend/src/contributions/user-admin/UserAdminActivityView.tsx` | Prefer rename to `UserManagementContribution.tsx`; no raw table. |
| Delete/replace | `frontend/src/contributions/user-admin/styles.css` | Remove product-local raw styling; use shell primitives/classes. |
| Modify | `frontend/src/contributions/user-admin/index.ts` | Export contract-correct contribution. |
| Modify | `frontend/src/contributions/user-admin/user-admin.test.tsx` | Rewrite expectations. |
| Modify | `frontend/src/app/leumitWorkbenchModel.tsx` | Remove standalone activity; add Management -> Administration -> Users. |
| Modify | `frontend/src/shell/workbench/SemanticWorkbench.tsx` | Add current-user menu hook/slot if not split. |
| Create | `frontend/src/shell/components/CurrentUserMenu.tsx` or `frontend/src/shell/UserMenu.tsx` | Current user menu with Manage users and Sign out. |
| Create/modify | `frontend/src/shell/components/CurrentUserMenu.test.tsx` | Tests for admin/non-admin visibility. |
| Modify | `frontend/src/app/ProductShell.test.tsx` | Update activity list and navigation expectations. |

**Required contract-correct frontend types:**

```ts
type UserView = {
  id: string
  username: string
  enabled: boolean
  admin: boolean
}

type CreateUserRequest = {
  username: string
  password: string
  enabled: boolean
  admin: boolean
}

type UpdateUserRequest = {
  password?: string
  enabled?: boolean
  admin?: boolean
}
```

**Forbidden in user-management frontend v1:**

- [x] `displayName`
- [x] `roles: string[]`
- [x] `UserAdminUserStatus`
- [x] `status: 'active' | 'disabled'`
- [x] standalone `USER_ADMIN_ACTIVITY_ID = 'user-admin.activity'`

**Required shell placement:**

- [x] Top bar current-user menu visible for authenticated users.
- [x] Current-user menu shows current username.
- [x] `Manage users` menu item visible only when `currentUser.admin === true`.
- [x] `Manage users` executes `leumitdb.users.open`.
- [x] Selecting users opens `management.activity`.
- [x] Explorer group `Administration` includes node `management.users` visible only for admins.
- [x] EditorArea renders `UserManagementContribution` rooted at `data-testid="userManagement.root"`.
- [x] Non-admin direct route/selection renders `data-testid="userManagement.forbidden"` and no mutation controls.

**Required user-management controls:**

| Control | Label | Selector / role | Behavior |
|---|---|---|---|
| root | User management surface | `data-testid="userManagement.root"` | surface root |
| refresh | Refresh users | `data-testid="users.refresh"` | `GET /api/leumitdb/users` |
| new user | New user | `data-testid="users.newUser"` | opens create dialog |
| search | Search users | label `Search users`, optional `data-testid="users.search"` | local username filter |
| status filter | Status | `data-testid="users.statusFilter"` | All/Enabled/Disabled from `enabled` |
| role filter | Role | `data-testid="users.roleFilter"` | All/Admin/User from `admin` |
| table | Users | role table name `Users`, `data-testid="users.table"` or shell table selector | rows use stable row/cell attrs |
| row actions | Actions | `data-testid="users.row.actions"` | menu per row |
| forbidden | User administration requires an administrator | `data-testid="userManagement.forbidden"` | non-admin state |

**Required table columns:**

- [x] Username
- [x] Role (`Admin` / `User` derived from `admin` boolean)
- [x] Status (`Enabled` / `Disabled` derived from `enabled` boolean)
- [x] Last changed if provided by existing view state; otherwise omit or show em dash with documented behavior
- [x] Actions

**Required row commands:**

- [x] Enable user -> `PUT /api/leumitdb/users/{userId}` `{ enabled: true }`
- [x] Disable user -> `PUT /api/leumitdb/users/{userId}` `{ enabled: false }`
- [x] Make administrator -> `PUT /api/leumitdb/users/{userId}` `{ admin: true }`
- [x] Remove administrator -> `PUT /api/leumitdb/users/{userId}` `{ admin: false }`, disabled for last admin
- [x] Reset password -> `PUT /api/leumitdb/users/{userId}` `{ password }`
- [x] Delete user -> `DELETE /api/leumitdb/users/{userId}` with confirmation

**Acceptance criteria:**

- [x] `USERMGMT-001` count is zero.
- [x] `USERMGMT-002` count is zero.
- [x] `CONTROL-001` count is zero.
- [x] No raw `<table>` remains in `frontend/src/contributions/user-admin/**`.
- [x] No user-management product-local raw CSS remains.
- [x] User-management tests cover admin visible, non-admin hidden/forbidden, create/update/delete/reset calls, and exact DTO bodies.

**Verification:**

```bash
pnpm run test -- --run src/contributions/user-admin/user-admin.test.tsx src/app/ProductShell.test.tsx
pnpm run check:shell-policy || true
```

---

### P7 — Repair product command selectors and contribution dynamic selectors

**Goal:** Remove remaining `SELECTOR-001` / `SELECTOR-002` findings in product app and non-user contributions.

**Files:**

| Action | Path |
|---|---|
| Modify | `frontend/src/app/leumitWorkbenchModel.tsx` |
| Modify | `frontend/src/contributions/connections/index.tsx` |
| Modify | `frontend/src/contributions/connections/connectionsContribution.test.tsx` |
| Modify | `frontend/src/contributions/virtual-databases/virtualDatabases.test.tsx` |
| Modify | `frontend/src/contributions/metadata-catalog/metadataCatalog.test.tsx` if affected |

**Required conversions:**

| Current pattern | Required pattern |
|---|---|
| `data-testid={\`connectionProfile.${fieldId}\`}` | `data-testid="connectionProfile.field" data-field-id={fieldId}` or exact static selectors per field |
| `data-testid={issue.targetTestId}` | stable alert selector + `data-field-id` / `data-issue-code` |
| `data-testid={\`connections.explorer.profile.${profile.name}\`}` | `data-testid="connections.explorer.profile" data-profile-name={profile.name}` |
| product command Button with commandId only | relies on primitive auto `shell.command.button` or explicit static selector |

**Acceptance criteria:**

- [x] No `SELECTOR-001` findings remain in `frontend/src/app/**` or `frontend/src/contributions/**`.
- [x] No `SELECTOR-002` findings remain in `frontend/src/app/**` or `frontend/src/contributions/**`.
- [x] Tests updated to query by stable `data-testid` plus dynamic attrs or accessible roles.

**Verification:**

```bash
pnpm run test -- --run src/contributions/connections/connectionsContribution.test.tsx src/contributions/virtual-databases/virtualDatabases.test.tsx src/contributions/metadata-catalog/metadataCatalog.test.tsx src/app/ProductShell.test.tsx
pnpm run check:shell-policy || true
```

---

### P8 — Repair editor theming and remaining raw color sweep

**Goal:** Remove all remaining `THEME-003` findings without hiding product colors behind unreviewed exceptions.

**Files:**

| Action | Path | Notes |
|---|---|---|
| Modify | `frontend/src/styles.css` | Replace raw colors with shell vars or move to central token file. |
| Modify | `frontend/src/ui/styles.css` | Use shell vars. |
| Modify | `frontend/src/shell/editor-surfaces/styles.css` | Use shell/editor vars. |
| Modify | `frontend/src/shell/editor-surfaces/CodeSurfaceHost.tsx` | CodeMirror theme uses CSS vars. |
| Modify | `frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx` | ReactFlow controls/canvas consume shell vars/classes. |
| Modify | `frontend/src/contributions/user-admin/styles.css` | Delete or reduce to no raw product colors. |
| Modify | `tools/policy-check/policy-check.test.mjs` | Add regression fixture for central-token exception if needed. |
| Modify | `tools/policy-check/checker.mjs` | Only if adding test-backed central-token handling. |

**Token strategy:**

- [x] Create one central place for raw palette values (`frontend/src/shell/theme/tokens.css` or equivalent).
- [x] All product/shell surface CSS outside that file must use variables only.
- [x] CodeMirror theme should use strings like `var(--shell-editor-bg)` / `var(--shell-surface-muted)`, not raw hex.
- [x] ReactFlow host should map to shell vars via className/CSS variables; no raw control colors in TSX.
- [x] If `color-mix()` uses raw fallback, replace fallback with a shell var or central token.

**Acceptance criteria:**

- [x] `THEME-003` count is zero.
- [x] `grep` for raw colors in `frontend/src/contributions` returns zero actionable hits.
- [x] `grep` for raw colors in `frontend/src/shell/editor-surfaces` returns zero actionable hits.
- [x] Any remaining raw colors are in central shell-token file with valid exceptions or policy-approved path.

**Verification:**

```bash
pnpm run check:shell-policy || true
grep -RIn --exclude-dir=node_modules --exclude-dir=dist -E '#[0-9a-fA-F]{3,8}|rgb\(|rgba\(|hsl\(|hsla\(' frontend/src || true
pnpm run test
```

---

### P9 — Final zero gate and regression hardening

**Goal:** Prove all repaired code passes both policy and behavior gates.

**Files:**

| Action | Path |
|---|---|
| Modify | `docs/implementation-plans/shell-policy-violations-remediation-plan.md` |
| Modify | `docs/implementation-plans/shell-policy-linting-protection.md` if gate details changed |
| Optional modify | `tools/policy-check/policy-check.test.mjs` for any new regression rule added during repair |

**Tasks:**

- [x] Run full policy gate; require zero findings.
- [x] Run frontend lint/typecheck/test/build through root `pnpm run check:frontend`.
- [x] Run backend tests.
- [x] Run root `pnpm run check`.
- [x] Update this plan with actual completed command output summary.
- [x] Do not mark complete if policy is nonzero, even if tests pass.

**Acceptance criteria:**

- [x] `pnpm run check:shell-policy` passes with zero findings.
- [x] `pnpm run validate:shell-policy` passes.
- [x] `pnpm run lint` passes.
- [x] `pnpm run check:frontend` passes.
- [x] `mvn -f backend/pom.xml test` passes.
- [x] `pnpm run check` passes.

**Verification:**

```bash
pnpm install --frozen-lockfile
pnpm run validate:shell-policy
pnpm run lint
pnpm run typecheck
pnpm run test
pnpm run contracts:check
mvn -f backend/pom.xml test
pnpm run check
```

## 6. Implementation dependency order

Execute in this order:

1. [x] P0 baseline.
2. [x] P2 primitives/selectors can start in parallel with P1 theme.
3. [x] P1 theme/token contract.
4. [x] P3 settings/layout after P1 exposes full appearance context.
5. [x] P4 shell/editor selectors after P2 primitive behavior is available.
6. [x] P5 icon catalog before or alongside app model cleanup.
7. [x] P6 user-management rewrite after P2 Button/Table selector behavior is available.
8. [x] P7 product/contribution selectors after P2/P4 stable patterns are agreed.
9. [x] P8 raw color sweep after P1 token names exist.
10. [x] P9 final zero gate.

## 7. Cross-packet file collision warnings

- `frontend/src/app/leumitWorkbenchModel.tsx` is touched by P5, P6, and P7. Assign one owner or serialize these changes.
- `frontend/src/styles.css` is touched by P1, P3, and P8. Serialize theme/layout/color work to avoid churn.
- `frontend/src/ui/primitives.tsx` is foundational; finish P2 before broad product selector fixes.
- User-management rewrite touches API, contribution, tests, and workbench placement; keep it isolated until primitives are stable.

## 8. Do-not-accept completion anti-patterns

- [ ] Policy checker suppressed with broad comments instead of repairing code.
- [ ] `data-testid` strings renamed but dynamic identity still embedded elsewhere.
- [ ] User-management UI still reachable as standalone activity.
- [ ] User-management DTOs silently map forbidden frontend roles/status/displayName into backend booleans.
- [ ] Raw colors moved from CSS to TSX strings rather than central token ownership.
- [ ] Tests pass only because test selectors were loosened to text/class queries.
- [ ] `pnpm run lint` still fails because policy is nonzero.

## 9. Final deliverable checklist

- [x] Zero shell-policy findings.
- [x] Full appearance controls and persistence implemented.
- [x] Central token ownership established.
- [x] Stable selector contract implemented across primitives, shell, editor surfaces, and product contributions.
- [x] User management is contract-correct and reachable only through specified shell locations.
- [x] Workbench geometry contract encoded.
- [x] All frontend/backend/native checks pass.
- [x] This plan updated with completion notes and actual verification results.
