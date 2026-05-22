---
id: editor-surface-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Editor Surface Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec.md]].

## Requirements

- REQ-editor-surface-binding-envelope: Editor surface bindings require `contractVersion`, `id`, `surfaceKind`, `nodeKinds`, `load`, `modelTemplate`, and `changeHandling`.
- REQ-editor-surface-kind-registry: `surfaceKind` is limited to `form-details`, `table`, `code`, or `graph`.
- REQ-editor-surface-command-change-handling: Command-mode changes require explicit validation and apply command identifiers as declared by the schema and examples.
- REQ-editor-surface-shell-owned-hosts: Bindings target shell-owned surface hosts, routing, selection plumbing, overlays, and shared primitives; contributions provide metadata and narrow adapters.
- REQ-editor-surface-gaps-preserved: Schema runner, generated TypeScript layout, and cross-pack startup order remain open gaps.

## Acceptance Criteria

- AC-editor-surface-valid-binding-accepted: `generated-surface.valid.json` validates against `editor-surface-binding.schema.json`.
- AC-editor-surface-invalid-binding-rejected: `generated-surface.invalid.json` fails for invalid id, surface kind, node-kind list, loader kind, model template, and command change handling.
- AC-editor-surface-command-change-ids-required: Command-mode surface changes are rejected unless both validation and apply command identifiers are present.
- AC-editor-surface-shell-slot-targets-only: Surface templates bind to shell slots instead of unmanaged panes.

- REQ-editor-surface-variant-set: A selected node may expose a declared editor surface set with one default variant and optional alternate variants; only one variant is active at a time.
- REQ-editor-surface-secondary-per-variant: Secondary content is resolved for the active surface variant and clears on variant change unless an explicit mapping exists.
