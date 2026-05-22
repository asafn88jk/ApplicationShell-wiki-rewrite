---
id: graph-surface-quality-gates
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/graph-surface-host.md
  - ApplicationShell/SemanticShell/04-contracts/graph-command-contract.md
  - ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
  - ApplicationShell/frontend/scripts/fixtures/style-boundaries/invalid/graph-adapter-shell-region.tsx
  - ApplicationShell/frontend/scripts/fixtures/style-boundaries/invalid/raw-react-flow-product-import.tsx
---

# Graph Surface Quality Gates

## Required checks

| Gate | Command | Evidence |
|---|---|---|
| Unit behavior | `pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx` | Nodes, areas, handles, edges, commands, disabled reasons, and gesture mappings work through the host. |
| Type safety | `pnpm --dir ApplicationShell/frontend typecheck` | Graph model and secondary selections compile under strict frontend settings. |
| Lint | `pnpm --dir ApplicationShell/frontend lint` | Host code follows project lint rules. |
| Boundary lint | `pnpm --dir ApplicationShell/frontend lint:style-boundaries` | Product/runtime leaks are blocked. |

## Boundary fixtures

Invalid fixtures must be detected:

- `graph-adapter-shell-region.tsx`
- `raw-react-flow-product-import.tsx`

Valid fixtures must stay accepted:

- `graph-render-adapter-props.tsx`

## Greenfield acceptance

A graph implementation slice is accepted only when:

1. no donor module import exists;
2. no direct product graph mutation bypasses `CommandDispatcher`;
3. graph commands and gestures are declared in the graph model;
4. read-only derived edges can expose disabled reasons;
5. React Flow is either absent or restricted to approved SemanticShell runtime boundary files;
6. quality gates above pass.
