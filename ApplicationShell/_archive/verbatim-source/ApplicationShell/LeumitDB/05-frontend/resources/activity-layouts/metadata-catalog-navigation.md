---
id: resource-leumitdb-metadata-catalog-navigation
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourceKind: generated
sourceResources:
  - ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/canvas-hooks.md
  - ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-layout.md
  - ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-selection.md
  - ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-schema-tree.md
  - ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-table-details.md
  - ApplicationShell/LeumitDB/05-frontend/resources/jetv3/catalog-set-editor.md
relatedSpecs:
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
  - ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Metadata Catalog Navigation Resource Guide

## Purpose

Keep the Metadata Catalog activity layout tied to local curated resources without repeating donor details in the spec body.

## Inputs

- [[ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/canvas-hooks]]
- [[ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-selection]]
- [[ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-schema-tree]]
- [[ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-table-details]]
- [[ApplicationShell/LeumitDB/05-frontend/resources/jetv3/catalog-set-editor]]

## Combined rule/model

- Explorer remains a CRUD tree of metadata sets, schema namespace containers, and imported objects.
- `metadataSet.graph` is the primary editor for layout, FK relationship authoring, and metadata set inspection.
- Editor command bars mirror context-menu commands for the selected metadata item or graph element.
- SecondarySideBar follows selection inside `metadataSet.graph` or details forms; it is not another navigation tree.
- Input SQL names, key tuples, SQL indexes, and blocking issues stay inside editor surfaces, not ExplorerPane rows.
- Settings remain OverlayHost/modal content.

## Implementation notes

- Use the Graphtool leaves for graph composition, arrange behavior, and secondary selection mapping.
- Use the JETv3 leaves only as adapted UI patterns for schema coverage, relation details, and set editing.
- Do not copy donor pane/card layouts into the target shell layout.

## Testing notes

- E2E selectors in [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]] should align with the activity layout.
- UI binding checks should verify every visible graph/editor command maps to a declared LeumitDB command.
- Diagram checks should point to [[ApplicationShell/LeumitDB/diagrams/excalidraw/leumitdb-e2e-ui-screens.excalidraw]].

## Use in specs

- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]

## Open gaps

- Exact graph projection DTO names remain provisional until implementation.
