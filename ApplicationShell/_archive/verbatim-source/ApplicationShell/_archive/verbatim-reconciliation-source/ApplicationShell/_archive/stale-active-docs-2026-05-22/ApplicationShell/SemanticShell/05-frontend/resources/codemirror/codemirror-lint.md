---
id: resource-semantic-codemirror-lint
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: local-repo
sourcePath: materials/repos/codemirror6/lint/README.md
sourceVersion: ""
accessedDate: 2026-05-19
relatedSpecs:
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/IssueProviderRegistry.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/IssueProviderRegistry.test.ts
implementationDeps: []
testingDeps: []
---

# CodeMirror Lint

## Purpose

Curate lint integration for code-range issue rendering.

## What to keep

- Lint support is installed through CodeMirror extensions.
- Shell maps product validation/compile issues into code-range markers.
- Blocking issues also appear in the editor-top banner.
- Contribution issue providers return normalized issues; shell renders them.

## What to drop

- Standalone diagnostics panes.
- Product-specific rule ids in SemanticShell.

## Adapted spec shape

```text
issue provider output
  severity
  message
  code
  range
  optional command target

shell output
  CodeMirror marker
  secondary selection target
  editor-top blocking banner for blocking errors
```

## Use in specs

- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md|code-editor-surface-contract]]
