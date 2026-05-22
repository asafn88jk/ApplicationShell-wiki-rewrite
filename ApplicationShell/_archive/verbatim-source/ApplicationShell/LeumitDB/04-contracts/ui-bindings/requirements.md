---
id: leumitdb-ui-bindings-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB UI Bindings Requirements

These requirements trace the UI binding schema, examples, tests, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]]. Final labels, icons, shortcuts, E2E ids, management status refresh command, and delete confirmation copy remain governed by [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/open-gaps]].

## Requirements

- REQ-ui-bindings-manifest-shape: `schemas/ui-binding-manifest.schema.json` requires `contractId: leumitdb.ui-bindings`, semantic `version`, activity toolbar, surface toolbar, context menus, secondary content, and overlays.
- REQ-ui-bindings-shell-primitives: UI bindings reference shell primitive names and command ids; they do not own raw React component imports.
- REQ-ui-bindings-command-resolution: Every bound `commandId` resolves in the commands pack, and every `surfaceBindingId` resolves in the surface-bindings pack.
- REQ-ui-bindings-command-placement: The same command id is used in editor command bars, context menus, and E2E naming when it represents the same action.
- REQ-ui-bindings-secondary-sidebar: SecondarySideBar content follows secondary selection from the active content surface and only uses target kinds declared by that surface binding.
- REQ-ui-bindings-settings-overlay: Settings and modal content register through OverlayHost/modal flow, not activity toolbars, surface toolbars, context menus, secondary content, or explorer node bindings.

## Acceptance Criteria

- AC-ui-bindings-valid-manifest: `examples/valid-ui-bindings.json` validates with `schemas/ui-binding-manifest.schema.json`.
- AC-ui-bindings-command-resolution: Every bound command id resolves in the commands pack, and every bound surface id resolves in the surface-bindings pack.
- AC-ui-bindings-missing-context-menu-rejected: `examples/invalid-missing-context-menu-command.json` is rejected because selected-node command placement drift is invalid.
- AC-ui-bindings-secondary-target-rejected: `examples/invalid-secondary-binding-target.json` is rejected because the SecondarySideBar target is not declared by the matching surface binding.
- AC-ui-bindings-settings-absent: Settings/modal content is absent from activity toolbar, surface toolbar, context menu, and secondary content registrations.
