---
id: resource-semantic-codemirror-language-support
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: local-repo
sourcePath: materials/repos/codemirror6/language/README.md
sourceVersion: ""
accessedDate: 2026-05-19
relatedSpecs:
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeLanguageRegistry.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeLanguageRegistry.test.ts
implementationDeps: []
testingDeps: []
---

# CodeMirror Language Support

## Purpose

Curate language-extension facts for the reusable code editor surface.

## What to keep

- CodeMirror languages are extensions installed into the editor.
- Language support can carry indentation, folding, highlighting, bracket, and language-data behavior.
- Shell should select language by declared `languageId` and registry lookup.
- Contributions may register language provider factories, but the shell host installs them.

## What to drop

- Product-specific SQL symbol logic in the shell.
- Custom language implementation work unless a product explicitly needs it.

## Adapted spec shape

```ts
type CodeLanguageRegistration = {
  languageId: string
  extensionFactory: CodeLanguageExtensionFactory
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md|code-editor-surface-contract]]
