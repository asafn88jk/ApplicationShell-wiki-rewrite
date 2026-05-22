---
id: module.ibmi-calcite-workbench.resource.calcite-view-graph
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
sourceMaterial:
  - materials/calcite-avatica-afsql-implementation-pack/08_relationship_overlay_to_calcite_and_jdbc_metadata.md
  - /home/anahum/git/JETv3/donors/graphtool/DATABASE_GRAPH_PLAN.md
  - /home/anahum/git/JETv3/donors/graphtool/GRAPH_PROJECTION_CONTRACT.md
  - /home/anahum/git/JETv3/donors/graphtool/examples/graph-instance/database-graph.json
---

# Calcite View Graph

The Calcite view graph is a bidirectional graph surface for virtual database schemas, SQL-visible objects, relationships, and SQL view dependencies.

It is modeled after the Graphtool database graph interaction pattern, but durable graph state lives in the virtual database working model. React Flow/Graphtool state is a projection and interaction layer.

## Projection Boundary

```text
virtual database working state
  -> graph projection
  -> user graph interaction
  -> declared command
  -> backend validation
  -> working state update
  -> graph reprojection
```

The graph must not persist semantic changes locally. It may keep viewport, node positions, selected node, expanded nodes, and other view preferences as layout/session state.

## Node Types

| Node type | Meaning | Editable in graph |
|---|---|---|
| `schema` | SQL schema namespace | no |
| `table` | SQL-visible table/source projection | limited by declared object commands |
| `view` | SQL-visible generated or saved SQL view | SQL edited through CodeMirror |
| `column` | Column row/handle inside table or view node | through table/editor surfaces, not free-form graph mutation |
| `note` | Optional annotation if enabled by a separate annotation contract | no in v1 |

Schema nodes are projected from SQL schema names. Object membership follows each object's SQL path.

## Schema Nodes

Schema nodes are not authored by drag gestures.

Rules:

- schema node label is the schema name
- schema color is edited through the schema editor, not by direct graph manipulation
- schema membership is derived from object schema path
- each SQL-visible object belongs to exactly one schema node
- dragging an object across schema boundaries has no semantic effect
- after an invalid cross-schema drag, the view returns the object to its previous projected position
- moving an object to another schema is a declared object command
- changing schema membership by drag gesture is disabled
- resizing, recoloring, and renaming schema nodes in the graph are disabled

SHACL or equivalent semantic validation enforces one-schema-membership and schema-path consistency.

## Edge Types

| Edge type | Meaning | Editable in graph |
|---|---|---|
| `relationship` | PK/FK/semantic relationship overlay | yes, through declared commands |
| `dependency` | SQL view dependency on table/view objects | no |

Relationship edges are model facts. Creating or deleting a relationship edge creates a command candidate that the backend validates before changing working state.

Dependency edges are derived from SQL view definitions. They update after SQL save/validate/reproject. A dependency edge cannot be dragged, flipped, deleted, or rewired in the graph. Its command affordance is `Open SQL definition`.

## Bidirectional Selection

Selection is shared with the `Virtual Databases` tree and Editor Area:

- selecting a schema node selects the schema in `Virtual Databases`
- selecting a table/view node selects the object in `Virtual Databases`
- selecting a column row selects the column object for inspector details
- selecting a relationship edge opens relationship details in the inspector
- selecting a dependency edge opens dependency details with an `Open SQL definition` action
- selecting an object in `Virtual Databases` focuses the matching graph node when the graph is visible

The Editor Area follows the active selection. A selected view object opens the CodeMirror SQL editor if it is editable, or a read-only definition/details surface if it is generated or locked.

## Commands

Routine graph commands must have visible toolbar/icon access and may also appear in context menus.

Required commands:

- focus selected object
- open SQL definition
- add SQL view
- rename SQL object
- delete SQL object
- compile snapshot
- validate graph
- add relationship
- delete relationship
- edit relationship
- auto-arrange schema
- auto-arrange graph

Commands disabled by the selected object state must show explicit disabled reasons.

## Inspector And Panel Use

Inspector:

- selected schema node: schema name, color editor, object counts, validation issues
- selected table/view node with no child focus: SQL object context
- selected column row: type, nullability, key participation, and L1 text expression policy when relevant
- selected relationship edge: column mapping, cardinality, validation state, JDBC metadata exposure
- selected dependency edge: dependent view, referenced object, SQL location when available

Detailed inspector context rules are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/inspector-contexts|Inspector Contexts]].

Panel:

- graph validation results
- SQL validation results
- query preview results
- snapshot compilation progress
- diagnostics and health details

The graph surface does not contain connection profiles, sidecars, jobs, diagnostics, or health as nodes.

## Visual Rules

- Use compact database-style nodes with column rows.
- Show PK/FK markers on column rows.
- Show relationship handles on compatible column rows.
- Show relationship cardinality near relationship edges.
- Show dependency edges with a distinct read-only style.
- Show invalid graph objects with error icon/color.
- Show working-only objects with the same blue text rule used by the `Virtual Databases` tree.
- Do not use cards as the graph surface layout.

## Validation

Required validation:

- no object appears in more than one schema node
- object schema path matches projected schema node
- cross-schema drag does not change working state
- relationship endpoints exist
- relationship endpoint columns are compatible
- relationship edge mutation produces declared command candidates
- dependency edges match parsed SQL references
- dependency edges are read-only in graph
- generated Avatica/JDBC relationship metadata remains consistent with accepted relationship overlays
