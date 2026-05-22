---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Node Classes Contract Tests

## Traceability checks

- TEST-node-classes-valid-manifest: Covers REQ-node-classes-manifest-shape and AC-node-classes-valid-manifest by validating `examples/valid-node-class-manifest.json`.
- TEST-node-classes-activity-trees: Covers REQ-node-classes-activity-ownership, REQ-node-classes-tree-node-kinds, and AC-node-classes-valid-activities by validating all valid activity examples.
- TEST-node-classes-settings-rejected: Covers REQ-node-classes-no-settings-nodes and AC-node-classes-settings-rejected by expecting `examples/invalid-settings-node.json` to fail validation.
- TEST-node-classes-metadata-input-rejected: Covers REQ-node-classes-metadata-input-properties and AC-node-classes-metadata-input-rejected by expecting `examples/invalid-metadata-input-tree-node.json` to fail validation.
- TEST-node-classes-reference-resolution: Covers REQ-node-classes-one-editor-surface and AC-node-classes-reference-resolution by resolving editor surface bindings and command ids.

## Startup manifest checks

1. Validate `examples/valid-node-class-manifest.json` with `schemas/node-class-manifest.schema.json`.
2. Assert every `nodeClasses[*].kind` is unique.
3. Assert every node class has exactly one `editorSurfaceSet` object.
4. Assert every default and variant binding id in `editorSurfaceSet` resolves in [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]].
5. Assert every `commandIds[*]` resolves in [[ApplicationShell/LeumitDB/04-contracts/commands]].

## Activity tree checks

1. Validate each `examples/valid-*-activity.json` with `schemas/activity-tree-node.schema.json`.
2. Reject `examples/invalid-settings-node.json`; Settings belong to OverlayHost/modal registration.
3. Reject `examples/invalid-metadata-input-tree-node.json`; metadata input SQL names are properties.
4. Assert metadata catalog schema namespace nodes do not contain another `schemaNamespace` child.
5. Assert `serverStatus`, `column`, `keyTuple`, `constraint`, `dependency`, `blockingIssue`, `index`, and `inputSqlName` never appear as activity tree node kinds.
