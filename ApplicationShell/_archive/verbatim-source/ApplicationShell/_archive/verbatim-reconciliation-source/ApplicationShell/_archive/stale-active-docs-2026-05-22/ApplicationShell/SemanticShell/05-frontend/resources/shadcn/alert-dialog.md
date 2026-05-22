---
id: resource-semantic-shadcn-alert-dialog
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: web-doc
sourcePath: https://ui.shadcn.com/docs/components/base/alert-dialog
sourceVersion: ""
accessedDate: 2026-05-18
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/components/operation-dialog.md
  - ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.tsx
  - ApplicationShell/frontend/src/semantic-shell/ui/alert-dialog.tsx
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.test.tsx
implementationDeps: []
testingDeps: []
---

# shadcn Alert Dialog

## Purpose

Curate the modal composition used by SemanticShell OperationDialog and blocking confirmations.

## Source scope

One shadcn Alert Dialog component page covering installation, composition, examples, and size API.

## What to keep

- Alert dialog composition has trigger/content/header/title/description/footer/action/cancel parts.
- Blocking or destructive actions should keep title, description, and explicit terminal action controls visible.
- SemanticShell wraps the primitive and exposes only the operation overlay model to contributions.

## What to drop

- CLI installation instructions as spec behavior.
- Example copy and product-specific text.
- Direct contribution access to raw AlertDialog parts.

## Adapted spec shape

```tsx
type ShellAlertDialogProps = {
  open: boolean
  title: string
  description?: string
  children: React.ReactNode
  footer: React.ReactNode
  size?: 'default' | 'sm'
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog]]
- [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives]]
- [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]

## Open gaps

- Exact primitive variant names depend on the chosen generated component set.
