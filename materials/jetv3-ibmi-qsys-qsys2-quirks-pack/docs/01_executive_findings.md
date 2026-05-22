# 01 — Executive Findings

## Hard findings

### 1. QSYS2 is necessary but not sufficient

QSYS2 contains catalog views and IBM i services that are SQL-readable and convenient for discovery, but several surfaces explicitly mirror CL commands or APIs rather than replacing them. For example, QSYS2.SYSFILES is similar to DSPFD/QDBRTVFD detail, while QDBRTVFD itself returns complete file and record-format information.

**Implementation rule:** JETv3 must tag every L0 fact with source provenance and confidence. A QSYS2 column fact cannot silently override a DDS/QDBRTVFD field fact.

### 2. QSYS2 metadata changes with IBM i release and PTF group level

QSYS2.SERVICES_INFO exposes system-supplied services and their latest Db2 group level. IBM support notes show SYSCOLUMNS2 being extended by technology refresh / PTF levels.

**Implementation rule:** Catalog import must capture `ibmiRelease`, `db2GroupLevel`, `serviceName`, `serviceSchema`, and `observedColumns` for every metadata run.

### 3. IBM i has two names for many things

Files and columns can have SQL names and system/DDS names. SQL names can be long; system names are 10-character style. DDS files, SQL tables, and client metadata can expose different name fields.

**Implementation rule:** Never use only `TABLE_NAME` or only `COLUMN_NAME` as identity. Persist both:
- system library/file/format/field identity
- SQL schema/table/column alias identity

### 4. Library-list behavior is not standard SQL behavior

System naming and SQL naming resolve unqualified names differently. JDBC `libraries` and URL default schema interact differently depending on naming mode.

**Implementation rule:** JETv3 connection profiles must make naming mode explicit. The UI must not allow ambiguous unqualified SQL execution without displaying the effective naming profile.

### 5. Logical files are not just SQL views

A logical file can be an access path, a filtered/select-omit projection, a join logical, or multi-format construct. It can affect DDL and optimizer choices even where SQL catalog views show only partial shape.

**Implementation rule:** L0 import must classify logical files separately from SQL views and indexes. L1 can choose selected LFs as first-class projection candidates, but proposals are non-durable until saved as L1 truth.

### 6. Relationships are overlays until proven

Db2 SQL constraints are reliable where present. DDS-era systems often encode relationships through naming, keyed access paths, RPG conventions, and application logic.

**Implementation rule:** Import declared SQL PK/FK/unique constraints as facts. Import LF/key/naming-derived relationships as proposals with confidence and evidence, not as authoritative constraints.

### 7. Date/time/boolean semantics are often application semantics

Old IBM i files frequently store dates, times, flags, and enumerations as numeric or character fields. DDS/SQL type mapping alone does not reveal business semantics.

**Implementation rule:** L0 stores raw type truth. L1 owns semantic reinterpretation such as `YYYYMMDD integer -> DATE`, `Y/N char -> BOOLEAN`, or `3 ints -> birth_date`.

### 8. CCSID and bidi must be treated as data correctness, not UI cosmetics

Hebrew CCSID 424 conversion can reorder characters when converting to Unicode. IBM documents this as a bidi string-type issue, not as simple encoding loss.

**Implementation rule:** JETv3 must keep byte decoding, Unicode normalization, and display direction separate. Store CCSID and bidi metadata as L0 provenance and require probes for Hebrew/mixed text.

## JETv3 architecture decision table

| Concern | Decision |
|---|---|
| L0 truth | Imported IBM i metadata with DDS/QDBRTVFD facts preferred for field truth |
| QSYS2 role | Discovery, supplement, operational probes, SQL-readable catalog surface |
| JT400 role | Connection/metadata/read-path adapter and converter hint source |
| L1 truth | Authored projection definitions only |
| Calcite role | Emitted schema/model facade over raw/L1/L2 surfaces |
| Jena role | Semantic graph and validation facts |
| Frontend role | Draft UI/read models only; not source of truth |
