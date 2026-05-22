---
id: semanticshell-03-architecture-resources
status: draft
kind: index
owner: SemanticShell
implementationDeps: []
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README]]"
---

# Architecture Resources

Curated local resource notes for architecture specs in this section.

## Compilation guides

| Resource | Consuming specs | Use |
|---|---|---|
| [[ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide]] | [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]], [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | navigation for graph surface implementation resources |

## Graphtool leaves

| Resource | Use |
|---|---|
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-instance]] | graph projection shape |
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-session-state]] | graph runtime/session state |
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-patch]] | graph change routing |
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-plugin]] | graph contribution seams |
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout]] | generic graph layout/arrange behavior |
| [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection]] | secondary selection form behavior |

## React Flow leaves

| Resource | Use |
|---|---|
| [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow]] | shell-owned viewport and graph helper seam |
| [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/controls-types]] | graph controls option shape |
| [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/node-resizer-types]] | node resize policy shape |
| [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/background-types]] | graph background option shape |

## Rules

- Use the resource folder closest to the consuming spec.
- One leaf resource references exactly one original source path.
- Compilation guides link only local resource notes.
- Resource notes adapt the useful model for these specs; they do not dump full source files.
- Implementation-bearing specs link these notes instead of raw upstream paths.
