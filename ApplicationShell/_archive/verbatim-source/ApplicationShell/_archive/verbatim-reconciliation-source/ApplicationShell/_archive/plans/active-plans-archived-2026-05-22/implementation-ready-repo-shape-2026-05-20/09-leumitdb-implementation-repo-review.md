---
id: appshell-leumitdb-implementation-repo-review-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/README.md
testingDeps: []
---

# LeumitDB Implementation Repo Review

## Objective

Treat `/Users/anahum/git/leumitdb` as the live implementation repo that will be used in parallel with this spec repo. The implementation pass must not plan against an abstract target. It must plan against the actual source tree, existing dependencies, current scaffolds, and current worktree state in `/Users/anahum/git/leumitdb`.

## Baseline finding

`/Users/anahum/git/leumitdb` is a useful implementation base, but it is not implementation-ready for the editor-surface, CodeMirror 6, Graphtool/React Flow, and cold-execution-packet goals.

Evidence recorded on 2026-05-20:

- Root package manager: `pnpm@10.24.0`.
- Root scripts: `dev`, `build`, `typecheck`, `lint`, `test`, `check`, `check:frontend`, `check:backend`.
- Frontend: Vite + React + TypeScript under `frontend/`.
- Backend: Spring Boot 3.3.5 + Java 21 target under `backend/`.
- Backend dependencies include JT400, Calcite 1.37.0, Avatica 1.25.0, H2, Flyway, Spring Security/JPA/Validation.
- Frontend dependencies include React, TanStack Query, Zustand, Zod, Lucide, Testing Library, Vitest.
- Frontend dependencies do not yet include CodeMirror 6, React Flow, TanStack Table, JSON Forms, or Playwright.
- Existing editor-surface hosts are scaffold-level:
  - `frontend/src/shell/editor-surfaces/CodeSurfaceHost.tsx` uses a textarea host, not CodeMirror 6.
  - `frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx` uses button/canvas/custom-adapter behavior, not a React Flow implementation.
  - `frontend/src/shell/editor-surfaces/TableSurfaceHost.tsx` uses a plain HTML table, not a production data-grid abstraction.
  - `frontend/src/shell/editor-surfaces/FormDetailsSurfaceHost.tsx` uses simple input controls, not schema-driven form infrastructure.
- Generated contract directories exist under `frontend/src/generated/contracts/**`, but the next pass must verify whether these are generated, stale, complete, and imported by runtime code.
- Current working tree contains substantial pre-existing changes and deletions in `/Users/anahum/git/leumitdb`; the implementation pass must inventory and preserve or deliberately reconcile them before editing.

## Current worktree safety gate

Before any contractor edits `/Users/anahum/git/leumitdb`, the Meta-Orchestrator must run and paste the output into the implementation handoff:

```bash
git -C /Users/anahum/git/leumitdb status --short
git -C /Users/anahum/git/leumitdb diff --stat
git -C /Users/anahum/git/leumitdb diff -- backend/pom.xml | sed -n '1,220p'
git -C /Users/anahum/git/leumitdb ls-files --deleted ai-docs/implementation-strategy | sed -n '1,120p'
find /Users/anahum/git/leumitdb/frontend/src/generated/contracts -maxdepth 4 -type f | sort
```

Acceptance conditions:

- [ ] Existing user/uncommitted changes are recorded before edits.
- [ ] Deleted `ai-docs/implementation-strategy/**` packet files are either restored, superseded by the new cold-packet system, or explicitly recorded as intentionally removed with replacement paths.
- [ ] `backend/pom.xml` modifications are understood before adding or changing backend dependencies.
- [ ] Untracked Avatica/Calcite runtime code is inventoried and either adopted, rewritten, or quarantined.
- [ ] No implementation contractor resets, cleans, or overwrites the leumitdb worktree without explicit Meta-Orchestrator direction.

## Implementation repo architecture map

| Area | Current path | Current role | Required upgrade target |
|---|---|---|---|
| Root scripts | `/Users/anahum/git/leumitdb/package.json` | Aggregate PNPM/Maven commands. | Add explicit contract/codegen/check/playwright commands when those systems are implemented. |
| Frontend app | `/Users/anahum/git/leumitdb/frontend/src/main.tsx` | Vite React entry with current demo shell. | Route through production shell/workbench state without hard-coded demo-only flows. |
| Shell state | `/Users/anahum/git/leumitdb/frontend/src/shell/state/**` | SPA state primitives. | Durable editor-surface state model with URL/session/local/server-state boundaries documented and tested. |
| Editor hosts | `/Users/anahum/git/leumitdb/frontend/src/shell/editor-surfaces/**` | Scaffold hosts and tests. | CodeMirror 6 code host, React Flow/Graphtool graph host, table/form implementations, concrete controls and tests. |
| Generated contracts | `/Users/anahum/git/leumitdb/frontend/src/generated/contracts/**` | Existing generated-looking folder tree. | Proven generator provenance, stale-output check, imports wired into API/runtime code. |
| API client | `/Users/anahum/git/leumitdb/frontend/src/api/**` | Frontend API integration. | Generated-client boundary plus hand-written service adapters where needed. |
| Backend APIs | `/Users/anahum/git/leumitdb/backend/src/main/java/com/leumitdb/api/**` | REST API controllers. | Contract-aligned controllers with request/response DTO provenance and tests. |
| IBM i runtime | `/Users/anahum/git/leumitdb/backend/src/main/java/com/leumitdb/ibmi/**` | IBM i profile/runtime/metadata code. | Implementation-ready metadata import, diagnostic, fixture, and unavailable-host behavior. |
| Calcite runtime | `/Users/anahum/git/leumitdb/backend/src/main/java/com/leumitdb/calcite/**` | Model/runtime code, some untracked. | Full VDB compile/runtime path with type mapping and tests. |
| Avatica runtime | `/Users/anahum/git/leumitdb/backend/src/main/java/com/leumitdb/avatica/**` | Untracked/partial Avatica server code. | Start/stop/health/query smoke behavior and packetized verification. |
| Tests | `/Users/anahum/git/leumitdb/frontend/src/**/*.test.tsx`, `/Users/anahum/git/leumitdb/backend/src/test/java/**` | Unit/integration tests. | Add CodeMirror, graph, state, codegen, backend runtime, and Playwright smoke coverage. |

## Baseline verification already observed

Recorded on 2026-05-20:

```bash
cd /Users/anahum/git/leumitdb && pnpm test && mvn -f backend/pom.xml test -q
```

Observed result:

- Frontend Vitest completed with 11 test files and 38 passing tests.
- Backend Maven test command completed with exit code 0.

These tests prove the repo is currently executable. They do not prove implementation readiness for the requested editor-surface/runtime goals.

## Required implementation-repo gap map

The next pass must create or update an implementation repo gap map at:

```text
/Users/anahum/git/leumitdb/ai-docs/appshell-implementation-status.md
```

Required sections:

- [ ] Worktree status snapshot and preservation decision.
- [ ] Existing source file manifest by product slice.
- [ ] Missing implementation file manifest by product slice.
- [ ] Dependency inventory with exact package/Maven additions needed.
- [ ] Dependency impact analysis: if contract DTO changes, list every frontend/backend/test file that changes.
- [ ] UI-control inventory for each editor surface, down to controls, labels, keyboard behavior, disabled/loading/error states, and `data-testid` names.
- [ ] State ownership table: local React state, Zustand state, TanStack Query/server state, URL state, persisted state, generated DTO state.
- [ ] CodeMirror 6 host plan bound to exact files and tests.
- [ ] React Flow/Graphtool host plan bound to exact files and tests.
- [ ] IBM i/Calcite/Avatica runtime plan bound to exact Java packages and tests.
- [ ] Playwright smoke plan bound to exact app routes, fixture data, and no-live-secret behavior.
- [ ] Cold packet production plan showing where generated packets will live.

## Acceptance criteria

- AC-LEUMIT-01: The implementation plan names `/Users/anahum/git/leumitdb` as a first-class target, not a future downstream consumer.
- AC-LEUMIT-02: The implementation repo review is grounded in actual current paths, dependencies, and tests.
- AC-LEUMIT-03: All future packet file manifests use `/Users/anahum/git/leumitdb` paths for implementation work and vault-relative paths for spec work.
- AC-LEUMIT-04: No generated/spec-only artifact is allowed to substitute for implementation code in `/Users/anahum/git/leumitdb`.
- AC-LEUMIT-05: The leumitdb status document is complete enough for a cold agent to begin implementation without external discovery.

## Verification commands

```bash
git -C /Users/anahum/git/leumitdb status --short
pnpm --dir /Users/anahum/git/leumitdb test
mvn -f /Users/anahum/git/leumitdb/backend/pom.xml test -q
rg -n "textarea|ReactFlow|CodeMirror|codemirror|@xyflow|playwright|TODO|TBD" /Users/anahum/git/leumitdb/frontend/src /Users/anahum/git/leumitdb/package.json /Users/anahum/git/leumitdb/frontend/package.json /Users/anahum/git/leumitdb/ai-docs || true
```
