# Global Semgrep Shell Contract Guardrails

**Created:** 2026-05-21 17:55 IDT
**Updated:** 2026-05-21 18:22 IDT
**Scope:** LeumitDB frontend shell/contribution boundary
**Policy:** no exceptions; rules are wired into global `pnpm run lint` and fail with `--error`.

## Summary from the metadata-catalog mismatch review

Starting at: “I’ll compare the frontend metadata-catalog spec to the current implementation and explain the mismatch.”

- The `metadata-catalog-layout` spec describes a shell-routed path: ActivityBar → Metadata Catalog activity → ExplorerPane metadata catalog tree → select metadata set → EditorArea opens the selected metadata-set editor surface.
- The current implementation still contains contribution-owned React rendering for Metadata Catalog. It creates its own explorer, tabs, surface registry, filter controls, and editor host inside the contribution.
- That violates the shell model: contributions should declare tree/editor/action models; shell hosts render controls and route commands.
- The screen showed buttons such as `Add input SQL name` and `New namespace`, but the command runtime had no registered handlers, causing “No handler is registered...” at runtime.
- `addInputSqlName` is not a valid live command as implemented: the backend currently exposes whole-list input replacement, not the dialog/append flow the UI implied.
- `createSchemaNamespace` is also not valid as implemented: namespace persistence/API is not present; current namespaces are derived from imported object schemas.
- The command runtime fallback that turns unknown commands into visible feedback is itself a bug. Enabled UI must not exist without a real registered command.
- The earlier connection-profile shell-surface lint repair was too narrow. It protected connection profile editors but did not globally prevent the same errors in Metadata Catalog, Virtual Databases, User Management, or app binding code.
- User Management still contains a freestyle React contribution. Existing checks did not ban contribution-owned React; they only checked narrower policy concerns.
- The dev workflow had a separate issue: Vite could start before the backend, causing transient `/api/leumitdb/me` proxy `ECONNREFUSED`. The dev launcher was changed to start backend first and wait for HTTP readiness before Vite.
- The JT400 `socketProperties` problem was separate backend drift: LeumitDB passed an unsupported property style compared with JETv3. The fix centralizes JT400 properties and avoids the bad socket property path.

## Static-analysis stance

These are not one-off checks. They are global project guardrails:

- `pnpm run lint` includes `pnpm run check:semgrep`.
- `check:semgrep` runs with `--error`, so findings fail the command.
- `check:semgrep` scans `frontend/src` and Semgrep fixtures.
- No `nosemgrep` suppressions are added.
- `.semgrepignore` only excludes generated/build/dependency output.

## Rules added

1. `leumitdb.no-shell-control-primitives-in-client-ui`
   Client UI may not import shell control primitives such as `Button`, `Input`, `Toolbar`, `Tabs`, `Tree`, etc. Shell hosts render controls.

2. `leumitdb.no-jsx-in-contributions`
   Contributions may not render JSX.

3. `leumitdb.no-react-state-in-contributions`
   Contributions may not use React state/effect/memo hooks.

4. `leumitdb.no-react-import-in-contributions`
   Contributions may not import React runtime APIs.

5. `leumitdb.no-component-exports-in-contributions`
   Contributions may not export uppercase React component functions.

6. `leumitdb.no-shell-host-or-registry-in-contributions`
   Contributions may not host editor surfaces or create/register shell surface registries.

7. `leumitdb.no-raw-editor-surface-actions`
   Raw command/action object literals are forbidden; actions must come from registered command binding.

8. `leumitdb.no-generic-surface-command-forwarding`
   Generic `toDescriptorFromSurfaceCommand(...)` forwarding is forbidden.

9. `leumitdb.no-inline-workbench-command-construction`
   Inline `toWorkbenchCommand({ ... })` construction is forbidden; commands must come from registered command factories.

10. `leumitdb.no-missing-capability-placeholders`
   “Missing backend capability”, “No handler is registered”, and “not implemented” text must not appear in live frontend source.

11. `leumitdb.no-client-fallback-command-handler`
   Fallback command handlers accepting unknown commands are forbidden.

## Project files

- `.semgrep.yml`
- `.semgrepignore`
- `semgrep/rules/leumitdb-ui-shell-contract.yml`
- `semgrep/tests/frontend/src/clients/leumitdb/**`
- `scripts/semgrep-rule-test.mjs`
- `package.json` scripts:
  - `semgrep:validate`
  - `semgrep:test`
  - `check:semgrep`

## Verification

```bash
pnpm run semgrep:validate
pnpm run semgrep:test
pnpm run check:semgrep
```

Current verification state:

- `pnpm run semgrep:validate` passes: 11 valid rules.
- `pnpm run semgrep:test` passes: 28 expected fixture findings across 11 rules.
- Native `semgrep --test` was attempted earlier and Semgrep 1.163.0 crashed internally with `IndexError: tuple index out of range`; the project now uses `scripts/semgrep-rule-test.mjs` as the rule-test harness.
- `pnpm run check:semgrep` correctly fails the current repo with 224 blocking findings. That is expected until the frontend is remediated to the shell/contribution model.

## Current finding totals

- 224 total blocking findings.
- By rule:
  - 85 `leumitdb.no-jsx-in-contributions`
  - 30 `leumitdb.no-react-state-in-contributions`
  - 29 `leumitdb.no-raw-editor-surface-actions`
  - 27 `leumitdb.no-inline-workbench-command-construction`
  - 18 `leumitdb.no-shell-host-or-registry-in-contributions`
  - 13 `leumitdb.no-missing-capability-placeholders`
  - 7 `leumitdb.no-shell-control-primitives-in-client-ui`
  - 5 `leumitdb.no-react-import-in-contributions`
  - 4 `leumitdb.no-component-exports-in-contributions`
  - 3 `leumitdb.no-client-fallback-command-handler`
  - 3 `leumitdb.no-generic-surface-command-forwarding`

Main live files currently blocked:

- `frontend/src/clients/leumitdb/app/LoginScreen.tsx`
- `frontend/src/clients/leumitdb/app/commandRuntime.ts`
- `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
- `frontend/src/clients/leumitdb/contributions/user-admin/UserManagementContribution.tsx`
- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Additional UX audit guardrails added

Added after reviewing:

- `[[docs/qa/ux-visual-spec-deviation-audit-2026-05-21.md]]`
- `[[docs/qa/ux-visual-spec-deviation-multi-agent-findings-2026-05-21.md]]`
- `[[docs/superpowers/plans/2026-05-21-ux-visual-spec-repair-plan.md]]`

New Semgrep rules:

12. `leumitdb.no-native-browser-modal`
    Blocks `window.confirm`, `window.alert`, `window.prompt`, and bare `confirm`/`alert`/`prompt`.

13. `leumitdb.no-product-native-jsx-controls`
    Blocks product/client hand-rolled native controls such as `button`, `input`, `form`, `table`, `label`, and anchors.

14. `leumitdb.no-direct-fetch-outside-api-boundary`
    Blocks direct `fetch(...)` outside the typed API boundary.

15. `leumitdb.no-operation-dialog-model-without-close-policy`
    Blocks `ShellOperationDialogModel`-shaped object literals without `closePolicy`.

16. `leumitdb.no-product-card-workbench-surface`
    Blocks product workbench card/profile-card layouts.

17. `leumitdb.no-product-shell-region-css`
    Blocks product CSS targeting shell frame selectors.

18. `leumitdb.no-settings-outside-overlayhost`
    Blocks product/top-bar settings entrypoint drift.

New policy-check rules:

- `DATA-001`: direct fetch outside API boundary.
- `DIALOG-001`: native modals and incomplete OperationDialog close-policy behavior.
- `PANEL-001`: Panel must collapse/render null when no contributed tabs/content exist.
- `LAYOUT-004`: shell frame CSS selector ownership and duplicate shell selector blocks.
- `LAYOUT-005`: secondary selection and editor variant/surface-set wiring.
- `TABLE-001`: dense table model fields: value path, selection, sort/filter, context menu.
- `COMMAND-001`: command registry and command-id validation must exist.
- `SETTINGS-002`: settings selectors must use `shell.settings.appearance.*`.
- `USERMGMT-003`: admin-only Users navigation must be hidden for non-admins.

Current verification state after this pass:

- `pnpm run semgrep:validate` passes: 18 valid rules.
- `pnpm run semgrep:test` passes: 40 expected fixture findings across 18 rules.
- `pnpm run test:policy` passes: 15 policy checker tests.
- `pnpm run check:semgrep` correctly fails current source with 202 blocking findings.
- `node tools/policy-check/run.mjs --json` correctly fails current source with 33 policy findings.
