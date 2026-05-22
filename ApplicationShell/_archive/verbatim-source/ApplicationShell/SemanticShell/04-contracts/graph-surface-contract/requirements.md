---
id: graph-surface-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Graph Surface Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec.md]].

## Requirements

- REQ-graph-surface-envelope: Graph surface envelopes contain `instance`, `session`, and `change` entries validated by their paired schemas.
- REQ-graph-surface-instance-shape: Graph instances require contract version, graph ids, graph type, title, schema id/version, mode capabilities, nodes, edges, and layout.
- REQ-graph-surface-session-state: Graph session state records runtime graph mode and selected node/edge ids without directly writing saved data.
- REQ-graph-surface-change-separation: Layout changes and authoring changes remain separate change kinds.
- REQ-graph-surface-adapter-boundary: Render adapters receive graph node or edge props only and cannot create shell regions.

## Acceptance Criteria

- AC-graph-surface-valid-envelope-accepted: `graph-surface.valid.json` validates against `graph-surface-envelope.schema.json`.
- AC-graph-surface-invalid-envelope-rejected: `graph-surface.invalid.json` fails for invalid mode, ids, version, node, edge, layout, session, and change constraints.
- AC-graph-surface-subschemas-accepted: The valid example `instance`, `session`, and `change` sections validate against their individual schemas.
- AC-graph-surface-runtime-state-not-saved-data: Session state remains runtime state and does not directly write saved data.
