---
id: module.ibmi-calcite-workbench.resource.command-inventory
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
dependsOn:
  - platform.command-runtime
  - platform.frontend-shell
---

# IBM i Calcite Workbench Command Inventory

This inventory defines the command vocabulary for the IBM i Calcite workbench. Implementation agents must not invent command ids, command targets, invocation sources, result targets, or mutation semantics.

## Command Classes

| Class | Meaning | Runtime |
|---|---|---|
| `shell` | Navigation, focus, selection, panel, inspector, or editor routing. No backend mutation. | Shell command dispatcher |
| `preview` | Backend validation, explanation, or preview without durable mutation. | Command runtime preview |
| `apply` | Backend durable working-state mutation. | Command runtime apply |
| `operation` | Foreground long-running command tied to current user context. | Command runtime operation |
| `job` | Durable/background/history-worthy work. | Command runtime async job |

Shell commands are still declared commands. They are not backend commands and they do not create snapshots.

## Invocation Sources

Allowed source ids:

```text
topBar
treeToolbar
treeContextMenu
editorToolbar
editorContextMenu
graphToolbar
graphContextMenu
inspectorToolbar
panelRow
dialogPrimary
commandMenu
```

Routine object commands must have a visible toolbar/icon source in addition to any context menu source.

## Result Targets

Allowed result targets:

```text
selection
editor
inspector
panel.validation
panel.queryResults
panel.jobs
panel.diagnostics
panel.health
dialog
toast
treeRefresh
graphRefresh
```

## Target Types

```text
ibmi.connectionProfile
ibmi.metadataImportScope
ibmi.metadataSnapshot
vdb.virtualDatabase
vdb.snapshot
vdb.schema
vdb.sqlObject
vdb.sqlView
vdb.column
vdb.sourceField
vdb.relationship
graph.node
graph.edge
editor.document
panel.row
```

## Virtual Database Commands

| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| `commands.ibmi.vdb.open` | shell | `vdb.virtualDatabase` | `treeToolbar`, `treeContextMenu`, `commandMenu` | `editor`, `inspector`, `selection` | no |
| `commands.ibmi.vdb.create` | apply | none | `treeToolbar`, `commandMenu` | `editor`, `treeRefresh`, `toast` | creates working virtual database; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.vdb.rename` | apply | `vdb.virtualDatabase` | `treeToolbar`, `treeContextMenu`, `inspectorToolbar` | `treeRefresh`, `editor`, `toast` | renames working virtual database; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.vdb.delete` | apply | `vdb.virtualDatabase` | `treeContextMenu`, `inspectorToolbar` | `treeRefresh`, `toast` | deletes working virtual database after confirmation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.vdb.saveState` | apply | `vdb.virtualDatabase` | `editorToolbar`, `commandMenu` | `editor`, `treeRefresh`, `graphRefresh`, `toast` | saves working virtual database state; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.vdb.validateWorkingState` | preview | `vdb.virtualDatabase` | `treeToolbar`, `editorToolbar`, `graphToolbar`, `commandMenu` | `panel.validation`, `inspector` | no |
| `commands.ibmi.vdb.compileSnapshot` | operation | `vdb.virtualDatabase` | `treeToolbar`, `editorToolbar`, `commandMenu` | `panel.jobs`, `panel.validation`, `treeRefresh`, `graphRefresh`, `toast` | builds immutable snapshot; activates only when `activateAfterCompile=true`; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.vdb.activateSnapshot` | apply | `vdb.snapshot` | `inspectorToolbar`, `commandMenu` | `treeRefresh`, `graphRefresh`, `toast` | sets active snapshot; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |

`compileSnapshot` is explicit. Save commands do not invoke it.

## Schema Commands

| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| `commands.ibmi.schema.open` | shell | `vdb.schema` | `treeToolbar`, `treeContextMenu`, `graphContextMenu`, `commandMenu` | `editor`, `inspector`, `selection` | no |
| `commands.ibmi.schema.create` | apply | `vdb.virtualDatabase` | `treeToolbar`, `editorToolbar`, `commandMenu` | `editor`, `treeRefresh`, `graphRefresh`, `toast` | creates schema in working state; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.schema.rename` | apply | `vdb.schema` | `treeToolbar`, `treeContextMenu`, `inspectorToolbar` | `treeRefresh`, `graphRefresh`, `editor`, `toast` | renames schema after collision validation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.schema.setColor` | apply | `vdb.schema` | `inspectorToolbar`, `editorToolbar` | `treeRefresh`, `graphRefresh`, `toast` | updates schema display color in working state; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.schema.delete` | apply | `vdb.schema` | `treeContextMenu`, `inspectorToolbar` | `treeRefresh`, `graphRefresh`, `toast` | deletes empty schema after confirmation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.schema.validate` | preview | `vdb.schema` | `editorToolbar`, `inspectorToolbar`, `graphToolbar` | `panel.validation`, `inspector` | no |

Schema name and color are edited through schema editor/inspector commands. The graph cannot rename or recolor schema nodes directly.

## SQL Object And SQL View Commands

| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| `commands.ibmi.sqlObject.open` | shell | `vdb.sqlObject` | `treeToolbar`, `treeContextMenu`, `graphContextMenu`, `commandMenu` | `editor`, `inspector`, `selection` | no |
| `commands.ibmi.sqlView.create` | apply | `vdb.schema` | `treeToolbar`, `editorToolbar`, `graphToolbar`, `commandMenu` | `editor`, `treeRefresh`, `graphRefresh`, `toast` | creates SQL-visible view in working state; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.sqlView.save` | apply | `vdb.sqlView` | `editorToolbar`, `commandMenu` | `editor`, `treeRefresh`, `graphRefresh`, `toast` | saves SQL text and view metadata to working state; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.sqlView.rename` | apply | `vdb.sqlView` | `treeToolbar`, `treeContextMenu`, `editorToolbar`, `inspectorToolbar` | `editor`, `treeRefresh`, `graphRefresh`, `toast` | renames view after collision validation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.sqlView.moveToSchema` | apply | `vdb.sqlView` | `editorToolbar`, `inspectorToolbar`, `commandMenu` | `editor`, `treeRefresh`, `graphRefresh`, `toast` | changes schema path after collision validation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.sqlView.delete` | apply | `vdb.sqlView` | `treeContextMenu`, `editorToolbar`, `inspectorToolbar` | `treeRefresh`, `graphRefresh`, `toast` | deletes view from working state after confirmation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.sqlView.validate` | preview | `vdb.sqlView` | `editorToolbar`, `editorContextMenu`, `graphToolbar`, `commandMenu` | `panel.validation`, `editor`, `inspector` | no |
| `commands.ibmi.sqlView.previewQuery` | operation | `vdb.sqlView` or `editor.document` | `editorToolbar`, `editorContextMenu`, `commandMenu` | `panel.queryResults`, `panel.validation` | no; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.sqlView.explain` | preview | `vdb.sqlView` or `editor.document` | `editorToolbar`, `commandMenu` | `panel.validation`, `inspector` | no |
| `commands.ibmi.sqlView.openDefinition` | shell | `vdb.sqlView` or `graph.edge` | `graphToolbar`, `graphContextMenu`, `inspectorToolbar`, `commandMenu` | `editor`, `selection` | no |

Name collision is forbidden for all SQL-visible objects in the same schema. `moveToSchema` is the only v1 command that changes schema membership; dragging graph nodes across schema boundaries does not call this command.

## Column Mapping Commands

| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| `commands.ibmi.column.open` | shell | `vdb.column` | `inspectorToolbar`, `graphContextMenu`, `commandMenu` | `inspector`, `selection` | no |
| `commands.ibmi.column.updateMapping` | apply | `vdb.column` | `inspectorToolbar`, `commandMenu` | `inspector`, `treeRefresh`, `graphRefresh`, `toast` | updates column mapping in working state; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.column.validate` | preview | `vdb.column` | `inspectorToolbar`, `commandMenu` | `panel.validation`, `inspector` | no |
| `commands.ibmi.column.suggestMapping` | operation | `vdb.column` | `inspectorToolbar`, `commandMenu` | `inspector`, `panel.validation` | no direct mutation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.column.suggestFunction` | operation | `vdb.column` | `inspectorToolbar`, `commandMenu` | `inspector`, `panel.validation` | no direct mutation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.sourceField.open` | shell | `vdb.sourceField` | `inspectorToolbar`, `commandMenu` | `inspector`, `selection` | no |

Suggestion commands return candidates. Applying a candidate uses `commands.ibmi.column.updateMapping`.

## Relationship Commands

| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| `commands.ibmi.relationship.open` | shell | `vdb.relationship` or `graph.edge` | `graphToolbar`, `graphContextMenu`, `inspectorToolbar`, `commandMenu` | `inspector`, `selection` | no |
| `commands.ibmi.relationship.create` | apply | `vdb.column` pair or `graph.edge` candidate | `graphToolbar`, `graphContextMenu`, `inspectorToolbar` | `graphRefresh`, `inspector`, `panel.validation`, `toast` | creates relationship overlay after validation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.relationship.update` | apply | `vdb.relationship` | `graphToolbar`, `graphContextMenu`, `inspectorToolbar` | `graphRefresh`, `inspector`, `panel.validation`, `toast` | updates relationship metadata; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.relationship.delete` | apply | `vdb.relationship` or `graph.edge` | `graphToolbar`, `graphContextMenu`, `inspectorToolbar` | `graphRefresh`, `panel.validation`, `toast` | deletes relationship overlay after confirmation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.relationship.validate` | preview | `vdb.relationship` or relationship candidate | `graphToolbar`, `inspectorToolbar`, `commandMenu` | `panel.validation`, `inspector` | no |

Relationship commands are valid only for relationship overlay edges. SQL dependency edges cannot call relationship update/delete commands.

## Calcite View Graph Commands

| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| `commands.ibmi.graph.open` | shell | `vdb.virtualDatabase` | `treeToolbar`, `editorToolbar`, `commandMenu` | `editor`, `selection` | no |
| `commands.ibmi.graph.focusObject` | shell | `vdb.sqlObject` or `graph.node` | `treeToolbar`, `graphToolbar`, `commandMenu` | `selection`, `editor`, `inspector` | no |
| `commands.ibmi.graph.validate` | preview | graph projection | `graphToolbar`, `commandMenu` | `panel.validation`, `graphRefresh` | no |
| `commands.ibmi.graph.autoArrange` | shell | graph projection | `graphToolbar`, `commandMenu` | `graphRefresh` | layout preference only |
| `commands.ibmi.graph.autoArrangeSchema` | shell | `vdb.schema` or `graph.node` | `graphToolbar`, `graphContextMenu`, `inspectorToolbar` | `graphRefresh` | layout preference only |
| `commands.ibmi.graph.saveLayout` | apply | graph projection | `graphToolbar`, `commandMenu` | `graphRefresh`, `toast` | saves layout preferences only; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.graph.resetLayout` | apply | graph projection | `graphToolbar`, `commandMenu` | `graphRefresh`, `toast` | clears layout preferences only; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |

Layout commands never change SQL schema membership, relationship overlays, SQL definitions, or snapshot contents.

## Metadata And Connection Commands

Connection profiles are not virtual database tree nodes, but the workbench still owns connection and import commands.

| Command id | Class | Target | Invocation sources | Result target | Mutation |
|---|---|---|---|---|---|
| `commands.ibmi.connection.test` | operation | `ibmi.connectionProfile` | `dialogPrimary`, `commandMenu` | `panel.health`, `panel.diagnostics`, `toast` | no virtual database mutation; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.metadata.import` | job | `ibmi.metadataImportScope` | `dialogPrimary`, `commandMenu` | `panel.jobs`, `panel.diagnostics`, `toast` | creates L0 import result; semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job start |
| `commands.ibmi.metadata.validateSnapshot` | preview | `ibmi.metadataSnapshot` | `panelRow`, `commandMenu` | `panel.validation`, `panel.diagnostics` | no |
| `commands.ibmi.metadata.openSnapshot` | shell | `ibmi.metadataSnapshot` | `panelRow`, `commandMenu` | `inspector`, `panel.diagnostics` | no |

Metadata import is a `job` in v1. Small imports still use the job path so progress, cancellation, history, and diagnostics follow one contract.

## Disabled-State Requirements

Every command exposed in a toolbar or context menu must declare disabled-state reasons.

Required disabled reasons:

| Code | Meaning |
|---|---|
| `NO_SELECTION` | Command requires an active selection. |
| `WRONG_TARGET_TYPE` | Selected object type is unsupported. |
| `READ_ONLY_OBJECT` | Object is generated or locked for direct edit. |
| `INVALID_WORKING_STATE` | Working state has blocking validation issues. |
| `NAME_COLLISION` | Requested schema/object name already exists. |
| `ACTIVE_OPERATION` | A conflicting operation is running. |
| `NO_ACTIVE_SNAPSHOT` | Command requires an active snapshot. |
| `DEPENDENCY_EDGE_READ_ONLY` | SQL dependency edge must be changed by editing SQL. |
| `CROSS_SCHEMA_DRAG_DISABLED` | Graph drag cannot change schema membership. |

## Changed Resources

Backend mutation commands must declare changed resources.

Required changed resource types:

```text
ibmi.connectionState
ibmi.metadataSnapshot
vdb.virtualDatabase
vdb.snapshot
vdb.schema
vdb.sqlObject
vdb.sqlView
vdb.relationship
graph.calciteViewProjection
editor.sqlAuthoringContext
panel.validation
panel.queryResults
```

## Event Requirements

Backend commands emit normalized platform events only:

- long commands emit `operation.started`, `operation.updated`, and `operation.finished`
- metadata import emits `job.started`, `job.updated`, and `job.finished`
- validation failures emit `diagnostic.recorded` where useful
- successful mutations emit changed resources for query invalidation and projection refresh

The shell must not subscribe to JT400, JDBC, Calcite, Avatica, or sidecar-specific event names.
