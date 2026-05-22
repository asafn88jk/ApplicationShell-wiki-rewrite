---
id: resource-leumitdb-l0-access-paths-key-tuples
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/07-access-paths-key-tuples-calcite-notes.md
relatedSpecs:
- ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# L0 Access Paths Key Tuples

## Purpose

Curate access path semantics for metadata import and Calcite statistics.

## What to keep

- Access paths are ordered key tuples, not isolated key fields.
- A unique tuple can imply usable left prefixes only under explicit rules.
- Access paths belong to base relations; derived relations may display inherited access path hints.
- Calcite statistics can expose keys, collations, and index-like metadata from these tuples.

## What to drop

- Treating every key field as a standalone index.
- Treating an access path provider as the query target after import.

## Adapted spec shape

```ts
type L0AccessPath = {
  relationId: string
  providerName: string
  providerKind: 'LF' | 'IX' | 'SQL_INDEX' | string
  keyTuple: Array<{ columnName: string; ordinal: number; direction?: 'ASC' | 'DESC' }>
  unique?: boolean
  usablePrefixes: string[][]
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
