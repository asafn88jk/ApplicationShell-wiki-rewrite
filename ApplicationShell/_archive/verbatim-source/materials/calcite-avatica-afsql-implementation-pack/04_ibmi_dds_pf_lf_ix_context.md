# IBM i DDS / PF / LF / IX Context

## Minimal native object model

| IBM i term | Meaning for this integration |
|---|---|
| Library | Native namespace. Do not equate directly to JDBC catalog; map to SQL schema only in `RAW_*` namespace. |
| File | IBM i database file object. Can be physical or logical. |
| Member | Data member inside a file. Usually defaulted away in modern SQL-facing designs but must remain source metadata. |
| Record format | DDS record layout. Important because LFs can have multiple record formats and PFs have record layouts. |
| Field | DDS field definition: name, type, length, precision/scale, text, column heading, usage, CCSID, etc. |
| Key field | DDS or SQL-defined key sequence and ordering. |
| Select/omit | DDS LF row filtering semantics. Treat as view predicate metadata until executable translation is proven. |
| Join LF | Logical file joining multiple PFs. Treat as view/projection semantics, not simple index metadata. |

## PF

Physical file (PF):

- Owns storage.
- Has record format and fields.
- May have keyed access path.
- Represents the safest starting point for raw row access.

Calcite mapping:

| PF fact | Calcite construct |
|---|---|
| PF object | table in `RAW_<LIB>` schema |
| PF fields | `RelDataType` fields |
| PF key | `Statistic.getKeys` if unique; `RelCollation` if ordered |
| PF row estimate | `Statistic.getRowCount` when available |
| PF text/labels | column/table remarks metadata for Avatica |

## LF

Logical file (LF):

- Can define a keyed access path over one or more PFs.
- Can define a different key order than the PF.
- Can include select/omit rules.
- Can be simple, multiple-format, or join-based.
- May look like a view, an index, or both depending on shape.

Recommended classification:

| LF shape | Phase-1 treatment |
|---|---|
| Simple LF over one PF, same fields, key only | index/access-path metadata; do not expose as separate table by default |
| Simple LF with subset/reordered/renamed fields | L1 projection candidate; expose only if explicitly authored |
| LF with select/omit | view/projection candidate with predicate; expose only if explicitly authored |
| Join LF | view/projection candidate; not an index |
| Multiple-format LF | separate projection per record format or unsupported until modeled explicitly |

## IX / SQL index

IBM i SQL indexes and DDS logical files may both surface through catalog metadata but are not identical concepts. IX should be treated as index/access-path metadata unless the catalog says it is a table/view-like object.

Phase-1 rule:

- **PF** = table source.
- **Simple LF/IX keys** = index/collation/key metadata.
- **Join/select/reshape LF** = candidate projection/view; not automatically physical source.
- **Physical LF/IX selection** = later optimization spike.

## Catalog sources

| Source | Use | Trust level |
|---|---|---|
| DDS/QDBRTVFD-style file description | Canonical native record/field/file details where available | highest for DDS-native truth |
| `QSYS2.SYSFILES` | file/object classification, native file service view | supplementary/important |
| `QSYS2.SYSTABLES` | SQL table/view/logical/physical classification | supplementary |
| `QSYS2.SYSCOLUMNS2` | column metadata including SQL-visible names and attributes | supplementary |
| `QSYS2.SYSINDEXES` | SQL index metadata, uniqueness, key count | important for IX |
| `QSYS2.SYSKEYS` | key columns/order/expression-key information | important for key order |
| `QSYS2.SYSKEYCST` | key constraints | important for declared constraints |
| JT400 metadata/converters | runtime conversion hints and access behavior | supplementary |

## IBM i fact → L0 → L1 → Calcite matrix

| IBM i fact | L0 fact | L1 fact | Calcite runtime |
|---|---|---|---|
| Library | `NativeLibraryRef` | namespace source ref | schema metadata / `RAW_<library>` |
| PF object | `NativeFileRef(kind=PHYSICAL)` | projection source object | `Table` |
| LF object | `NativeFileRef(kind=LOGICAL)` | access path or projection source | `VirtualIndexMetadata`, `RelCollation`, optional view table |
| SQL index | `NativeIndexRef` | access path overlay | `VirtualIndexMetadata`, `RelCollation`, `getIndexInfo` |
| Member | `NativeMemberRef` | source selector | hidden metadata / optional table partition dimension |
| Record format | `NativeRecordFormatRef` | source shape id | row type provenance |
| DDS field | `L0Field` | source field ref | source column metadata |
| SQL long column name | `L0ColumnAlias` | preferred display/sql identifier candidate | `RelDataType` field name |
| DDS system field name | `L0Field.systemName` | lineage/nativeName | metadata, fallback SQL identifier |
| DDS packed/zoned numeric | native field type | semantic DECIMAL/INTEGER/DATE candidate | SQL type via `RelDataTypeFactory` |
| CCSID | character metadata | charset/semantic text metadata | metadata; SQL CHAR/VARCHAR field |
| Key fields | native access path | primary/unique/index overlay | `Statistic` keys, `RelCollation`, Avatica index rows |
| Select/omit | native LF predicate | projection predicate candidate | view/filter expression only after supported |
