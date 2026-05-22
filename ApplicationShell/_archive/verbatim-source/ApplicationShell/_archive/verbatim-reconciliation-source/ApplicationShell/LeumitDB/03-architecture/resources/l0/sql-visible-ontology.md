---
id: resource-leumitdb-l0-sql-visible-ontology
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/04-updated-l0-ontology.md
relatedSpecs:
- ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# L0 SQL-visible Ontology

## Purpose

Curate the L0 object model used by Metadata Catalog and Calcite compilation.

## What to keep

- L0Relation is the selectable table/view abstraction after import.
- PFs and SQL tables become base relations; LFs, JLFs, and SQL views become derived relations when selectable.
- IX and access paths are displayable metadata attached to base relations, not selectable relations.
- L0Column stores SQL-visible names and types, not DDS implementation fields.
- L0AccessPath stores ordered key tuples, uniqueness, usable prefixes, coverage, and import notes.

## What to drop

- Input SQL names as explorer tree nodes.
- Copies of the same imported object inside multiple catalog sets.
- Treating an IX as a selectable table/view.

## Adapted spec shape

```text
global metadata set
  imported relation: LIB.FILE -> L0Relation
  columns -> L0Column[]
  access paths -> L0AccessPath[] with key tuples
  organization sets -> references to global objects
  optional namespace containers -> UI grouping only
```

## Use in specs

- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]

## Open gaps

- Exact persisted IDs still need to be written in backend contracts.
