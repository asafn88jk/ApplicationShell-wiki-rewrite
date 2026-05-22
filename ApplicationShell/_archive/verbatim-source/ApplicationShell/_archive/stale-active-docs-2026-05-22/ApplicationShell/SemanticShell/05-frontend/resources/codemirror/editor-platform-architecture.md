---
id: resource-semantic-codemirror-editor-platform-architecture
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/codemirror-implementation-pack/04_editor_platform_architecture.md
sourceVersion: ""
accessedDate: 2026-05-18
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/codeSurfaceProfiles.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.test.tsx
implementationDeps: []
testingDeps: []
---

# CodeMirror Editor Platform Architecture

## Purpose

Curate the code editor host shape for SemanticShell code surfaces.

## Source scope

One local CodeMirror implementation-pack chapter covering frontend editor platform architecture.

## What to keep

- One shell-owned CodeMirror host manages `EditorView` lifecycle.
- Profiles contribute language extensions, completions, diagnostics, hovers, and commands.
- Theme, read-only mode, diagnostics, status, extensions, and keymap are host concerns.
- Product-specific SQL completions belong in contribution profiles.

## What to drop

- Product-specific profile list as a required SemanticShell list.
- Any backend wording that implies product data ownership.

## Adapted spec shape

```ts
type CodeSurfaceProfile = {
  id: string
  languageExtensions: Extension[]
  completionProvider?: CompletionProvider
  diagnosticsProvider?: DiagnosticsProvider
  commands?: CodeEditorCommand[]
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact package names depend on the frontend workspace scaffold.
