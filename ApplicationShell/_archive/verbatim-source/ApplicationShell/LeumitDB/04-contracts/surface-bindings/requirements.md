---
id: leumitdb-surface-bindings-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Surface Bindings Requirements

These requirements trace the surface binding schema, examples, tests, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]. Exact React host component names, field-level model schemas, and graph layout persistence keys remain governed by [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/open-gaps]].

## Requirements

- REQ-surface-bindings-manifest-shape: `schemas/surface-binding-manifest.schema.json` requires `contractId: leumitdb.surface-bindings`, semantic `version`, and at least twelve bindings.
- REQ-surface-bindings-one-node-one-surface-set: Each LeumitDB node kind maps to exactly one editor surface set with one default variant and zero or more declared variants.
- REQ-surface-bindings-command-alignment: For selected-node actions, `commands.contextMenu` and `commands.commandBar` contain the same command ids for the binding.
- REQ-surface-bindings-secondary-selection: Surface bindings declare supported secondary target kinds and use `clearsSecondaryOnPrimaryChange: true`; variant groups use `clearsSecondaryOnVariantChange: true` unless they declare an explicit selection mapping.
- REQ-surface-bindings-model-io: Bindings declare model inputs and outputs such as primary selection, backend surface model, validation issues, command requests, dirty state, and secondary selection.
- REQ-surface-bindings-no-hidden-alternate-views: Extra views must be declared variants, explicit commands, Panel tabs, or secondary content, not undeclared editor bindings.

## Acceptance Criteria

- AC-surface-bindings-valid-manifest: `examples/valid-surface-bindings.json` validates with `schemas/surface-binding-manifest.schema.json`.
- AC-surface-bindings-unique-bindings: Each `bindingId` is unique; multiple bindings may share a `nodeKind` only when they declare the same `surfaceSetId` and unique `variantId`.
- AC-surface-bindings-command-drift-rejected: `examples/invalid-command-bar-context-menu-drift.json` is rejected because the editor command bar omits selected-node commands.
- AC-surface-bindings-secondary-retention-rejected: `examples/invalid-secondary-selection-retained.json` is rejected because secondary selection must clear on primary change.
- AC-surface-bindings-secondary-examples: The metadata graph and SQL code secondary selection examples match declared binding ids and target kinds.
