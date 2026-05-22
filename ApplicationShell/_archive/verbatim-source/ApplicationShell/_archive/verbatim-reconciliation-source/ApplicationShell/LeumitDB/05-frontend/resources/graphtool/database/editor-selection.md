---
id: resource-leumitdb-graphtool-database-editor-selection
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/plugins/database-graph/editorSelection.ts
relatedSpecs:
- ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
- ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool Database Editor Selection

## Purpose

Curate secondary selection form mapping for metadata catalog graph elements.

## Source scope

This leaf curates only the donor graph selection mapper: selected node/area/edge to secondary editor details.

## What to keep

- Selected relation node maps to a relation inspector/editor form.
- Selected schema grouping node maps to namespace/container label and size properties.
- Selected relationship edge maps to FK relationship fields.
- Read-only state follows graph authoring mode.

## What to drop

- Note node behavior unless LeumitDB explicitly adds notes in a future scope.
- Direct form mutation against donor workspace draft.

## Adapted spec shape

```text
secondary selection
  relation node -> relation details / access paths / columns
  schema grouping node -> namespace display settings
  FK edge -> manual FK relationship editor
```

## Use in specs

- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
