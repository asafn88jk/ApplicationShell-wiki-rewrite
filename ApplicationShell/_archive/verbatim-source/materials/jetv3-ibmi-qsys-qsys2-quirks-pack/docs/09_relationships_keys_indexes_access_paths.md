# 09 — Relationships, Keys, Indexes and Access Paths

## Declarative SQL constraints

Import these as high-confidence facts:

- primary keys
- unique keys
- foreign keys
- check constraints

QSYS2 catalog views include constraint and key views such as `SYSKEYCST`, `SYSREFCST`, `SYSCST`, `SYSCSTCOL`.

## Indexes

Import SQL-created indexes from:

- `SYSINDEXES`
- `SYSKEYS`
- partition/stat index views

Store:

```yaml
index:
  name: CUSTIX1
  schema: ARLIB
  table: CUSTOMER_MASTER
  unique: false
  keyColumns:
    - { name: CUSTNO, ordinal: 1, order: ASC }
source: QSYS2.SYSINDEXES/SYSKEYS
```

## Logical file access paths

Import LF keys as access-path facts, not SQL constraints.

```yaml
accessPath:
  kind: DDS_LOGICAL_FILE
  systemLibrary: ARLIB
  systemFile: CUSTBYZIP
  basePhysicalFiles:
    - { library: ARLIB, file: CUSTMAST }
  keyFields:
    - ZIP
    - CUSTNO
  selectOmit: present
  unique: unknown
```

## Relationship proposals

JETv3 can propose relationships from:

- declared SQL foreign keys
- LF key fields matching PF key-like fields
- field naming conventions
- column text/headings
- RPG/program usage evidence
- data profiling
- user-authored overlays

Only declared SQL constraints become facts automatically.

```yaml
relationshipProposal:
  id: relprop-AR-CUST-ORD
  from: { library: ARLIB, file: ORDERS, field: CUSTNO }
  to: { library: ARLIB, file: CUSTMAST, field: CUSTNO }
  confidence: 0.72
  evidence:
    - type: name_match
    - type: lf_key_match
    - type: sample_referential_integrity
  status: proposed
```

## Calcite planner hints

Store access paths in an adapter-side model:

```yaml
accessPaths:
  - name: CUSTBYZIP
    sourceKind: DDS_LOGICAL_FILE
    safeForSubstitution: false
    orderedBy:
      - ZIP
      - CUSTNO
    baseTable: ARLIB.CUSTMAST
```

`safeForSubstitution=false` by default unless:
- projection preserves requested columns
- select/omit semantics are known
- join semantics are known
- duplicate semantics are known
- authorization/read behavior is acceptable
- test probe confirms result equivalence

## DBeaver / JDBC compatibility

If JETv3 exposes Avatica/JDBC metadata, implement metadata methods from saved truth and overlays:

- `getTables`
- `getColumns`
- `getPrimaryKeys`
- `getImportedKeys`
- `getExportedKeys`
- `getCrossReference`
- `getIndexInfo`

Do not fake PK/FK results from weak naming heuristics. Expose weak relationships through JETv3 UI proposals, not JDBC metadata.
