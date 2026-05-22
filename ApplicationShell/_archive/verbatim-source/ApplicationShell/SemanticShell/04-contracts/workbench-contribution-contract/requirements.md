---
id: workbench-contribution-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Workbench Contribution Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec.md]].

## Requirements

- REQ-workbench-contribution-manifest: Contribution manifests require manifest version, id, label, activities, node classes, surface bindings, and commands.
- REQ-workbench-contribution-optional-bindings: Contribution manifests may declare UI bindings, render adapters, panel tabs, secondary content, and settings through the declared schema fields.
- REQ-workbench-contribution-reference-integrity: Startup validation fails for duplicate ids, missing activity references, missing command references, or missing surface bindings.
- REQ-workbench-contribution-shell-frame-boundary: Contributions cannot declare new shell frame regions or unmanaged panes.
- REQ-workbench-contribution-render-adapter-boundary: Render adapters are narrow and bind to shell-owned surface hosts.

## Acceptance Criteria

- AC-workbench-contribution-valid-manifest-accepted: `contribution-manifest.valid.yaml` validates against `contribution-manifest.schema.json`.
- AC-workbench-contribution-invalid-manifest-rejected: `contribution-manifest.invalid.yaml` fails for invalid ids, labels, activity list, surface binding list, command list, and extra region declarations.
- AC-workbench-contribution-valid-custom-renderer-accepted: `custom-renderer.valid.yaml` validates against `contribution-manifest.schema.json`.
- AC-workbench-contribution-invalid-custom-renderer-rejected: `custom-renderer.invalid.yaml` fails for invalid render adapter kind, component reference, surface bindings, and unmanaged region declaration.
- AC-workbench-contribution-reference-integrity-enforced: Duplicate ids and missing references fail startup validation.
