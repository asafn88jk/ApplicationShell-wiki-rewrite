---
id: resource-semantic-codemirror-state-view-core
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: local-repo
sourcePath: materials/repos/codemirror6/view/README.md
sourceVersion: ""
accessedDate: 2026-05-19
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeEditorHost.tsx
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeEditorHost.test.tsx
implementationDeps: []
testingDeps: []
---

# CodeMirror State View Core

## Purpose

Curate the minimum CodeMirror view/state facts needed by the shell code editor host.

## What to keep

- `EditorView` is the DOM editor component.
- A host creates an `EditorView` with a parent element, document text, and extensions.
- Extensions configure base setup, language support, read-only behavior, completion, lint, keymaps, and theme hooks.
- `view.dispatch` updates editor state.
- Shell host owns the editor lifecycle and maps editor updates to dirty state and command dispatch.

## What to drop

- Product language semantics.
- One-off product editor components.
- Direct contribution ownership of the DOM `EditorView` lifecycle.

## Adapted spec shape

```text
CodeEditorHost
  creates EditorView
  installs shell extensions
  installs contribution-selected language extension
  emits text change / cursor / selection / dirty state
  routes commands and issues through SemanticShell contracts
```

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md|code-editor-surface-contract]]
