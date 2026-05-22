---
id: resource-semantic-jetv3-operation-dialog
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/apps/web/src/ui/workbench/OperationDialog.tsx
sourceVersion: ""
accessedDate: 2026-05-18
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/components/operation-dialog.md
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.tsx
  - ApplicationShell/frontend/src/semantic-shell/overlays/operationOverlayStore.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/components/OperationDialog.test.tsx
implementationDeps: []
testingDeps: []
---

# JETv3 OperationDialog

## Purpose

Curate the existing blocking operation dialog for the SemanticShell OverlayHost.

## Source scope

One donor OperationDialog React component used only to curate shell overlay behavior.

## What to keep

- AlertDialog-style blocking overlay while a command or operation is running.
- Title, description, progress, scrollable log output, terminal error, and close policy.
- Auto-scroll log behavior while new output arrives.
- Close is disabled or constrained while the operation is still running.

## What to drop

- Direct JETv3 import paths and styling details.
- Contribution-owned dialog React.

## Adapted spec shape

```ts
type OperationDialogViewModel = {
  open: boolean
  title: string
  description?: string
  running: boolean
  logs: OperationLogEntry[]
  progress?: { value?: number | null; max?: number; label?: string }
  errorMessage?: string | null
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog]]
- [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
