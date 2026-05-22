---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Editor Platform Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/SemanticShell/05-frontend/editor-platform/spec|Editor Platform Spec]].

## Requirements

- REQ-editor-host-single-view: The host mounts one CodeMirror `EditorView` per editor surface instance and disposes it when the surface unmounts.
- REQ-editor-compartment-reconfigure: Profile, read-only, theme, bidi, and language changes reconfigure through compartments.
- REQ-editor-profile-registry: Editor behavior loads through profile contracts rather than feature-specific host forks.
- REQ-editor-text-generic: The platform ships a `text-generic` reference profile.
- REQ-editor-readonly-complete: Read-only mode sets both CodeMirror state and DOM editability.
- REQ-editor-diagnostics-normalized: Editor diagnostics use normalized ranges and do not expose raw Java stack traces as primary messages.
- REQ-editor-completion-cancellable: Async completion requests are cancellable and stale responses are ignored.
- REQ-editor-shell-owned-panels: Shell-wide diagnostics, jobs, health, and results render in shell panels, not CodeMirror-local panels.
- REQ-editor-explorer-single-hierarchy: Editor-adjacent explorers present one domain hierarchy and do not mix runtime plumbing nodes into that hierarchy.

## Acceptance Criteria

- AC-editor-host-single-view: Re-rendering an editor surface does not create a second `EditorView`.
- AC-editor-profile-switch: Switching profiles changes language behavior without remounting the shell surface.
- AC-editor-readonly-blocks: User typing and programmatic document changes through UI commands are blocked when read-only.
- AC-editor-stale-completion-ignored: A slower completion response for an older document version is ignored.
- AC-editor-diagnostic-location: A backend validation issue appears at the expected editor range.
- AC-editor-text-generic-loads: `text-generic` loads without any feature module present.
