---
id: resource-semantic-codemirror-java-language
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: local-repo
sourcePath: materials/repos/codemirror6/lang-java/README.md
sourceVersion: ""
accessedDate: 2026-05-19
relatedSpecs:
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md
  - ApplicationShell/LeumitDB/05-frontend/function-packs-ui.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/languages/java.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/languages/java.test.ts
implementationDeps: []
testingDeps: []
---

# CodeMirror Java Language

## Purpose

Curate the existing CodeMirror Java language package for admin Function Pack authoring.

## What to keep

- `@codemirror/lang-java` provides Java language support.
- The package exports `java()` as the language support extension factory.
- The package exports `javaLanguage` for lower-level language access if needed.
- SemanticShell can register `languageId: java` using `java()`.

## What to drop

- Shell-owned Java business rules.
- Java dependency/package policy UI.
- Product compile/publish logic in the shell host.

## Adapted spec shape

```text
SemanticShell language registry
  java -> @codemirror/lang-java java()

LeumitDB Function Pack provider
  Java completion/issue provider -> LeumitDB backend/function API
```

## Use in specs

- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md|code-editor-surface-contract]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]]
