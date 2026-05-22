---
id: resource-semantic-codemirror-autocomplete
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: local-repo
sourcePath: materials/repos/codemirror6/autocomplete/README.md
sourceVersion: ""
accessedDate: 2026-05-19
relatedSpecs:
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CompletionProviderRegistry.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CompletionProviderRegistry.test.ts
implementationDeps: []
testingDeps: []
---

# CodeMirror Autocomplete

## Purpose

Curate autocomplete usage for SemanticShell completion provider contracts.

## What to keep

- Autocomplete is installed as a CodeMirror extension.
- A language or host may provide custom completion sources.
- Shell owns provider invocation and cancellation/error routing.
- Contributions own the domain-specific options, such as SQL symbols or Java function API symbols.

## What to drop

- Static completion lists in shell specs.
- Product-specific completion endpoints in SemanticShell.

## Adapted spec shape

```text
completion request
  document id
  language id
  cursor position
  prefix/context
  primary selection

completion response
  replacement range
  options(label, detail, kind, info optional)
```

## Use in specs

- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md|code-editor-surface-contract]]
