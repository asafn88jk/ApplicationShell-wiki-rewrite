---
id: resource-semantic-graphtool-database-editor-selection
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/plugins/database-graph/editorSelection.ts
relatedSpecs:
- ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool Database Editor Selection

## Purpose

Curate selection-to-form behavior for SecondarySideBar content.

## Source scope

One external implementation source file for editor selection behavior. Use it only for the selected item to secondary content pattern.

## What to keep

- A selected node or edge resolves to exactly one contextual form model when supported.
- Read-only state follows graph mode/session state.
- Form changes become typed graph changes or commands, not arbitrary React state writes.

## What to drop

- Database-specific table/view/area/note/relationship form choices from the generic shell contract.
- Cached donor workspace access inside shell code.

## Adapted spec shape

```ts
type GraphSelectionFormProvider = (
  selection: GraphSelection,
  context: GraphSurfaceContext,
) => FormDetailsSurfaceModel | null
```

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
