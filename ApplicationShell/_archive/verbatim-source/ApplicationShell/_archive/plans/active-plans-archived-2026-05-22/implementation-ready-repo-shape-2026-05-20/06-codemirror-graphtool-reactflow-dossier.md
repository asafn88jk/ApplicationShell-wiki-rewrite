---
id: appshell-implementation-ready-codemirror-graphtool-reactflow-dossier-2026-05-20
status: draft
kind: plan
owner: SemanticShell
readiness: structured
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/README.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-instance.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow.md
testingDeps: []
---

# Lane OC-RUNTIME — CodeMirror, Graphtool, and React Flow Dossier

## Objective

Produce complete local runtime implementation dossiers and templates for CodeMirror 6 and Graphtool-derived React Flow graph surfaces. The result is not the runtime implementation itself; it is the offline material required before a later implementation packet may claim implementation-ready.

## Contractor and subagents

- Orchestrator-Contractor: OC-RUNTIME.
- CodeMirror inventory subagent: inspect all local CodeMirror resources and current `CodeSurfaceHost` scaffold.
- Graph inventory subagent: inspect Graphtool and React Flow resources and current `GraphSurfaceHost` scaffold.
- Template author subagent: write exact TypeScript templates for CM6 and React Flow host integration.
- Quality subagent: verify package imports, state lifecycle, callbacks, and failure cases are concrete.

## Owned files

- `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/README.md`
- `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture.md`
- New allowed file: `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror6-implementation-dossier.md`
- `ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide.md`
- New allowed file: `ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier.md`
- `ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/06-codemirror-graphtool-reactflow-dossier.md`

## Forbidden files

- Runtime source files under `ApplicationShell/frontend/src/semantic-shell/surfaces/**` except read-only inspection.
- `ApplicationShell/frontend/package.json` unless Meta-Orchestrator explicitly assigns dependency installation to this lane.
- Generated contract files.
- `.obsidian/**`.

## Required CodeMirror dossier contents

Create `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror6-implementation-dossier.md` with:

1. Package/import table for `@codemirror/state`, `@codemirror/view`, `@codemirror/commands`, `@codemirror/language`, `@codemirror/autocomplete`, `@codemirror/lint`, and language packages.
2. Complete `CodeSurfaceHost` TypeScript template using `EditorState.create`, `new EditorView`, cleanup, read-only/editable flags, update listener, selection emission, theme extension, lint extension, completion extension, and command keymaps.
3. Complete provider registry template for language, completion, issue/lint, command dispatch.
4. State-management table for CM6 runtime state, document text, dirty flag, validation issues, selection range, and read-only mode.
5. Failure behavior for missing language id, provider failure, invalid diagnostic range, read-only edits, and host unmount.
6. Dependency impact analysis: if CodeMirror packages or generated code-editor binding changes, which files/tests/dossiers update.

## Required Graphtool/React Flow dossier contents

Create `ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier.md` with:

1. Package/import table for React Flow package choice (`@xyflow/react` unless deliberately changed), CSS import policy, and test-environment implications.
2. Complete graph data model template: graph instance, session state, nodes, edges, handles, layout, viewport, validation issues.
3. Complete `GraphSurfaceHost` TypeScript template using React Flow components, node/edge conversion, selection bridge, connect handler, drag/layout change handling, viewport state, controls/background policy, and adapter seam.
4. Graphtool-to-SemanticShell mapping table: graph instance, session state, patch/change, plugin/presenter, database layout, database selection.
5. State-management table for projection, session state, layout-only changes, backend-changing commands, selected node/edge, viewport, and adapter props.
6. Failure behavior for missing node id, dangling edge, unsupported node type, invalid handle, version mismatch, arrange failure, and command rejection.
7. Dependency impact analysis: if Graphtool contract or React Flow package changes, which files/tests/dossiers update.


## Current graph dossier status — 2026-05-20

The required graph runtime dossier now exists at [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier]]. The current implementation slice also added `@xyflow/react` and confines raw React Flow imports to approved graph runtime boundary files. CodeMirror dossier work remains outside this graph slice.

## Implementation tasks for next pass

### Task RUNTIME-01 — CodeMirror complete local dossier

Acceptance:

- AC-RUNTIME-01: CodeMirror dossier includes exact TypeScript templates with imports and lifecycle cleanup.
- AC-RUNTIME-02: Dossier includes no link-only implementation instruction.
- AC-RUNTIME-03: Dossier identifies current `CodeSurfaceHost.tsx` as scaffold-only and states exact replacement seam.

### Task RUNTIME-02 — Graphtool/React Flow complete local dossier

Acceptance:

- AC-RUNTIME-04: Graph dossier includes exact TypeScript templates with imports and React Flow component structure.
- AC-RUNTIME-05: Dossier maps Graphtool concepts to SemanticShell graph surface DTOs and state buckets.
- AC-RUNTIME-06: Dossier identifies current `GraphSurfaceHost.tsx` as scaffold-only and states exact replacement seam.

## Verification commands

```bash
rg -n "EditorState.create|new EditorView|updateListener|readOnly|completion|lint|keymap" ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror6-implementation-dossier.md
rg -n "@xyflow/react|ReactFlow|Background|Controls|onConnect|onNodesChange|onEdgesChange|viewport" ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier.md
! rg -n "TBD|TODO|see docs|link-only|appropriate|later" ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror6-implementation-dossier.md ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier.md
python3 ApplicationShell/tools/validate-resource-standard.py
```

## Contractor checklist

- [ ] Inventory current CodeMirror resource notes.
- [ ] Inventory current Graphtool resource notes.
- [ ] Inventory current React Flow resource notes.
- [ ] Inspect current `CodeSurfaceHost.tsx` scaffold and record replacement seam.
- [ ] Inspect current `GraphSurfaceHost.tsx` scaffold and record replacement seam.
- [ ] Confirm owned and forbidden files before editing.
- [ ] Create CodeMirror 6 dossier.
- [x] Create Graphtool/React Flow dossier.
- [ ] Add dependency security checklist results.
- [ ] Run verification commands or record blockers.
- [ ] Write lane handoff.

## Completion checklist

### CodeMirror

- [ ] Import table includes all required CM6 packages and package purpose.
- [ ] Template creates `EditorState`.
- [ ] Template creates `EditorView`.
- [ ] Template destroys `EditorView` on unmount.
- [ ] Template handles read-only/editable state.
- [ ] Template emits document updates.
- [ ] Template emits selection updates.
- [ ] Template handles diagnostics/lint.
- [ ] Template handles completion provider failure.
- [ ] Template handles missing language id.
- [ ] Template maps shell theme variables into a CM6 theme extension.
- [ ] Template identifies exact replacement seam in `CodeSurfaceHost.tsx`.

### React Flow/Graphtool

- [x] Import table names React Flow package and CSS policy.
- [x] Template renders `ReactFlow`, `Background`, and `Controls` or explicitly rejects them.
- [x] Template converts graph DTO nodes and edges.
- [x] Template bridges selection back to shell state.
- [x] Template handles connect events.
- [ ] Template handles node changes.
- [ ] Template handles edge changes.
- [ ] Template handles drag/layout changes.
- [ ] Template handles viewport changes.
- [x] Template defines adapter seam for Graphtool/session state.
- [ ] Failure behavior covers dangling edge.
- [ ] Failure behavior covers missing node id.
- [ ] Failure behavior covers unsupported node type.
- [ ] Failure behavior covers invalid handle.
- [ ] Failure behavior covers version mismatch.
- [ ] Failure behavior covers arrange failure.
- [ ] Failure behavior covers command rejection.
- [ ] Template identifies exact replacement seam in `GraphSurfaceHost.tsx`.

## Dependency security checklist

- [ ] Every new npm dependency uses an exact or bounded version, not `latest`, `*`, git URL, or tarball URL.
- [ ] Lockfile changes are reviewed and included in the handoff.
- [ ] `pnpm --dir ApplicationShell/frontend audit` is run when frontend dependencies change, or any exception is recorded.
- [ ] No postinstall/build-time code generation dependency is added without explicit justification.
- [ ] Dependency impact table includes security impact, transitive risk, and removal/fallback plan.
- [ ] Existing frontend `"latest"` dependency specifiers are either pinned during this plan or explicitly marked as a blocker to implementation-ready dependency security.

## Dossier usability checklist

- [ ] Names exact files future implementation packets will edit.
- [ ] Names exact dependencies/packages/imports.
- [ ] Includes at least one concrete code/template example.
- [ ] Includes failure behavior.
- [ ] Includes test/verification guidance.
- [ ] Includes dependency impact table.
- [ ] Contains no unresolved TODO/TBD/later/appropriate-control wording.
- [ ] Lists remaining blockers instead of hiding them.

## Lane Definition of Done

- [ ] All owned files edited intentionally.
- [ ] No forbidden files touched.
- [ ] CodeMirror lifecycle cleanup covered.
- [ ] React Flow lifecycle/failure behavior covered.
- [ ] Current scaffold replacement seams named.
- [ ] Runtime dependency security checklist complete or blockers recorded.
- [ ] Verification commands run or blocker recorded.
- [ ] Lane handoff completed with changed files, commands, blockers, and follow-up slices.
