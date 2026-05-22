---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# UI Bindings Contract Tests

## Traceability checks

- TEST-ui-bindings-valid-manifest: Covers REQ-ui-bindings-manifest-shape and AC-ui-bindings-valid-manifest by validating `examples/valid-ui-bindings.json`.
- TEST-ui-bindings-reference-resolution: Covers REQ-ui-bindings-command-resolution and AC-ui-bindings-command-resolution by resolving command ids and surface binding ids.
- TEST-ui-bindings-context-menu-drift: Covers REQ-ui-bindings-command-placement and AC-ui-bindings-missing-context-menu-rejected by expecting `examples/invalid-missing-context-menu-command.json` to fail validation.
- TEST-ui-bindings-secondary-target: Covers REQ-ui-bindings-secondary-sidebar and AC-ui-bindings-secondary-target-rejected by expecting `examples/invalid-secondary-binding-target.json` to fail validation.
- TEST-ui-bindings-settings-overlay: Covers REQ-ui-bindings-settings-overlay and AC-ui-bindings-settings-absent by checking settings/modal content is absent from toolbar, menu, and secondary registrations.

## Schema and registry checks

1. Validate `examples/valid-ui-bindings.json` with `schemas/ui-binding-manifest.schema.json`.
2. Assert every `commandId` resolves in [[ApplicationShell/LeumitDB/04-contracts/commands]].
3. Assert every `surfaceBindingId` resolves in [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]].
4. Assert all primitives resolve in the SemanticShell UI primitive registry.

## Command placement checks

1. For selected-node actions, assert every command shown in a surface command bar has a matching context menu binding for the same `surfaceBindingId`.
2. Reject `examples/invalid-missing-context-menu-command.json`.
3. Assert management refresh/start behavior uses declared commands only; a status polling action must be added to [[ApplicationShell/LeumitDB/04-contracts/commands]] before binding.

## SecondarySideBar checks

1. Assert every `secondaryContent[*].targetKind` is listed by the matching surface binding secondary target list.
2. Reject `examples/invalid-secondary-binding-target.json`.
3. Assert secondary content is cleared when the active primary selection changes.
4. Assert settings/modal content is absent from activity toolbar, surface toolbar, context menu, and secondary content registrations.
