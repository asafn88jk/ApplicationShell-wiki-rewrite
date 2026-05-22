---
id: resource-leumitdb-jetv3-calcite-table-details
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/apps/web/src/features/ibmi/calcite/content/model/CalciteTableDetails.tsx
relatedSpecs:
- ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
- ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JETv3 CalciteTableDetails

## Purpose

Curate current table details UI as a relation details reference.

## Source scope

This leaf curates only the current relation details display from the source component: table facts, column rows, loading/no-selection states, and status presentation.

## What to keep

- Selected table displays SQL name, status, mapping fields, and column rows.
- Loading and no-selection states are explicit.
- Column table shows ordinal, SQL name, source name, labels, and type mapping.

## What to drop

- Old L1-only framing as the only target surface.
- Card layout as the target pane model.

## Adapted spec shape

```text
relation details surface
  header: SQL name + status
  facts: source object, object type, schema, column count
  tabs/sections: columns, access paths, relationships, blocking issues
```

## Use in specs

- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
