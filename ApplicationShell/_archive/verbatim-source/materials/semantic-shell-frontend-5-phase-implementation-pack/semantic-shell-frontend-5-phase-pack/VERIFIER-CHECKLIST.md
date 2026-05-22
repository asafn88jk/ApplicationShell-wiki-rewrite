# Five-Phase Verifier Checklist

Anchor commit: `4c14242e433854a03ffd3824ca98773b53cc28c2`  
Target branch: `feat/semantic-shell-frontend-mvp`  
Verifier lane: `frontend-adversarial-verifier`

## Purpose

Verify the five-phase SemanticShell frontend implementation pack after each lane and before integration.

## Phase gate table

| Phase | Required proof |
|---|---|
| Phase 1 | Runnable Vite app, shell frame renders, typecheck/lint/test/build pass. |
| Phase 2 | Registries reject duplicates and missing references; command dispatcher rejects unknown commands. |
| Phase 3 | Built-in surface hosts render loading/empty/error/success and emit secondary selection. |
| Phase 4 | LeumitDB fixture contribution renders four activities and does not fork shell. |
| Phase 5 | API/command paths are typed, command-routed, mock-tested, and secret-safe. |

## Global forbidden outcomes

Fail verification immediately if any condition exists:

- `docs/specs/**` modified.
- `ApplicationShell/_archive/**` modified.
- LeumitDB imports or renders a custom shell frame.
- LeumitDB creates a ThemeProvider.
- Product code imports raw Radix/shadcn primitives.
- Generated/custom surfaces import fetch clients directly.
- Generated/custom surfaces import shell layout internals.
- Shell store stores backend domain objects instead of ids/layout/UI state.
- Command buttons render without declared command ids.
- Backend mutation occurs outside command dispatch or typed API wrapper paths.
- SecondarySideBar becomes an independent navigation tree.
- Panel becomes a primary editor.
- Settings appears as an explorer node.
- Product CSS globals or product theme files appear.
- Plaintext or encrypted password values appear in UI, logs, fixtures, snapshots, command results, or operation events.

## Required command checks

Run:

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend build
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB
```

If frontend package scripts are missing, fail Phase 1.

## Static grep checks

Run from repo root:

```bash
grep -R "@radix-ui\|@/components/ui\|shadcn" ApplicationShell/frontend/src/leumitdb ApplicationShell/frontend/src/semantic-shell/surfaces || true
grep -R "fetch(" ApplicationShell/frontend/src/semantic-shell ApplicationShell/frontend/src/leumitdb | grep -v "src/leumitdb/api" || true
grep -R "ThemeProvider" ApplicationShell/frontend/src/leumitdb || true
grep -R "password\|ibmiPassword\|avaticaPassword\|passwordHash\|ibmi_password_encrypted" ApplicationShell/frontend/src/leumitdb ApplicationShell/frontend/src/semantic-shell | grep -v "schema" | grep -v "type" || true
```

Expected result: no forbidden runtime occurrences outside documented contract/schema/test cases.

## Component behavior checks

Verify manually or with tests:

- ActivityBar switches active activity.
- ExplorerPane tree changes by activity.
- Selecting an explorer node creates primary selection.
- EditorArea resolves one active surface variant.
- Variant switching keeps primary selection.
- Variant switching clears secondary selection unless explicit mapping exists.
- Surface host emits secondary selection.
- SecondarySideBar renders only active-surface secondary content.
- Panel hides when no active activity tab exists.
- OperationDialog blocks background interactions for blocking operations.
- Theme toggle updates shell regions, primitive wrappers, surface hosts, Panel, and OverlayHost.
- LeumitDB status variants use shell variants.

## Acceptance verdict format

Return exactly one of:

```text
VERIFIED: five-phase SemanticShell frontend MVP accepted at <commit>
REQUEST_CHANGES: <blocking issue summary>
BLOCKED: <external dependency or missing scaffold reason>
```

## Required verifier output file

Create:

```text
ApplicationShell/frontend/VERIFICATION-SEMANTIC-SHELL-FRONTEND-MVP.md
```

Include:

- commit verified;
- commands run;
- pass/fail table by phase;
- forbidden outcome scan result;
- screenshot or test-output references when available;
- exact blocking issues when verification fails.
