---
id: platform.app-shell.diagram.workbench-surface-pattern
kind: diagram
status: draft
diagramType: mermaid
parent: platform.app-shell
---

# Workbench Surface Pattern

```mermaid
flowchart TD
  ReadModel[Read Model Contract]
  Projection[Surface Projection]
  SurfaceKind{Approved Surface Type}
  Graph[Graph Surface]
  Code[Code Editor Surface]
  Table[Table Editor Surface]
  Selection[Selection or Edit Gesture]
  Draft[Draft Model]
  LocalHints[Generated Local Hints]
  Preview[Preview Command]
  Issues[ValidationIssue]
  Apply[Apply Command]
  Snapshot[Backup Snapshot]
  Changed[ChangedResource]
  Events[Declared Events]
  Refresh[Refresh Read Models and Projections]

  ReadModel --> Projection
  Projection --> SurfaceKind
  SurfaceKind --> Graph
  SurfaceKind --> Code
  SurfaceKind --> Table

  Graph --> Selection
  Code --> Selection
  Table --> Selection

  Selection --> Draft
  Draft --> LocalHints
  LocalHints --> Preview
  Preview --> Issues
  Preview --> Draft

  Draft --> Apply
  Apply --> Snapshot
  Snapshot --> Changed
  Changed --> Events
  Events --> Refresh
  Refresh --> ReadModel

  Issues --> GraphTargets[Graph node edge handle targets]
  Issues --> CodeTargets[Editor range targets]
  Issues --> TableTargets[Table row cell targets]
```

## Surface Contract Emphasis

- Graph surfaces declare projection id, graph type, renderer adapter, node/edge/handle types, gesture-to-command mappings, diagnostics target mapping, context menu commands, toolbar commands, and inspector bindings.
- Code editor surfaces declare document target, language module, validate/run/save/format commands, completion providers, diagnostics source, and result panel target.
- Table editor surfaces declare parent model, row model, row source path, columns, value paths, cell types, validate/preview/apply commands, and row/cell diagnostics.
