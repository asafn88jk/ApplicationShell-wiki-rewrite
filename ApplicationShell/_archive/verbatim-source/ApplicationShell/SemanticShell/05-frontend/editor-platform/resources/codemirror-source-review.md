---
id: platform.editor-platform.resource.codemirror-source-review
kind: spec-resource
status: draft
parent: platform.editor-platform
sourceMaterial:
  - materials/codemirror-implementation-pack/
  - /home/anahum/git/dev
---

# CodeMirror Source Review

Local CodeMirror source review confirms the editor platform should use CodeMirror's native extension architecture instead of wrapping editor behavior in ad hoc React state.

## Source Findings

- Use `EditorState`, `EditorView`, extensions, facets, state fields, and compartments for durable editor behavior.
- Mount the editor view once and reconfigure through compartments.
- Use both `EditorState.readOnly` and `EditorView.editable.of(false)` for read-only editor surfaces.
- Use change filters or transaction filters for protected/generated ranges.
- Use decorations for diagnostics and protected range rendering.
- Use async completion sources with cancellation and stale-result protection.
- Use `@codemirror/lint` diagnostics for editor-local issue presentation.
- Keep CodeMirror panels editor-local; shell-wide panels remain shell-owned.
- Bidi behavior belongs in profile capability and host wiring, not feature-specific DOM hacks.
- The LSP client package exists but is not required for v1.

## Platform Decision

The shell owns the editor surface lifecycle and regions. Feature modules contribute profiles and providers. The reusable editor host is shared by SQL, normalized HTML, generic text, and future language profiles.
