---
id: module.ibmi-calcite-workbench.resource.inspector-contexts
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
dependsOn:
  - platform.frontend-shell
  - module.ibmi-calcite-workbench.resource.command-inventory
---

# IBM i Calcite Workbench Inspector Contexts

The inspector is context-sensitive but not ambiguous. It shows exactly one context at a time:

- object context when no child focus exists
- child context when a field, column, relationship edge, dependency edge, editor range, or table row is focused

The inspector context is derived from the active selection path.

## Selection Path

```ts
type InspectorSelectionPath = {
  root: 'ibmi-calcite-workbench'
  virtualDatabaseId?: string
  schemaId?: string
  objectId?: string
  child?:
    | { kind: 'column'; columnId: string }
    | { kind: 'sourceField'; fieldId: string }
    | { kind: 'relationship'; relationshipId: string }
    | { kind: 'dependency'; dependencyId: string }
    | { kind: 'editorRange'; documentId: string; rangeId: string }
    | { kind: 'tableRow'; tableId: string; rowId: string }
}
```

Context resolution:

```text
selection path has child -> child context
selection path has objectId only -> object context
selection path has schemaId only -> schema context
selection path has virtualDatabaseId only -> virtual database context
no compatible path -> no inspector contribution
```

The child context must show a breadcrumb or compact header identifying the parent object. It does not replace the selected object in the `Virtual Databases` tree unless the child is also a tree node.

## Object Context

Object context appears when a virtual database, schema, SQL object, or graph node is selected and no child focus exists.

### Virtual Database Context

Purpose: summarize the working virtual database and active snapshot state.

Required sections:

- identity: virtual database id, display name
- active snapshot: id, created time, status, Avatica exposure
- working state: changed object count, invalid object count
- commands: validate working state, compile snapshot, activate snapshot when applicable
- validation summary

### Schema Context

Purpose: edit schema metadata and summarize contained SQL objects.

Required sections:

- identity: schema name
- schema display color
- object counts by kind
- invalid/changed object count
- commands: rename schema, set color, validate schema, create SQL view, delete empty schema
- validation summary

Schema name and color are edited here or in the schema editor. The graph cannot rename or recolor schema nodes.

### SQL Object Context

Purpose: summarize a SQL-visible object.

Required sections:

- identity: schema, object name, object type
- source references: L0 import result ids or generated source references when available
- key fields: primary key, unique keys, important business keys when declared
- relationships: incoming and outgoing relationships
- dependencies: objects this object reads and objects that read this object
- columns summary
- commands: open definition, rename, move to schema, validate, preview query, delete when allowed
- validation summary

Examples of object-level facts include key fields, relationship counts, source object names, L0/native names, member policy, and active snapshot visibility. The exact sections vary by object type, but they remain object-level facts.

## Child Context

Child context appears when focus is inside an object.

### Column Context

Purpose: inspect and edit mapping and overlay facts for one exposed column.

Required sections:

- identity: column name, parent SQL object, ordinal
- source field references: native field names, record format, file/library when available
- type facts: source SQL type, Calcite type, nullability, length/precision/scale, and L1 text expression policy when relevant
- mapping: source field mapping, expression, transform/unpack policy, aggregation policy when applicable
- key participation: PK, unique, FK, relationship endpoint participation
- commands: update mapping, suggest mapping, suggest function/transform, validate column, open source field, open relationship
- validation summary

Field/column mapping edits dispatch declared commands. The inspector does not mutate local state directly.

### Relationship Context

Purpose: inspect and edit one relationship overlay.

Required sections:

- identity: relationship id/name
- source endpoint: object, column
- target endpoint: object, column
- cardinality and optionality
- compatibility validation
- JDBC metadata exposure status
- commands: update relationship, delete relationship, validate relationship

### Dependency Context

Purpose: inspect a SQL-derived dependency edge.

Required sections:

- dependent view
- referenced object
- SQL source/range when available
- dependency kind
- validation status
- command: open SQL definition

Dependency context is read-only. To change it, edit the SQL definition.

### Editor Range Context

Purpose: explain diagnostics or semantic information for the focused editor range.

Required sections:

- document id
- range
- diagnostic or semantic item
- related SQL object or column when available
- commands: open related object, apply fix when a declared fix command exists

## Context Switching Rules

- Focusing a column row in a graph node, table editor, or SQL object details switches inspector to column context.
- Clearing child focus returns inspector to object context.
- Selecting another object replaces both object and child context.
- Selecting a dependency edge switches to dependency context.
- Selecting a relationship edge switches to relationship context.
- Editor cursor movement switches inspector context only when the editor profile emits a declared semantic focus target.

## Boundary Rules

- The inspector never contains the `Virtual Databases` tree.
- The inspector never owns connection profile navigation.
- The inspector never owns job, health, diagnostics, or sidecar navigation.
- The inspector never displays stale child context after parent selection changes.
- Inspector commands use the command inventory.
- Inspector edits dispatch commands; they do not mutate backend state directly.
