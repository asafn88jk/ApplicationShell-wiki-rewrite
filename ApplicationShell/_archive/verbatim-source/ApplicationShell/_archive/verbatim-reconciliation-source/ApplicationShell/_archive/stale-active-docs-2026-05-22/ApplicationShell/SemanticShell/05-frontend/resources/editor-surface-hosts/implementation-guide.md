---
id: resource-semantic-editor-surface-hosts-implementation-guide
status: draft
kind: resource
owner: SemanticShell
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/controls-types.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/node-resizer-types.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/background-types.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-plugin.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection.md
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostShell.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/SurfaceHostRegistry.test.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.test.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
implementationDeps: []
testingDeps: []
---

# Editor Surface Hosts Implementation Guide

## Purpose

Combine local resources needed to implement the built-in SemanticShell surface hosts without reading raw upstream files from the spec.

## Inputs

- [[ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/controls-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/node-resizer-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/background-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-plugin]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection]]

## Combined rule/model

- `EditorSurfaceHost` resolves the active surface binding and delegates to a registered host by `EditorSurfaceKind`.
- `SurfaceHostShell` owns loading, empty, error, dirty, validation, and common command placement states.
- Form, table, code, and graph hosts emit typed changes or command requests; they do not write backend saved data directly.
- Code surfaces keep CodeMirror lifecycle inside `CodeSurfaceHost`; contributions supply language/profile capabilities.
- Graph surfaces keep React Flow lifecycle inside `GraphSurfaceHost`; contributions supply graph projection, presentation, connection rules, arrange behavior, and secondary-selection mappings.
- shadcn-style primitives are consumed through shell wrappers, not directly from generated surfaces or contribution definitions.

## Implementation notes

- Register built-in hosts exactly once during shell startup.
- Keep host registry lookup failure renderable as an unsupported-surface state.
- Route host command buttons through the command runtime contract.
- Keep graph viewport/control APIs inside graph host utilities.
- Keep CodeMirror extensions/profile assembly inside code host utilities.

## Testing notes

- Unit test registry add/get/missing behavior.
- Component test each host for loading, empty, error, disabled command, and success render states.
- Component test code host dispatch/change bridging without exposing raw CodeMirror state outside host boundaries.
- Component test graph selection mapping from host events to SemanticShell secondary selection.

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact package root remains provisional until `ApplicationShell/frontend` is scaffolded.
