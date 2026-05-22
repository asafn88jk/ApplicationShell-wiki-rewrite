---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/tests]]"
---

# LeumitDB IBM i Calcite Workbench Tests

Required test scenarios for [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec|LeumitDB IBM i Calcite Workbench Spec]].

- TEST-ibmi-workbench-command-package-boundary: Command handlers use the virtual DB package rather than frontend-owned state.
- TEST-ibmi-command-inventory-validation: Command contributions must match the command inventory.
- TEST-ibmi-command-disabled-reasons: Toolbar and context-menu commands expose declared disabled-state reasons.
- TEST-ibmi-command-changed-resources: Backend mutation commands return changed resources required by the inventory.
- TEST-ibmi-workbench-table-row-cell-diagnostics: Table editor mappings validate row/cell diagnostics.
- TEST-ibmi-workbench-graph-command-candidate: Graph relationship gestures become backend command candidates.
- TEST-ibmi-workbench-sql-declared-command: SQL editor validates/runs through declared commands.
- TEST-ibmi-workbench-operation-progress: Connect and metadata fetch expose operation/job progress.
- TEST-ibmi-workbench-e2e: Flow covers connect, fetch metadata, author relationship, preview, apply, query.
- TEST-ibmi-vdb-tree-clean: The `Virtual Databases` tree rejects connection profile, sidecar, job, diagnostic, health, and publish-status nodes.
- TEST-ibmi-saved-query-view: Saving SQL creates or updates a view object in the virtual database schema namespace.
- TEST-ibmi-explicit-snapshot: Saving SQL does not compile a snapshot until the compile command is dispatched.
- TEST-ibmi-name-collision: Creating a saved SQL view with an existing schema/object name is rejected.
- TEST-ibmi-routine-command-visible: Routine object commands exposed in context menus also appear as visible icon actions.
- TEST-ibmi-editor-selection-following: Selecting a different virtual database, schema, or SQL object changes the Editor Area target.
- TEST-ibmi-panel-boundary: Query results, validation, jobs, diagnostics, and health details render in panels, not the `Virtual Databases` tree.
- TEST-ibmi-inspector-boundary: Inspector content follows the active selection and does not contain independent runtime trees.
- TEST-ibmi-inspector-object-context: Selecting a SQL object with no child focus shows object context.
- TEST-ibmi-inspector-column-context: Focusing a column shows column context with parent object identified.
- TEST-ibmi-inspector-child-clear: Clearing child focus returns to object context, and changing parent selection clears stale child context.
- TEST-ibmi-calcite-view-graph-projection: Virtual database schemas project as schema nodes and SQL-visible objects project as table/view nodes.
- TEST-ibmi-graph-cross-schema-drag-reverts: Dragging an object into another schema node returns it to the previous projected position and leaves working state unchanged.
- TEST-ibmi-graph-schema-node-editor-only: Schema name and color can be changed only through the schema editor.
- TEST-ibmi-graph-relationship-command: Relationship edge creation/deletion dispatches declared commands and reprojects after backend validation.
- TEST-ibmi-graph-dependency-readonly: Dependency edges cannot be rewired/deleted and expose an `Open SQL definition` action.
- TEST-ibmi-graph-selection-sync: Selecting graph nodes/edges updates tree/editor/inspector selection, and tree selection focuses the matching graph node.
