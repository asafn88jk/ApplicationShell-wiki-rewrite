---
id: leumitdb-identity-reference-guidelines
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourcePath: ApplicationShell/LeumitDB/09-decisions/decision-log.md
implementationDeps: []
testingDeps: []
---

# Identity and Reference Guidelines

## What to keep

Keep the UUID/reference decisions from [[ApplicationShell/LeumitDB/09-decisions/decision-log]] in contract schemas, fixtures, UI descriptions, and backend specs.

## Positive rules

- Persisted LeumitDB authoring/domain records use UUIDs for identity and references.
- Natural names are display/import attributes only: SQL schema, SQL name, system name, object name, column name, labels, and titles.
- UI tree node ids, table row ids, graph node ids, and graph edge ids are projections over UUID-backed records.
- Generated runtime artifacts may denormalize names for Calcite, Avatica, JDBC metadata, runtime messages, and logs.
- View models may include resolved names, types, labels, and validation summaries for display.
- Saved relationship records store endpoint UUIDs and relationship-owned fields only.

## Negative rules

- Do not use SQL names as persisted object ids.
- Do not use column names as persisted column ids.
- Do not store referencing/referenced column names or types on saved relationship records.
- Do not use metadata set membership as relationship ownership.
- Do not expose an FK set as a user-facing activity/tree object.
- Do not rebind deleted/recreated IBM i objects by SQL name; recreated objects get new UUIDs.

## Layer split

| Layer | ID/reference rule |
|---|---|
| persisted domain records | UUID ids and UUID foreign-key references |
| import attributes | names retained as attributes, not references |
| UI projection | stable generated ids may wrap UUIDs, for example `metadataObject:{uuid}` |
| table/graph view models | may repeat resolved names and types for display |
| compiled runtime model | may denormalize generated schema/table/column names |
| logs/runtime messages | may include display names, never credentials |

## L0 relationship rule

L0 relationships belong to the global L0 metadata pool. Metadata sets project the subset whose endpoints are visible; they do not own relationship copies.

## L0 relationship direction

- `sourceObjectId` / `sourceColumnId` mean the referencing child side of the FK relationship.
- `targetObjectId` / `targetColumnId` mean the referenced parent side of the FK relationship.
- UI projections may show the relationship from either participating object, but saved data remains one directional record.
- Do not create a second converse record for the same table/column pairs. Validation must reject it.

## Runtime URL selectors

- External Avatica JDBC URLs may use published virtual database names and connection profile names because users type/select those values.
- Those URL path segments are selectors resolved in the authenticated user's scope. They are not persisted cross-record references.
- Persisted records still keep UUID identities internally.
