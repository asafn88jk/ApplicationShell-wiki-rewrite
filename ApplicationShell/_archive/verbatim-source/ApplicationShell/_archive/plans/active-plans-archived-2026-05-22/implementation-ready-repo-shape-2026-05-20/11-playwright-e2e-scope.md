---
id: appshell-playwright-e2e-scope-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/09-leumitdb-implementation-repo-review.md
testingDeps: []
---

# Playwright and E2E Scope

## Objective

Playwright is in scope for the next implementation pass in `/Users/anahum/git/leumitdb`. It is not optional smoke garnish. It is the browser-level proof that the cold execution packets produce a usable application path.

## Required Playwright target

Implementation repo target paths:

```text
/Users/anahum/git/leumitdb/frontend/playwright.config.ts
/Users/anahum/git/leumitdb/frontend/e2e/**/*.spec.ts
/Users/anahum/git/leumitdb/frontend/e2e/fixtures/**
/Users/anahum/git/leumitdb/frontend/e2e/support/**
/Users/anahum/git/leumitdb/package.json
/Users/anahum/git/leumitdb/frontend/package.json
```

## Minimum smoke coverage

The next pass must define and implement deterministic Playwright coverage for:

- [ ] App boots without console errors that fail the smoke policy.
- [ ] Shell navigation renders the workbench/editor surface area.
- [ ] Code surface opens and exposes the CodeMirror editor root, not a textarea-only implementation.
- [ ] Graph surface opens and exposes graph nodes/edges through stable selectors.
- [ ] Form/details surface edits a field and persists expected local/session state behavior.
- [ ] Table surface renders fixture rows and supports at least one concrete interaction from the UI spec.
- [ ] Backend-connected smoke uses deterministic fixture API behavior or local backend test profile; it must not require live IBM i credentials.
- [ ] Avatica/preview query smoke has either a local deterministic backend fixture path or an explicit unavailable-environment diagnostic path.

## Playwright dependency additions

The implementation pass must add exact dependencies in `/Users/anahum/git/leumitdb/frontend/package.json` and root scripts in `/Users/anahum/git/leumitdb/package.json`.

Required decision points:

- [ ] Choose `@playwright/test` version policy and record why.
- [ ] Add `test:e2e` script at frontend level.
- [ ] Add root `check:e2e` or include Playwright in root `check` only if deterministic and not too slow for local verification.
- [ ] Document browser install command and local failure behavior.
- [ ] Ensure Playwright fixtures do not require secrets, external hosts, or real IBM i access.

## Selector contract

Every UI-control specification and implementation must define stable selectors for E2E:

| Surface | Required selector examples |
|---|---|
| Shell | `data-testid="app-shell"`, `data-testid="workbench-nav"`, `data-testid="editor-surface-region"` |
| Code | `data-testid="code-surface"`, `data-testid="code-editor-root"`, `data-testid="code-save-action"` |
| Graph | `data-testid="graph-surface"`, `data-testid="graph-canvas"`, `data-testid="graph-node-${id}"`, `data-testid="graph-edge-${id}"` |
| Table | `data-testid="table-surface"`, `data-testid="table-row-${id}"`, `data-testid="table-filter-input"` |
| Form | `data-testid="form-surface"`, `data-testid="field-${fieldId}"`, `data-testid="form-save-action"` |
| Runtime | `data-testid="operation-status"`, `data-testid="runtime-diagnostic"` |

## Acceptance criteria

- AC-E2E-01: Playwright config and tests exist in `/Users/anahum/git/leumitdb/frontend`.
- AC-E2E-02: Playwright tests run against deterministic local app/backend behavior.
- AC-E2E-03: Playwright tests do not require live IBM i credentials, private hostnames, or external network availability.
- AC-E2E-04: UI selectors in tests match the UI-control dossier and implementation components.
- AC-E2E-05: Browser smoke failure is a blocker for claiming implementation-ready for the involved surface.

## Verification commands

```bash
pnpm --dir /Users/anahum/git/leumitdb/frontend exec playwright install
pnpm --dir /Users/anahum/git/leumitdb/frontend test:e2e
pnpm --dir /Users/anahum/git/leumitdb check:e2e
```
