---
id: resource-leumitdb-l0-import-flow-algorithm
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/05-import-flow-algorithm.md
relatedSpecs:
- ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# L0 Import Flow Algorithm

## Purpose

Curate classifier branches and recursion rules for importing SQL names.

## What to keep

- Input is a LIB.FILE SQL name plus import options.
- Classifier branches are base relation, derived relation, access-path provider, or non-importable.
- Import uses a visited set keyed by stable object identity to avoid cycles.
- Importing LF, IX, or VIEW can automatically import its base relation.
- Imported objects are stored globally and catalog sets reference them for organization.

## What to drop

- Per-set copies of imported metadata objects.
- Metadata fetch inside the Connections activity.
- Manual editing of import inputs as tree nodes.

## Adapted spec shape

```text
importSqlName(name)
  classify(name)
  if base: import relation, columns, constraints, indexes, keyed access paths
  if derived: import derived relation, dependencies, missing bases
  if access path provider: resolve base, import base, attach access path
  if non-importable: emit import note
```

## Use in specs

- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
