---
id: resource-leumitdb-graphtool-database-editor-layout
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/plugins/database-graph/editorLayout.ts
relatedSpecs:
- ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
- ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool Database Editor Layout

## Purpose

Curate schema-arrange behavior for catalog graph projections.

## Source scope

This leaf curates only the donor area layout helper: selected-schema grouping arrange behavior, stable ordering, and bounds recalculation.

## What to keep

- Schema grouping arrange lays out tables/views within a selected schema grouping container.
- Existing positions are preferred as stable seeds.
- Disconnected components are laid out predictably.
- Schema grouping bounds are recalculated from contained nodes after arrange.

## What to drop

- Donor mutation/store APIs.
- Hard-coded geometry constants as final design values.

## Adapted spec shape

```text
Arrange schema
  collect visible relation nodes in area
  sort by dependency weight and stable label
  place table/view nodes with deterministic gaps
  emit graph.layout change
```

## Use in specs

- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
