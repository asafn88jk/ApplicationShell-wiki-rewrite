---
id: graph-command-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
---

# Graph Command Contract

Graph commands are declared by graph surface models and executed only through SemanticShell command dispatch.

## Rules

1. A graph surface host never mutates product state directly.
2. Every command includes a stable `commandId`, source, target kind, and optional target id.
3. The host enriches command payloads with `graphId`.
4. Disabled commands expose a machine-readable disabled reason and do not dispatch.
5. Gesture mappings are allow-listed command candidates, not direct runtime mutations.

## Command sources

- `graphToolbar`
- `graphContextMenu`
- `selectedNodeToolbar`
- `selectedEdgeToolbar`
- `commandMenu`

## Target kinds

- `graph`
- `node`
- `edge`
- `handle`
- `connection`
- `layout`

## Donor reconciliation

Graphtool donor behavior such as connect, arrange, create relationship, delete dependency, and open source definition must be represented as declared commands before entering SemanticShell.

Direct donor callbacks such as plugin canvas mutation are not allowed in SemanticShell host code.

## Related specs

- [[ApplicationShell/SemanticShell/05-frontend/graph-surface-host]]
- [[ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates]]
