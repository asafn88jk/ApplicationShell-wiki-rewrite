---
id: resource-semantic-react-flow-background-types
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/xyflow/packages/react/src/additional-components/Background/types.ts
relatedSpecs:
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# React Flow Background Types

## Purpose

Curate graph background/grid options for theming and visual orientation.

## Source scope

One external package source file for React Flow background option types. Use it only to constrain SemanticShell graph background options.

## What to keep

- Background style is shell/theme configuration.
- The graph host may expose grid/dots/lines as a constrained option.

## What to drop

- Product-specific background styling in contributions.

## Adapted spec shape

```ts
type GraphBackgroundStyle = 'none' | 'dots' | 'lines' | 'grid'
```

## Use in specs

- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
