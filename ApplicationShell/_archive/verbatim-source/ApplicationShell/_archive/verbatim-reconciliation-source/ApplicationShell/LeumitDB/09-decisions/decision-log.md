---
id: leumitdb-decision-log
status: draft
kind: decision
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Decision Log

- Activities are Connections, Metadata Catalog, Virtual Databases, and Management.
- Metadata Catalog manages reusable metadata sets.
- Connections are separate activity.
- Status appears in editor or panel, not as explorer node.


## Related specs

- [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]]

## Resource status

No decision-local resource leaf is needed for the current entries.

## L0 relationship identity and UI decisions — 2026-05-19

- Persisted domain records use UUID `id` values and UUID references. SQL names, column names, labels, and types are attributes for display/import, not persisted references between domain records.
- L0 relationships are stored once in the global L0 metadata pool. Metadata sets and schema namespaces only project those relationships through their visible objects.
- The UI does not display an FK set, FK group, or relationship pool as a tree node or standalone metadata-set editor variant.
- L0 relationship editing is reached from selected objects and graph edges: `metadataSet.graph`, `metadataSet.objectsTable`, and `importedTable.form`.
- `source` means the referencing/child side of a saved FK relationship. `target` means the referenced/parent side. The relationship can be shown from either object in the UI, but the saved record is directional.
- The backend rejects duplicate relationships and the converse duplicate where the same tables/columns are saved with source and target roles swapped.
- Data-type compatibility is checked by resolving current column UUID references during validation. Relationship records do not copy column names or types.
