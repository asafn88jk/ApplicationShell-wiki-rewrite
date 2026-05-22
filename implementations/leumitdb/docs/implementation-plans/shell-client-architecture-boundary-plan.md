# Meta-Orchestrator Plan: Shell/Client Architecture Boundaries and Hard Gates

**Target repo:** `implementations/leumitdb`
**Created:** 2026-05-21 14:13 IDT
**Status:** Executed and verified
**Scope:** Strict frontend shell/client folder separation, `dependency-cruiser` architecture gate, backend ArchUnit gate, mandatory verification wiring.
**Out of scope:** Playwright/e2e, UI redesign, backend product feature changes.

## Mission

Make architectural separation enforceable instead of advisory. The implementation must physically separate generic SemanticShell code from LeumitDB client/product code and add hard gates that fail on boundary drift.

## Non-negotiable acceptance criteria

- [x] `frontend/src/shell/**` contains generic shell/framework code only.
- [x] `frontend/src/clients/leumitdb/**` contains LeumitDB app/API/contribution code.
- [x] LeumitDB client code imports shell through `frontend/src/shell/public-api.ts` only, except test files that directly test shell internals.
- [x] LeumitDB client code cannot import raw shell internals, raw UI primitives, raw editor platform packages, or generated contracts outside approved adapters.
- [x] `dependency-cruiser` is installed, configured, and wired into mandatory `pnpm run lint` / `pnpm run check` flow.
- [x] Backend ArchUnit is installed and enforces package/layer boundaries.
- [x] Existing shell-policy gate remains zero findings and is not weakened.
- [x] All frontend tests, backend tests, contracts check, lint, typecheck, build, and root check pass.

## Target folder structure

```text
frontend/src/
  shell/
    public-api.ts
    components/
    editor-platform/
    editor-surfaces/
    icons/
    settings/
    state/
    theme/
    ui/
    workbench/
  clients/
    leumitdb/
      api/
      app/
      contributions/
        connections/
        metadata-catalog/
        user-admin/
        virtual-databases/
  generated/
    contracts/leumitdb/
  test/
  main.tsx
  styles.css
```

## Execution packets

### P0 — RED architecture gates

- [x] Add/attempt architecture gate before implementation and record failure.
- [x] Add dependency-cruiser config with intended rules.
- [x] Add backend ArchUnit test with intended package rules.

Recorded RED failure: `pnpm run check:architecture` initially failed because the mandatory script/gate did not exist. Subsequent dependency-cruiser and ArchUnit failures were corrected before final verification.

### P1 — Frontend folder refactor

- [x] Move `frontend/src/app/**` to `frontend/src/clients/leumitdb/app/**`.
- [x] Move `frontend/src/api/**` to `frontend/src/clients/leumitdb/api/**`.
- [x] Move `frontend/src/contributions/**` to `frontend/src/clients/leumitdb/contributions/**`.
- [x] Move `frontend/src/ui/**` to `frontend/src/shell/ui/**`.
- [x] Create `frontend/src/shell/public-api.ts`.
- [x] Update all imports and main entrypoint.
- [x] Keep tests beside moved code or update paths consistently.

### P2 — dependency-cruiser gate

- [x] Install `dependency-cruiser`.
- [x] Configure rules for shell/client/generated/raw package boundaries.
- [x] Add `check:architecture` and wire to `lint`.
- [x] Ensure config excludes tests only where direct shell-internal testing is justified.

### P3 — shell policy checker alignment

- [x] Update shell-policy path assumptions after refactor.
- [x] Keep raw color, selector, primitive, user-management, settings, layout policy behavior intact.
- [x] Add/adjust policy regression tests for new client path.

### P4 — backend ArchUnit gate

- [x] Add ArchUnit test dependency.
- [x] Add `ArchitectureRulesTest` covering controllers/API/package layering.
- [x] Keep Maven test as the backend architecture gate.

### P5 — verification and evidence

- [x] `pnpm run check:architecture` passes.
- [x] `pnpm run validate:shell-policy` passes with zero findings.
- [x] `pnpm run lint` passes.
- [x] `pnpm run typecheck` passes.
- [x] `pnpm run test` passes.
- [x] `pnpm run contracts:check` passes.
- [x] `mvn -f backend/pom.xml test` passes.
- [x] `pnpm run check` passes.
- [x] Update this plan with exact final evidence.

## Dependency analysis

- P1 import moves must precede successful P2 depcruise enforcement.
- P3 must happen after P1 because current policy checker has hardcoded `frontend/src/app`, `frontend/src/api`, `frontend/src/contributions`, and `frontend/src/ui` paths.
- P4 is independent of frontend refactor and can be implemented in parallel, but final root gate waits on both.
- If `shell/public-api.ts` changes, all LeumitDB client imports and dependency-cruiser allow rules must be reviewed together.
- If generated contract paths move, API adapters and dependency-cruiser generated-contract rules must change together.

## Meta-orchestrator operating rules

- Execute unattended until all gates pass or a non-recoverable external dependency failure is proven.
- Do not weaken existing shell-policy rules to hide violations.
- Add tests/gates before production refactor where feasible.
- Make smallest safe folder/import changes; preserve product behavior.
- Update this file with final verification evidence before completing.

## Final execution evidence (2026-05-21 15:16 IDT)

- `pnpm run check:architecture` — PASS; dependency-cruiser reported zero dependency violations across 84 cruised modules.
- `pnpm run validate:shell-policy` — PASS; policy tests passed and shell policy reported zero findings across 682 scanned files.
- `pnpm run lint` — PASS; frontend ESLint, shell-policy, and dependency-cruiser gates all passed.
- `pnpm run typecheck` — PASS.
- `pnpm run test` — PASS; 18 frontend test files, 72 tests.
- `pnpm run contracts:check` — PASS; generated LeumitDB frontend contract index is up to date.
- `mvn -f backend/pom.xml test` — PASS; 74 backend tests including 5 ArchUnit architecture rules.
- `pnpm run check` — PASS; contracts, dev-env, frontend typecheck/lint/test/build, and backend Maven tests all passed.

## Implemented file/directory manifest

### Frontend architecture boundary

- Added `frontend/src/shell/public-api.ts` as the sole non-test LeumitDB shell entrypoint.
- Moved generic shell UI primitives to `frontend/src/shell/ui/**`.
- Moved LeumitDB client app code to `frontend/src/clients/leumitdb/app/**`.
- Moved LeumitDB handwritten API adapters to `frontend/src/clients/leumitdb/api/**`.
- Moved LeumitDB contribution code to `frontend/src/clients/leumitdb/contributions/**`.
- Updated `frontend/src/main.tsx` to boot `frontend/src/clients/leumitdb/app/App.tsx`.
- Updated shell and client imports so client modules use `frontend/src/shell/public-api.ts` rather than shell internals.

### Frontend hard gates

- Added `.dependency-cruiser.cjs` with shell/client/generated-contract/raw-platform-library boundary rules.
- Added `tsconfig.depcruise.json` for dependency-cruiser TypeScript analysis from the repo root.
- Added `dependency-cruiser` as a root dev dependency.
- Added `check:architecture` and wired it into `pnpm run lint`, which is already part of `pnpm run check:frontend` and root `pnpm run check`.
- Updated `frontend/src/shell/ui-import-boundary.test.ts` and `frontend/src/shell/operation-dialog-boundary.test.ts` for the new folder structure.
- Updated `tools/policy-check/checker.mjs` and `tools/policy-check/policy-check.test.mjs` path assumptions to the new shell/client split without weakening policy behavior.

### Backend hard gates

- Added `com.tngtech.archunit:archunit-junit5:1.4.2` as a backend test dependency.
- Added `backend/src/test/java/com/leumitdb/architecture/ArchitectureRulesTest.java` with package/layer rules for core-domain-to-API isolation, repository/web isolation, service/controller naming, and REST advice naming.

### Documentation alignment

- Updated `frontend/src/generated/README.md` to point handwritten API ownership at `frontend/src/clients/leumitdb/api/**`.
- This plan is now the persisted execution record and acceptance evidence.
