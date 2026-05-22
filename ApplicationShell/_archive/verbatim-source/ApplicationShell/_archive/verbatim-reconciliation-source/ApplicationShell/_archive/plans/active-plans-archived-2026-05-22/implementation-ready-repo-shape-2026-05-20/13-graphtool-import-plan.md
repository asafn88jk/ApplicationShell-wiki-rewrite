---
id: appshell-graphtool-import-plan-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/06-codemirror-graphtool-reactflow-dossier.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/09-leumitdb-implementation-repo-review.md
testingDeps: []
---

# Graphtool Import Plan

## Objective

Use the local donor at `materials/repos/JETv3/donors/graphtool` as the concrete Graphtool source when the implementation repo needs Graphtool behavior. If Graphtool code is required for the leumitdb graph surface, it must be imported or adapted into `/Users/anahum/git/leumitdb`; the implementation must not depend on future donor inspection.

## Donor inventory baseline

Known local donor path:

```text
materials/repos/JETv3/donors/graphtool
```

Observed donor contents include:

- `src/GraphtoolRoot.tsx`
- `src/GraphtoolErrorBoundary.tsx`
- `src/App.tsx`
- `src/core/**`
- `src/plugins/**`
- `src/routes/**`
- `src/store/**`
- `src/components/**`
- `src/testing/**`
- `AUTHORING_GRAPHTOOL.md`
- `GRAPH_CONTRACTS.md`
- `GRAPH_MODES.md`
- `GRAPH_PROJECTION_CONTRACT.md`
- `SEMANTIC_AUTHORING_CONTRACTS.md`
- `semantic-inventory/inventory.md`
- `semantic-inventory/inventory.json`

## Required import decision

The implementation pass must choose one of these outcomes and record evidence. If the graph surface needs Graphtool-specific behavior, outcomes B or C are required.

| Outcome | Meaning | Allowed final claim |
|---|---|---|
| A: React Flow only | No Graphtool code is required; graph behavior is implemented directly with React Flow and local DTO mappers. | Graph surface implemented with React Flow, not Graphtool. |
| B: Adapted import | Curated Graphtool source is adapted into leumitdb graph runtime files. | Graph surface implemented with imported/adapted Graphtool behavior. |
| C: Vendor import | Donor source is vendored under leumitdb with provenance and wrapper boundaries. | Graph surface implemented with vendored Graphtool runtime. |

Outcome A is not allowed if any packet, dossier, UI spec, or acceptance claim says Graphtool behavior is required.

## Target paths for import/adaptation

Preferred adapted target:

```text
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRuntimeAdapter.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRendererAdapters.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSelectionBridge.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphChangeDispatcher.ts
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/*.test.ts*
```

Vendor target, only if chosen:

```text
ApplicationShell/frontend/src/vendor/graphtool/**
ApplicationShell/frontend/src/vendor/graphtool/PROVENANCE.md
ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphtoolAdapter.ts
```


## Current SemanticShell decision — 2026-05-20

Decision: **Outcome A: React Flow only** for the greenfield SemanticShell slice. Graphtool remains donor evidence only. The committed implementation uses shell-owned graph contracts, adapters, selection bridge, command dispatcher, and a React Flow runtime adapter boundary. No donor modules are imported.

Evidence files:

- [[ApplicationShell/SemanticShell/05-frontend/graph-surface-host]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier]]
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRuntimeAdapter.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphAdapters.test.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRuntimeAdapter.test.ts`

## Import checklist

- [ ] Read donor `DONOR_ONLY.md`, `AGENTS.md`, `package.json`, and relevant source files before copying code.
- [ ] Record donor commit or filesystem provenance.
- [ ] Inventory donor dependencies and compare against leumitdb frontend dependencies.
- [ ] Decide adapted import vs vendor import.
- [ ] Copy only required files or produce a clear vendor boundary.
- [ ] Replace donor app routing assumptions with leumitdb editor-surface host assumptions.
- [ ] Replace donor demo data with leumitdb generated DTO/fixture data.
- [ ] Add stable selectors for graph canvas, nodes, edges, toolbar controls, and diagnostics.
- [ ] Add unit tests for graph mapping and lifecycle cleanup.
- [ ] Add Playwright smoke for graph rendering and one concrete graph interaction.
- [ ] Document every copied/adapted file in `PROVENANCE.md` or the implementation handoff.

## Dependency impact analysis

If Graphtool import mode changes:

- update `/Users/anahum/git/leumitdb/frontend/package.json` dependencies;
- update `/Users/anahum/git/leumitdb/frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx`;
- update graph runtime adapter/mappers;
- update graph runtime tests;
- update Playwright graph smoke selectors;
- update [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/06-codemirror-graphtool-reactflow-dossier]];
- update cold graph packets in [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/12-cold-execution-packets-production]].

If graph DTO shape changes:

- update generated contracts in `/Users/anahum/git/leumitdb/frontend/src/generated/contracts/**`;
- update graph mappers;
- update backend VDB/relationship model if graph nodes represent backend entities;
- update graph UI-control spec and selectors;
- update unit and Playwright tests.

## Acceptance criteria

- AC-GRAPHIMPORT-01: Graphtool import decision is explicit and evidence-backed.
- AC-GRAPHIMPORT-02: If Graphtool is required, code exists in `/Users/anahum/git/leumitdb`, not only in `materials/repos/JETv3/donors/graphtool`.
- AC-GRAPHIMPORT-03: Imported/adapted code has provenance and dependency inventory.
- AC-GRAPHIMPORT-04: Graph host uses production DTO/fixture data and stable selectors, not donor demo state.
- AC-GRAPHIMPORT-05: Unit and Playwright tests prove the graph surface behavior required by the packet.

## Verification commands

```bash
find materials/repos/JETv3/donors/graphtool/src -maxdepth 4 -type f | sort | sed -n '1,200p'
find /Users/anahum/git/leumitdb/frontend/src/shell/editor-surfaces -maxdepth 6 -type f | sort
rg -n "Graphtool|ReactFlow|@xyflow|graph-runtime|PROVENANCE" /Users/anahum/git/leumitdb/frontend/src /Users/anahum/git/leumitdb/frontend/package.json
pnpm --dir /Users/anahum/git/leumitdb/frontend test -- graph
pnpm --dir /Users/anahum/git/leumitdb/frontend test:e2e -- graph
```
