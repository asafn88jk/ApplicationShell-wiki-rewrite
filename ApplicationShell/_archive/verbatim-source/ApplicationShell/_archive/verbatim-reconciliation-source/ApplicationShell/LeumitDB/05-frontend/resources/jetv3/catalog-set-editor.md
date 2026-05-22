---
id: resource-leumitdb-jetv3-catalog-set-editor
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/apps/web/src/features/ibmi/catalog/CatalogSetEditor.tsx
relatedSpecs:
- ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
- ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
- ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JETv3 CatalogSetEditor

## Purpose

Curate the simple set-name editor behavior for Metadata Catalog set editing.

## Source scope

This leaf curates only the current catalog set form behavior from the source component: minimal fields, save/cancel flow, and validation-disabled save.

## What to keep

- Catalog set editor has minimal fields: currently name plus save/cancel behavior.
- Validation disables save when the name is empty.
- Editor is a form/details surface, not a tree node.

## What to drop

- Card styling and JETv3 component imports.
- Assumption that catalog sets own copied metadata.

## Adapted spec shape

```ts
type CatalogSetEditorModel = {
  setId: string
  name: string
  sqlInputs: SqlNameInput[]
  namespaceContainers: NamespaceContainer[]
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
