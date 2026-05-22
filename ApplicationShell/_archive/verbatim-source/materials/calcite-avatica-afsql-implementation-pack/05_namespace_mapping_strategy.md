# Namespace Mapping Strategy

## Decision

Use a **JET virtual database context** as JDBC/Calcite catalog. Do not use IBM i system name or library as catalog.

```text
catalog = JET context id / virtual database id
schema  = RAW_<library> | L1_<area> | L2_<area>
table   = SQL-safe table/projection identifier
column  = SQL-safe semantic column identifier
```

## Why

- IBM i native `LIB.FILE` is not enough to model L1/L2 projections.
- JDBC clients expect catalogs/schemas/tables; mapping IBM i system/library/file directly creates no room for semantic layers.
- L1 areas are authoring units and should become SQL namespaces.
- Native identity must remain available as metadata for traceability.

## Canonical identity DTOs

```java
public record VirtualCatalogId(String value) {}

public record VirtualSchemaId(
    VirtualCatalogId catalogId,
    String schemaName,
    SchemaKind kind,          // RAW, L1, L2, SYS
    Optional<String> areaId,
    Optional<String> nativeLibrary
) {}

public record VirtualTableId(
    VirtualSchemaId schemaId,
    String tableName,
    TableKind kind,           // RAW_PF, L1_PROJECTION, L2_PROJECTION, SYSTEM_VIEW
    Optional<NativeObjectRef> source
) {}

public record NativeObjectRef(
    String systemAlias,       // runtime/connection alias; never contract identity
    String libraryName,
    String objectName,
    Optional<String> memberName,
    Optional<String> recordFormatName,
    NativeObjectKind kind     // PF, LF, IX, TABLE, VIEW
) {}
```

## Mapping examples

| Native/source object | SQL catalog | SQL schema | SQL table |
|---|---:|---:|---:|
| IBM i PF `ARLIB.CUSTMAST`, default member | `JETCTX_SALES` | `RAW_ARLIB` | `CUSTMAST` |
| IBM i PF with long SQL name `CUSTOMER_MASTER` | `JETCTX_SALES` | `RAW_ARLIB` | `CUSTOMER_MASTER` |
| L1 customer projection in area `crm` | `JETCTX_SALES` | `L1_CRM` | `CUSTOMER` |
| L1 projection from multiple PFs | `JETCTX_SALES` | `L1_CRM` | `CUSTOMER_ACCOUNT` |
| L2 convenience query | `JETCTX_SALES` | `L2_REPORTING` | `ACTIVE_CUSTOMER_BALANCE` |
| Simple LF key over PF | `JETCTX_SALES` | `RAW_ARLIB` | no table by default; index metadata attached to PF |
| Join LF authored as projection | `JETCTX_SALES` | `L1_LEGACY` | explicit projection table |

## Identifier policy

| Input name | Use |
|---|---|
| SQL long name | preferred SQL identifier when stable and unique |
| 10-character system name | fallback SQL identifier and always preserved as metadata |
| text description | remarks/comment metadata |
| column heading | UI/display metadata; do not use as canonical SQL identifier |
| library/file/member | native source metadata |
| record format | source-shape metadata |
| IBM system name | connection/runtime profile, not contract namespace |

## Sanitization policy

1. Normalize to uppercase ASCII SQL identifier unless quoted identifiers are explicitly enabled.
2. Replace invalid characters with `_`.
3. Prefix identifiers starting with digits with `_`.
4. Deduplicate with deterministic suffix `__N`.
5. Preserve original name fields in metadata.
6. Store `identifierPolicyVersion` with generated metadata.

Example:

```json
{
  "sqlIdentifier": "CUSTOMER_BALANCE",
  "displayName": "Customer Balance",
  "native": {
    "library": "ARLIB",
    "file": "CUSTBAL",
    "field": "BALAMT",
    "systemName": "BALAMT",
    "text": "Customer current balance",
    "columnHeading": "Current Balance"
  },
  "identifierPolicyVersion": "jet-sql-ident-v1"
}
```

## Member policy

Default: do not expose member in table name. Model member as source selector metadata.

When multi-member access must be SQL-visible, use one of these explicit policies:

| Policy | Table form | Use |
|---|---|---|
| single selected member | `RAW_LIB.FILE` | normal case |
| all members union | `RAW_LIB.FILE` with hidden/source column `_JET_MEMBER` | analytics/import case |
| member-specific table | `RAW_LIB.FILE__M_MEMBER` | debugging/legacy compatibility only |

Lock one member policy per virtual catalog context.
