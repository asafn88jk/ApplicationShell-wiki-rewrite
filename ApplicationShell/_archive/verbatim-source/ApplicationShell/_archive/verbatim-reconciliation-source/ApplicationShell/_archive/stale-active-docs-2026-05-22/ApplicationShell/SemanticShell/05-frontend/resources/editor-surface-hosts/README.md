---
id: semanticshell-editor-surface-hosts-resources
status: draft
kind: index
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Editor Surface Hosts Resources

Spec-local navigation for [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]].

## Main spec

- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Local compilation resources

- [[ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/implementation-guide]]

## Shared resources used

- [[ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/controls-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/node-resizer-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/background-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-plugin]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection]]

## Expected implementation files

- `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx`

## Expected test files

- `ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.test.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.test.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx`
