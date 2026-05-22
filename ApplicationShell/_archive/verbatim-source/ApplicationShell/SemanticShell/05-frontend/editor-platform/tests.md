---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/tests]]"
---

# Editor Platform Tests

Required tests for [[ApplicationShell/SemanticShell/05-frontend/editor-platform/spec|Editor Platform Spec]].

- TEST-editor-host-lifecycle: Mount, update, and unmount verify one `EditorView` instance and clean disposal.
- TEST-editor-compartment-reconfigure: Profile/theme/read-only changes update through compartments.
- TEST-editor-readonly: Read-only state blocks edits and sets DOM editability false.
- TEST-editor-diagnostics: Normalized diagnostics render at exact ranges.
- TEST-editor-completion-cancel: Stale async completion results do not replace current completions.
- TEST-editor-protected-ranges: Protected ranges reject edits and keep document text stable.
- TEST-editor-command-dispatch: Toolbar actions dispatch declared shell commands.
- TEST-editor-text-generic: Reference profile supports text editing, search, history, diagnostics, and shell theme tokens.
