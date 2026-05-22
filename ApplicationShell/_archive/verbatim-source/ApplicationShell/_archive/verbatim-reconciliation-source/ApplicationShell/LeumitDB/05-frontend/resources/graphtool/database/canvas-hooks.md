---
id: resource-leumitdb-graphtool-database-canvas-hooks
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/plugins/database-graph/canvas.tsx
relatedSpecs:
- ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
- ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool Database Canvas Hooks

## Purpose

Curate visual graph rendering behaviors for LeumitDB metadata catalog projections.

## Source scope

This leaf curates only the database graph canvas composition from the donor file: node/edge rendering, schema grouping behavior, viewport/context-menu hooks, and graph-host adapter seams.

## What to keep

- Schema grouping containers render as container/background nodes and sort behind table/view nodes.
- Table/view nodes expose column handles for relationship edges.
- Relationship edges use cardinality markers and handle placement rules.
- Context menus and viewport actions map to commands through the graph host.
- Dragging a schema grouping container moves contained nodes as a layout operation.

## What to drop

- Donor-specific export actions unless requested in a future scope.
- Direct React Flow use from LeumitDB activities.
- Graph node classes that are not part of the LeumitDB metadata catalog activity.

## Adapted spec shape

```ts
type LeumitDbGraphAdapters = {
  nodePresentation: GraphNodePresentationProvider
  edgePresentation: GraphEdgePresentationProvider
  contextMenu: GraphContextMenuProvider
  connectionValidator: GraphConnectionValidator
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
