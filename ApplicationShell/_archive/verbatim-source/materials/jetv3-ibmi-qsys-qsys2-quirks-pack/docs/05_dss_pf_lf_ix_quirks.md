# 05 — DDS, PF, LF, IX and AS/400-era Quirks

## DDS

Data Description Specifications define physical and logical database files at file, record-format, join, field, key-field and select/omit levels. DDS constructs still carry semantics that SQL catalog views can flatten or partially expose.

## Physical files

Physical files hold stored records. Legacy PFs often contain:

- one very wide record format
- 100+ fields
- no declared SQL primary key
- packed/zoned numeric fields for money and dates
- character or numeric flags
- member usage
- source physical files mixed into libraries
- application-specific null conventions

## Logical files

Logical files are not one thing.

| LF kind | Meaning | JETv3 handling |
|---|---|---|
| Simple keyed LF | Access path over one PF | Candidate index/access path, not table truth |
| Select/omit LF | Filtered logical access | Candidate L1 view/projection |
| Join logical file | Joins fields from 2+ PFs | Candidate L1/L2 projection; store base PF mapping |
| Multi-format LF | Multiple record formats | Store each record format; do not flatten silently |
| LF in different library from PF | Valid but easy to misread | Store LF library and base PF library separately |

## Join logical file quirks

Join logical files can:
- include fields from multiple PFs
- have join fields with different attributes
- define duplicate handling
- use key fields to order output
- expose a record format that is not a physical storage shape

JETv3 rule: represent JLF as a projection/access-path artifact backed by base physical sources, not as a physical table.

## Select/omit quirks

DDS select/omit criteria can approximate where-clauses but must be imported as native criteria facts first. Convert to Calcite SQL only as an emitted preview with loss markers.

## Keys and access paths

A keyed PF or LF key sequence can aid query planning. It does not automatically mean:
- SQL primary key
- business identity
- foreign key
- uniqueness unless explicitly unique

## IX / SQL indexes

SQL `CREATE INDEX` indexes appear in SQL catalog surfaces. DDS logical files can behave like access paths but are not semantically identical to SQL indexes. JETv3 should store both under `accessPathFacts` with `kind`.

## Maintained Temporary Indexes

MTIs are optimizer/runtime artifacts. Treat as diagnostics. Do not use them as durable schema design facts.

## DDL limitations caused by logical files

Db2 for i can reject some DDL changes because DDS logical files depend on the table. Store dependency facts so generated DDL and UI edits can warn before execution.
