---
id: appshell-parallel-spec-impl-execution-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/01-orchestration-model.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/09-leumitdb-implementation-repo-review.md
testingDeps: []
---

# Parallel Spec Repo and Implementation Repo Execution

## Objective

Run this vault/spec repo and `/Users/anahum/git/leumitdb` in parallel during the next implementation pass. The spec repo produces complete offline dossiers, standards, validators, and cold execution packets. The implementation repo proves those packets are executable against real code.

## Two-repo contract

| Repo | Role | Must produce | Must not do |
|---|---|---|---|
| `/Users/anahum/git/appshell` | Spec/control repo and Obsidian vault. | Standards, validators, dossiers, plan package, packet templates, generated cold packet files, acceptance gates. | Pretend docs alone mean product implementation exists. |
| `/Users/anahum/git/leumitdb` | Actual implementation and test repo. | Runtime code, frontend dependencies, backend runtime, generated outputs, unit/integration/Playwright tests, implementation status evidence. | Drift from spec contracts without back-propagating changes to the spec repo. |

## Parallel orchestration lanes

| Lane | Spec repo owner | Implementation repo owner | Synchronization point |
|---|---|---|---|
| Repo baseline | OC-GAP | OC-LEUMIT | Shared baseline status and file manifest. |
| Contract/codegen | OC-CODEGEN | OC-IMPL-CODEGEN | Generated artifact manifest and stale-output check. |
| Editor UI/state | OC-UI | OC-IMPL-FRONTEND | Concrete control catalog mapped to React components and tests. |
| CodeMirror 6 | OC-RUNTIME | OC-IMPL-CODE | Code host implementation and lifecycle tests. |
| Graphtool/React Flow | OC-RUNTIME | OC-IMPL-GRAPH | Graph host import/adaptation and tests. |
| IBM i/Calcite/Avatica | OC-BACKEND | OC-IMPL-BACKEND | Java runtime implementation and smoke tests. |
| Playwright | OC-VERIFY | OC-IMPL-E2E | Browser smoke path and deterministic fixtures. |
| Cold packets | OC-PACKETS | OC-IMPL-PACKETS | Packets include exact leumitdb file manifests and commands. |

## Synchronization protocol

Every cross-repo slice must include:

- [ ] Spec source file path in this vault.
- [ ] Implementation target path in `/Users/anahum/git/leumitdb`.
- [ ] Contract/schema/DTO names involved.
- [ ] Dependency additions and lockfile impact.
- [ ] Test additions and command to run.
- [ ] If this changes, also change list.
- [ ] Evidence that spec and implementation agree after edits.

## Dependency impact examples required in cold packets

Each packet must include explicit entries like these, filled with exact paths:

```md
If `SurfaceDocumentDto` changes:
- update `/Users/anahum/git/leumitdb/frontend/src/generated/contracts/**`
- update `/Users/anahum/git/leumitdb/frontend/src/shell/editor-surfaces/EditorSurfaceHost.tsx`
- update `/Users/anahum/git/leumitdb/frontend/src/shell/editor-surfaces/editor-surfaces.test.tsx`
- update relevant API adapter tests
- update ApplicationShell contract docs and packet examples
```

```md
If graph node/edge model changes:
- update `/Users/anahum/git/leumitdb/frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx`
- update imported/adapted Graphtool mapper files
- update React Flow state selectors and tests
- update generated DTO/client files
- update Playwright graph smoke selectors
```

```md
If IBM i type mapping changes:
- update `/Users/anahum/git/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/**`
- update `/Users/anahum/git/leumitdb/backend/src/main/java/com/leumitdb/calcite/**`
- update Avatica query/result tests
- update frontend table/form display assumptions
- update offline IBM i/Calcite dossier examples
```

## Completion checklist

- [ ] Parallel lane board exists in the final handoff.
- [ ] Every implementation packet has both spec paths and `/Users/anahum/git/leumitdb` paths.
- [ ] Every generated file claim includes the generator command and stale-output check.
- [ ] Every runtime claim includes a test command in `/Users/anahum/git/leumitdb`.
- [ ] Every UI claim includes concrete controls and selectors.
- [ ] Every backend claim includes unavailable IBM i behavior and no-secret fixture behavior.
- [ ] Spec repo and implementation repo final statuses are reconciled into a single truth table.

## Verification commands

```bash
python3 ApplicationShell/tools/readiness-report.py --format json --limit 100
pnpm --dir /Users/anahum/git/leumitdb check:frontend
mvn -f /Users/anahum/git/leumitdb/backend/pom.xml test -q
```
