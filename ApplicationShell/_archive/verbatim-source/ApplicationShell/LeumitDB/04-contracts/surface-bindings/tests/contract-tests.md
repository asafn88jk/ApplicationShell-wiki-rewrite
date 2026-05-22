---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Surface Bindings Contract Tests

## Traceability checks

- TEST-surface-bindings-valid-manifest: Covers REQ-surface-bindings-manifest-shape, REQ-surface-bindings-one-node-one-surface-set, and AC-surface-bindings-valid-manifest by validating `examples/valid-surface-bindings.json`.
- TEST-surface-bindings-unique-bindings: Covers REQ-surface-bindings-one-node-one-surface-set and AC-surface-bindings-unique-bindings by checking unique binding ids and valid per-node variant groups.
- TEST-surface-bindings-command-drift: Covers REQ-surface-bindings-command-alignment and AC-surface-bindings-command-drift-rejected by expecting `examples/invalid-command-bar-context-menu-drift.json` to fail validation.
- TEST-surface-bindings-secondary-retention: Covers REQ-surface-bindings-secondary-selection and AC-surface-bindings-secondary-retention-rejected by expecting `examples/invalid-secondary-selection-retained.json` to fail validation.
- TEST-surface-bindings-secondary-examples: Covers REQ-surface-bindings-secondary-selection and AC-surface-bindings-secondary-examples by validating the metadata graph and SQL code secondary selection examples.

## Registry checks

1. Validate `examples/valid-surface-bindings.json` with `schemas/surface-binding-manifest.schema.json`.
2. Assert each LeumitDB node kind appears in exactly one `surfaceSetId`; multiple bindings for that node kind are allowed only as variants of that set.
3. Assert each `bindingId` is unique and each node class default/variant binding resolves.
4. Assert each `surfaceKind` resolves to a SemanticShell surface host.

## Command alignment checks

1. For every binding, assert `commands.contextMenu` and `commands.commandBar` contain the same command ids for selected-node actions.
2. Reject `examples/invalid-command-bar-context-menu-drift.json` because the editor command bar omits selected-node commands.

## Secondary selection checks

1. Every binding declares `selection.clearsSecondaryOnPrimaryChange: true`; every variant group clears secondary selection on variant change unless it declares a mapping.
2. Reject `examples/invalid-secondary-selection-retained.json`.
3. For every SecondarySideBar registration in [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]], assert `targetKind` appears in the matching `selection.secondaryTargetKinds` list.
4. Assert form/table/code/graph surfaces emit secondary selections with the active `bindingId`/variant id and no stale primary or secondary selection.
