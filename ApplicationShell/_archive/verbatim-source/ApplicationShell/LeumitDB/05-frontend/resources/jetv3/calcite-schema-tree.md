---
id: resource-leumitdb-jetv3-calcite-schema-tree
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/apps/web/src/features/ibmi/calcite/content/model/CalciteSchemaTree.tsx
relatedSpecs:
- ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
- ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JETv3 CalciteSchemaTree

## Purpose

Curate current schema grouping UI as a display reference, not target architecture.

## Source scope

This leaf curates only the current schema grouping display from the source component. It is a UI adaptation reference, not the target activity tree.

## What to keep

- Tables can be grouped by schema name for quick coverage display.
- Empty state should be explicit when no schema is available.

## What to drop

- Using this as the activity explorer tree for Metadata Catalog.
- Card-based pane splitting inside the target editor pane.

## Adapted spec shape

```text
schema coverage display
  schema name
  table count
  first few table names or full table list in a table surface
```

## Use in specs

- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
