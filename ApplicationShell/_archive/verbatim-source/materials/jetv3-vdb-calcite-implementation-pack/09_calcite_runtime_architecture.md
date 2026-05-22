# Calcite Runtime Architecture

## Runtime construction

JETv3 builds Calcite runtimes from persisted VDB versions.

```text
VirtualDbVersion
  -> source binding resolution
  -> function-pack classloaders
  -> Calcite root schema
  -> replay L0 foreign schema DDL
  -> replay L1/L2/L3 schema/view DDL
  -> validate and expose runtime
```

## Server DDL

Use Calcite server DDL for schema/view/function replay.

JDBC connection string:

```text
jdbc:calcite:
parserFactory=org.apache.calcite.server.ServerDdlExecutor#PARSER_FACTORY
```

## L0 foreign schema

```sql
CREATE FOREIGN SCHEMA L0_APP
LIBRARY 'com.jetv3.ibmi.calcite.IbmiSchemaFactory'
OPTIONS (
  'l0CatalogId' 'l0-app-orders',
  'l0Version' '4',
  'sourceBinding' 'SALES_SOURCE',
  'library' 'APP'
);
```

## Derived schemas

```sql
CREATE SCHEMA L1_SALES;
CREATE SCHEMA L2_SALES;
CREATE SCHEMA L3_REPORTING;
```

## Views

```sql
CREATE VIEW L1_SALES.ORDER_HEADER AS
SELECT ...
FROM L0_APP.ORDPF;
```

## Function registration

Use version-pinned function-pack jars.

```sql
CREATE OR REPLACE FUNCTION JET_YMD_DATE
AS 'vdb.functions.sales.SalesFunctions'
USING JAR '/jetv3/runtime/function-packs/jet-core-functions/7/functions.jar';
```

## Draft validation runtime

- Build temporary runtime.
- Replay draft DDL.
- Register draft-selected function-pack versions.
- Resolve source slots to selected test connection UUIDs.
- Execute validation queries.
- Destroy runtime after validation.

## Active runtime

- Build from applied VDB version.
- Expose through Avatica.
- Pin sessions to runtime version.
- Rebuild after restart from persisted VDB version.
