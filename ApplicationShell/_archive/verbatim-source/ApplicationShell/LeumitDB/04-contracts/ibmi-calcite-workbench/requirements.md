---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB IBM i Calcite Workbench Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec|LeumitDB IBM i Calcite Workbench Spec]].

## Requirements

- REQ-ibmi-workbench-package-boundary: The workbench calls the virtual DB package through declared commands/providers.
- REQ-ibmi-workbench-command-inventory: Commands use the ids, command classes, targets, invocation sources, disabled-state reasons, result targets, changed resources, and event rules in the command inventory.
- REQ-ibmi-workbench-authoring-surfaces: The module contributes table, graph, and code editor authoring surfaces.
- REQ-ibmi-workbench-diagnostics-targets: Diagnostics target graph nodes/edges/handles, table rows/cells, editor ranges, and panel rows.
- REQ-ibmi-workbench-relationship-persistence: Relationship data persists in authored model artifacts, not graph-only state.
- REQ-ibmi-workbench-artifact-candidates: AI/external candidates can cover relationships, field names, transformations, and views.
- REQ-ibmi-workbench-vdb-tree: The Primary Side Bar tree is `Virtual Databases` and contains only virtual database, schema, and SQL-visible object nodes.
- REQ-ibmi-workbench-saved-query-view: A saved SQL query is a SQL-visible view object in a virtual database schema.
- REQ-ibmi-workbench-no-view-lifecycle-buckets: The workbench does not model saved SQL views with lifecycle buckets.
- REQ-ibmi-workbench-explicit-snapshot: Snapshot compilation is explicit and is not triggered by every save.
- REQ-ibmi-workbench-name-collision-forbidden: Saved SQL views cannot replace or shadow existing SQL-visible objects.
- REQ-ibmi-workbench-visible-object-commands: Routine virtual database, schema, and SQL object commands appear as visible icons in the tree or editor pane and may also appear in context menus.
- REQ-ibmi-workbench-selection-editor: The Editor Area follows the selected virtual database, schema, or SQL object and never shows stale object content.
- REQ-ibmi-workbench-panel-boundary: Query results, validation output, import progress, job progress, diagnostics, and health details use panels and do not become tree nodes.
- REQ-ibmi-workbench-inspector-boundary: The inspector is selection-scoped and does not own runtime/navigation trees.
- REQ-ibmi-workbench-inspector-contexts: Inspector context follows the inspector context resource and resolves object context when no child focus exists, child context when a declared child target is focused.
- REQ-ibmi-workbench-inspector-object-context: SQL object inspector context includes object-level facts such as identity, key fields, relationships, source references, dependencies, commands, and validation summary.
- REQ-ibmi-workbench-inspector-column-context: Column inspector context includes mapping, source field references, type facts, key participation, suggestions, commands, and validation summary.
- REQ-ibmi-workbench-calcite-view-graph: The module contributes a Calcite view graph surface for virtual database schemas, SQL objects, relationship overlays, and SQL view dependencies.
- REQ-ibmi-workbench-graph-schema-nodes-readonly: Schema nodes project from SQL schema namespace and are not created, renamed, resized, recolored, or assigned object membership by graph gestures.
- REQ-ibmi-workbench-graph-cross-schema-drag-reverts: Dragging an object across schema boundaries has no semantic effect and returns the object to its previous projected position.
- REQ-ibmi-workbench-graph-relationship-edit: Relationship edges are editable only through declared backend commands.
- REQ-ibmi-workbench-graph-dependency-readonly: SQL dependency edges are derived from SQL definitions and are read-only in the graph.
- REQ-ibmi-workbench-graph-selection-sync: Selection syncs between the Calcite view graph, `Virtual Databases` tree, Editor Area, and inspector.
- REQ-ibmi-workbench-graph-shacl-schema-validation: SHACL or equivalent semantic validation enforces schema membership and graph relationship invariants.

## Acceptance Criteria

- AC-ibmi-workbench-command-handlers-package: Command handlers use the virtual DB package rather than frontend state.
- AC-ibmi-workbench-command-inventory-validation: A command contribution not listed in the inventory fails validation unless the inventory is updated in the same change.
- AC-ibmi-workbench-table-diagnostics: Table editor mappings validate row/cell diagnostics.
- AC-ibmi-workbench-graph-command-candidates: Graph relationship gestures become backend command candidates.
- AC-ibmi-workbench-sql-command-path: SQL editor validates/runs through declared commands.
- AC-ibmi-workbench-connect-progress: Connect and metadata fetch expose operation/job progress.
- AC-ibmi-workbench-vdb-tree-clean: Connection profiles, sidecars, jobs, diagnostics, health, and publish status do not appear inside the `Virtual Databases` tree.
- AC-ibmi-workbench-saved-view-visible-after-snapshot: A saved SQL view appears in Avatica JDBC metadata only after explicit snapshot compilation and activation.
- AC-ibmi-workbench-routine-command-visible: A routine context-menu command for a selected SQL object has a matching visible icon entry point in the tree or editor pane.
- AC-ibmi-workbench-editor-selection-change: Changing selection from one SQL object to another replaces the editor target.
- AC-ibmi-workbench-inspector-child-focus: Focusing a column switches the inspector from SQL object context to column context and clearing focus returns it to object context.
- AC-ibmi-workbench-inspector-no-stale-child: Selecting a different SQL object clears the previous column/edge/editor-range context.
- AC-ibmi-workbench-graph-cross-schema-drag-reverts: Dragging an object from one schema node to another returns it to its prior projected position and does not change working state.
- AC-ibmi-workbench-graph-dependency-edge-disabled: A dependency edge cannot be rewired or deleted in the graph and exposes an `Open SQL definition` action.
- AC-ibmi-workbench-graph-relationship-command: Creating or deleting a relationship edge dispatches a declared command and waits for backend validation before reprojection.
