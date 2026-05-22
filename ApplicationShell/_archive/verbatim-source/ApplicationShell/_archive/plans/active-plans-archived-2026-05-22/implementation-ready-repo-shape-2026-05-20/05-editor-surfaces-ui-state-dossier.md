---
id: appshell-implementation-ready-editor-ui-state-dossier-2026-05-20
status: draft
kind: plan
owner: SemanticShell
readiness: structured
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx
---

# Lane OC-UI — Editor Surfaces UI and State Dossier

## Objective

Produce a concrete offline UI/control and state-management dossier for editor surfaces so later implementation packets know exact controls, shell regions, state owners, callbacks, selectors, and acceptance checks.

## Contractor and subagents

- Orchestrator-Contractor: OC-UI.
- Inventory subagent: inspect current shell primitives, shell store, test id catalog, surface hosts, panel/secondary registries, and style boundary rules.
- UI author subagent: write concrete UI tables down to control level.
- State author subagent: write state ownership/update/reset tables.
- Quality subagent: verify no UI instruction says only "render editor" or "use appropriate control".

## Owned files

- `ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md`
- `ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md`
- `ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/implementation-guide.md`
- New allowed file: `ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/editor-surface-ui-state-dossier.md`
- `ApplicationShell/frontend/src/semantic-shell/testing/testIds.ts` only for documenting/adding selector constants required by the dossier
- `ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/05-editor-surfaces-ui-state-dossier.md`

## Forbidden files

- `ApplicationShell/frontend/src/semantic-shell/surfaces/code/**` except read-only inspection
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/**` except read-only inspection
- `ApplicationShell/frontend/src/generated/**`
- `.obsidian/**`

## Required dossier contents

Create `ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/editor-surface-ui-state-dossier.md` with these sections:

1. **Surface host shell layout**
   - `SurfaceHostShell` header, command bar, issue banner, body, loading, empty, unsupported, error, dirty state.
2. **Concrete control catalog**
   - table mapping each control to shell primitive: `Button`, `IconButton`, `Toolbar`, `Tabs`, `Table`, `Input`, `Select`, `Tooltip`, `Dialog`, `Progress`, `SplitPane`.
3. **Editor Area behavior**
   - primary selection resolution, variant switch, dirty prompt, unsupported host behavior, command dispatch.
4. **Secondary Side Bar behavior**
   - field, row, cell, code range, code issue, graph node, graph edge selection payloads and displayed inspector state.
5. **Panel and OverlayHost behavior**
   - validation results, command output, operation progress, blocking issue banner, save/apply/discard flow.
6. **State-management table**
   - each state item classified into component, shell store, server cache, backend saved data, operation state, generated DTO state, or third-party runtime state.
7. **Selector/test id catalog**
   - exact test id pattern for surface, host, command button, row/cell, code editor, code issue, graph node/edge, dirty marker, issue banner, unsupported state.
8. **Acceptance examples**
   - complete local example for a selected node with table/code/graph variants and expected UI/control output.

## Implementation tasks for next pass

### Task UI-01 — current UI inventory

Read current shell primitives and surface host files. Create an inventory table listing every existing control and every missing control needed for implementation-ready editor surfaces.

Acceptance:

- AC-UI-01: Inventory includes `SurfaceHostShell`, `EditorSurfaceHost`, `TableSurfaceHost`, `FormDetailsSurfaceHost`, `CodeSurfaceHost`, `GraphSurfaceHost`, `shellStore`, and `testIds.ts`.
- AC-UI-02: Placeholder-only controls are labeled `scaffold-only`.

### Task UI-02 — concrete UI specification

Write the concrete control-level UI dossier. For every control, include region, component, label/text, states, command/event, state owner, and test id.

Acceptance:

- AC-UI-03: Dossier includes a populated `Concrete control catalog` table.
- AC-UI-04: Dossier includes no phrase `appropriate control`, `TBD`, `TODO`, `later`, or `see docs`.
- AC-UI-05: Every command-bearing control names a command id or explicitly says `none`.

### Task UI-03 — frontend state-management specification

Write the state ownership/update table for editor surfaces.

Acceptance:

- AC-UI-06: Dossier classifies active primary selection, active variant, dirty flag, validation issues, command progress, loaded surface model, secondary selection, CodeMirror runtime state, React Flow runtime state, and generated DTO objects.
- AC-UI-07: Each state item names initialization source, update path, persist/reset policy, and tests.

## Verification commands

```bash
rg -n "Concrete control catalog|State-management table|Selector/test id catalog|SurfaceHostShell|Secondary Side Bar" ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/editor-surface-ui-state-dossier.md
! rg -n "TBD|TODO|appropriate control|see docs|later" ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/editor-surface-ui-state-dossier.md
python3 ApplicationShell/tools/validate-resource-standard.py
```

## Contractor checklist

- [ ] Inventory every current surface host component.
- [ ] Inventory every current shell primitive.
- [ ] Inventory shell store, secondary registry, panel registry, command registry, and test id catalog.
- [ ] Confirm owned and forbidden files before editing.
- [ ] Create the editor surface UI/state dossier.
- [ ] Include concrete control catalog and state table.
- [ ] Include selector/test id catalog.
- [ ] Include acceptance examples for table, code, and graph variants.
- [ ] Run verification commands or record blockers.
- [ ] Write lane handoff.

## Completion checklist

- [ ] Inventory names `EditorSurfaceHost`.
- [ ] Inventory names `SurfaceHostShell`.
- [ ] Inventory names `SurfaceHostRegistry`.
- [ ] Inventory names `TableSurfaceHost`.
- [ ] Inventory names `FormDetailsSurfaceHost`.
- [ ] Inventory names `CodeSurfaceHost`.
- [ ] Inventory names `GraphSurfaceHost`.
- [ ] Inventory names every current shell primitive used by surfaces.
- [ ] Inventory names every missing primitive/control required by the dossier.
- [ ] Every control row includes region, component, label, state, event, owner, and test id.
- [ ] Every command-bearing control names a command id or explicitly says `none`.
- [ ] Every state row includes owner, initialization source, update path, persistence/reset policy, and test coverage.
- [ ] Selector catalog defines stable test ids for surface, host, toolbar, command, issue, dirty, unsupported, code, graph, table, form, panel, and overlay states.
- [ ] Acceptance example includes table, code, and graph variants for one selected node.
- [ ] Current placeholder hosts are explicitly labeled `scaffold-only`.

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
- [ ] All task acceptance criteria checked off or blockers recorded.
- [ ] Every command-bearing control has command id or `none`.
- [ ] Every state item has owner, init source, update path, persist/reset policy, and tests.
- [ ] Every selector/test id pattern is documented.
- [ ] Dossier distinguishes scaffold-only hosts from runtime-integrated hosts.
- [ ] Verification commands run or blocker recorded.
- [ ] Lane handoff completed with changed files, commands, blockers, and follow-up slices.
