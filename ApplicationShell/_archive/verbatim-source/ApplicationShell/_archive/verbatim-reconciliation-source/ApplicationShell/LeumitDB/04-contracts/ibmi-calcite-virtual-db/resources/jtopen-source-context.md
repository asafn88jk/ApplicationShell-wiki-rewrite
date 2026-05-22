---
id: package.ibmi-calcite-virtual-db.resource.jtopen-source-context
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
sourceMaterial:
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400JDBCDriver.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/JDProperties.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400JDBCDataSource.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400FileRecordDescription.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/RecordFormat.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/FieldDescription.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/CharacterFieldDescription.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/PackedDecimalFieldDescription.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/DBCSGraphicFieldDescription.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400Text.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400BidiTransform.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/BidiStringType.java
  - /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/BidiConversionProperties.java
  - /home/anahum/git/JTOpen/docs/usage/examples/JDBC.md
  - materials/jetv3-ibmi-qsys-qsys2-quirks-pack/
  - materials/jetv3-qsys2-sql-visible-l0-import-pack/
---

# JTOpen Source Context

This context pack pins the JTOpen source files that constrain IBM i connection construction, runtime conversion, and optional importer diagnostics. Public L0 schema DTOs are SQL-visible and use QSYS2/JDBC metadata for relation and column shape.

## Source Paths

| Concern | JTOpen path |
|---|---|
| JDBC URL grammar and connection construction | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400JDBCDriver.java` |
| JDBC property names, defaults, and choices | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/JDProperties.java` |
| JDBC data-source property accessors | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400JDBCDataSource.java` |
| Native record-format retrieval | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400FileRecordDescription.java` |
| Native record-format shape and key fields | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/RecordFormat.java` |
| Common DDS field facts | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/FieldDescription.java` |
| Text field facts | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/CharacterFieldDescription.java` |
| Packed decimal field facts | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/PackedDecimalFieldDescription.java` |
| DBCS/graphic field facts | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/DBCSGraphicFieldDescription.java` |
| CCSID and text conversion | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400Text.java` |
| Bidi layout conversion | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400BidiTransform.java` |
| Bidi string type constants | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/BidiStringType.java` |
| Bidi conversion options | `/home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/BidiConversionProperties.java` |

## JDBC Context

`AS400JDBCDriver` documents the connection URL as `jdbc:as400://system-name/default-schema;properties` and treats the path segment as the default SQL schema for resolving unqualified names (`AS400JDBCDriver.java:51-75`). The local JTOpen usage example repeats the same URL shape (`ApplicationShell/docs/usage/examples/JDBC.md:9-16`).

JTOpen exposes many properties, including `access`, `database name`, `libraries`, `naming`, `prompt`, `secure`, `translate binary`, `bidi string type`, `bidi implicit reordering`, `bidi numeric ordering`, `login timeout`, `socket timeout`, `portNumber`, and `metadata source` (`JDProperties.java:204-313`).

The backend must configure a minimal, read-oriented JDBC policy:

- `access=read only` for source connections that inspect or preview IBM i data. JTOpen defines `read only` as the SELECT-only access level (`JDProperties.java:336-338`, `AS400JDBCDataSource.java:424-427`, `AS400JDBCDataSource.java:2252-2263`).
- `prompt=false` for all backend-owned connections. JTOpen defaults prompt to false and fails instead of displaying sign-on UI when prompting is disabled (`AS400JDBCDataSource.java:3680-3687`). The driver uses this property to control GUI availability (`AS400JDBCDriver.java:1226-1231`).
- `secure=true` when the connection profile TLS flag is enabled. JTOpen maps this to SSL/TLS connection behavior (`AS400JDBCDataSource.java:4040-4064`).
- `translate binary=false` unless an operation explicitly requests binary-to-text translation. JTOpen defaults `translate binary` to false (`JDProperties.java:1249-1257`).
- SQL naming is the implementation default and must not be a user-facing connection-profile setting. JTOpen exposes `naming`, but its default is SQL (`AS400JDBCDataSource.java:3440-3444`).
- Library list is not part of the user-facing connection profile. JTOpen supports `libraries`, but it changes server-job library-list resolution (`AS400JDBCDataSource.java:1046-1058`, `AS400JDBCDataSource.java:3290-3301`).
- `database name` is a relational database directory target, not the same thing as default schema. Use it only when the backend must target a specific RDB directory entry (`AS400JDBCDataSource.java:2718-2738`).

## JDBC Code Context

Backend connection assembly should follow this shape:

```java
Properties properties = new Properties();
properties.put("user", profile.user());
properties.put("password", credential.secret());
properties.put("prompt", "false");
properties.put("access", "read only");
properties.put("translate binary", "false");
properties.put("secure", Boolean.toString(profile.tlsEnabled()));

String url = "jdbc:as400://" + profile.host() + "/" + profile.defaultSchema();
Connection connection = DriverManager.getConnection(url, properties);
```

The DTO implication is that `host`, identity reference, credential mode, TLS flag, and default schema are first-class connection profile facts. Source import whitelists are separate import-scope facts. `naming`, library list, pool settings, and broad timeout configuration are backend policy or implementation configuration, not user-facing profile fields.

## Native Record-Format Context

JTOpen `RecordFormat` is not public L0 schema shape. It is an optional importer diagnostic or enrichment input when SQL-visible QSYS2/JDBC metadata lacks a detail the backend wants to explain.

`AS400FileRecordDescription.retrieveRecordFormat()` returns one `RecordFormat` for a physical file and multiple `RecordFormat` objects for a multiple-format logical file (`AS400FileRecordDescription.java:455-481`). DTOs must allow more than one record format under one source file.

`RecordFormat` is a native record layout model, not a SQL table model. It contains `FieldDescription` objects, key field descriptions, record format id, and record format type (`RecordFormat.java:33-87`, `RecordFormat.java:169-245`, `RecordFormat.java:347-395`, `RecordFormat.java:451-495`, `RecordFormat.java:761-790`).

Field-level native facts include:

- field name and DDS name (`FieldDescription.java:245-253`, `FieldDescription.java:308-316`)
- alias, nullability, column heading, default value, reference file/field/format/library, and text description (`FieldDescription.java:49-90`, `FieldDescription.java:167-218`, `FieldDescription.java:263-305`)
- backing `AS400DataType` conversion object (`FieldDescription.java:200-208`)
- text field CCSID and variable-length status (`CharacterFieldDescription.java:76-85`, `CharacterFieldDescription.java:189-195`)
- packed decimal precision and scale from `AS400PackedDecimal` (`PackedDecimalFieldDescription.java:44-50`, `PackedDecimalFieldDescription.java:160-168`)
- DBCS/graphic field CCSID, variable-length status, and byte-length-versus-character-length distinction (`DBCSGraphicFieldDescription.java:76-85`, `DBCSGraphicFieldDescription.java:116-119`, `DBCSGraphicFieldDescription.java:193-199`)

Public L0 DTOs preserve SQL-visible relation and column facts. Native facts from JTOpen may be recorded in diagnostics or enrichment artifacts, but they must not replace SQL-visible L0 relation and column fields.

## Record-Format Code Context

Metadata import code may use JTOpen `RecordFormat` as an auxiliary fact source:

```java
AS400FileRecordDescription description = new AS400FileRecordDescription(system, ifsPath);
for (RecordFormat format : description.retrieveRecordFormat()) {
    for (FieldDescription field : format.getFieldDescriptions()) {
        AS400DataType nativeType = field.getDataType();
        String fieldName = field.getFieldName();
        String ddsName = field.getDDSName();
    }
}
```

DTO implications:

- Public L0 models relations, columns, access paths, dependencies, constraints, and diagnostics.
- JTOpen record-format facts may explain mismatches or enrich diagnostics.
- Formal constraints come from SQL/Db2 catalog constraints, not from native keys.
- Access paths are modeled as ordered key tuples attached to a base relation.

## CCSID And Bidi Context

`AS400Text` provides IBM i text conversion and carries CCSID. CCSID `65535` defers to system/default resolution (`AS400Text.java:49-60`, `AS400Text.java:92-108`, `AS400Text.java:181-186`).

`BidiStringType` defines the driver bidi model. The client bidi format is controlled by `bidi string type`, host format is derived from host/user-profile CCSID, and metadata reordering depends on `bidi implicit reordering` (`BidiStringType.java:16-72`). String type `ST5` is implicit LTR with symmetric swapping; `ST6` is implicit RTL with symmetric swapping (`BidiStringType.java:101-123`).

`AS400BidiTransform` maps CCSIDs to default string types, including Hebrew CCSID 424 mapping to string type 4 (`AS400BidiTransform.java:19-28`, `AS400BidiTransform.java:75-95`). `BidiConversionProperties` also exposes operation-level options for implicit reordering, numeric round trip, directional marks, and source/destination index maps (`BidiConversionProperties.java:19-32`, `BidiConversionProperties.java:139-164`, `BidiConversionProperties.java:263-309`, `BidiConversionProperties.java:334-368`, `BidiConversionProperties.java:456-486`).

DTO implications:

- CCSID is fixed to 424 for this workbench unless a future user-approved spec changes that assumption.
- L0 metadata records SQL-visible relation and column facts only. It must not store raw samples, decoded samples, sample-derived conclusions, or bidi conversion settings.
- Text mappings always emit `TRIM(...)`.
- `CAST(field AS VARCHAR(n) CCSID 424)` is emitted only when explicitly enabled at record level.
- Bidi conversion is emitted only when a per-field L1 mapping mandates it. No bidi type conversion is emitted by default, and bidi conversion does not require CCSID cast.
- Field bidi policy creation commands apply `ST6` as the default source string type and default target string type before persistence. Persisted field bidi policies always store concrete source and target string types.
- Bidi conversion must be represented as explicit Calcite-callable functions, not hidden mutation of field facts.

## Required DTO Constraints For Later Passes

The next DTO pass must define shapes that can represent these source-grounded facts:

- `ConnectionProfile`: user-facing host, identity reference, credential mode, TLS flag, and default schema used in the JDBC URL path.
- `ImportScope`: explicit metadata import whitelist.
- `JdbcRuntimePolicy`: backend-owned settings for prompt, read-only access, binary translation, secure flag, and optional database name.
- `L0ImportResult`: immutable imported facts with relations, columns, access paths, relation dependencies, SQL/Db2 constraints, and diagnostics.
- `L0Relation`: SQL-visible selectable relation with kind `BASE` or `DERIVED`.
- `L0Column`: SQL-visible column facts with source SQL type name, JDBC type code, Calcite type name, nullability, and length/precision/scale where present.
- `L0AccessPath`: ordered key tuple attached to a base relation.
- `L0Constraint`: formal SQL/Db2 constraint only.
- `TextExpressionPolicy`: always trim, record-level optional CCSID 424 cast, and per-field optional bidi conversion function arguments.
- `DiagnosticFact`: exact source, exception class, SQL state, vendor code, IBM i object target, stable diagnostic code, retryability, and bounded detail.

These DTOs must keep JTOpen property names visible where they affect connection behavior, while keeping public L0 schema DTOs SQL-visible and Calcite-facing.
