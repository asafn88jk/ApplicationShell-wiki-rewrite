---
id: resource-semantic-shadcn-component-pattern
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: web-doc
sourcePath: https://ui.shadcn.com/docs
sourceVersion: ""
accessedDate: 2026-05-18
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/ui/*
  - ApplicationShell/frontend/src/semantic-shell/theme/*
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/ui/*.test.tsx
implementationDeps: []
testingDeps: []
---

# shadcn Component Pattern

## Purpose

Curate the shadcn-style component ownership model for SemanticShell UI primitives.

## Source scope

One shadcn introduction page describing the component distribution and composition model.

## What to keep

- Generated component code lives in the application workspace and can be wrapped by shell-owned primitives.
- Component composition is local and explicit instead of imported as a hidden runtime UI library.
- The shell can standardize variants, sizes, theme tokens, and allowed component groups behind local wrappers.

## What to drop

- App-generator setup steps as required spec behavior.
- Visual marketing language and broad registry guidance.
- Direct raw package imports from contribution definitions or generated surface models.

## Adapted spec shape

```ts
type ShellPrimitiveDefinition = {
  id: string
  component: React.ComponentType<unknown>
  allowedVariants?: string[]
  tokenScope: 'shell'
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives]]
- [[ApplicationShell/SemanticShell/05-frontend/ui-primitives]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact primitive files depend on the frontend workspace scaffold.
