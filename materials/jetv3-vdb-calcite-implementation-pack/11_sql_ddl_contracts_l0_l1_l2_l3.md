# SQL DDL Contracts for L0/L1/L2/L3

## Replay order

```text
00_function_packs.sql
10_l0_foreign_schemas.sql
20_l1_views.sql
30_l2_views.sql
40_l3_views.sql
```

## L0 contract

L0 DDL exposes IBM i-derived objects through foreign schemas.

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

## L0 SQL DDL view

Catalogs editor shows generated read-only DDL for imported tables.

```sql
CREATE TABLE L0_APP.ORDPF (
  ORDNO DECIMAL(9, 0) NOT NULL,
  CUSTNO DECIMAL(9, 0) NOT NULL,
  ODYY INTEGER NOT NULL,
  ODMM INTEGER NOT NULL,
  ODDD INTEGER NOT NULL,
  AMTCEN DECIMAL(15, 0),
  STAT CHAR(1),
  DLTFLG CHAR(1),
  CUSTNM CHAR(40),
  NOTE CHAR(80)
);
```

## Access-path DDL view

```sql
CREATE UNIQUE INDEX L0_APP.ORDPF_AP_PK
ON L0_APP.ORDPF (ORDNO);

CREATE INDEX L0_APP.ORDPF_AP_CUSTOMER_DATE
ON L0_APP.ORDPF (CUSTNO, ODYY, ODMM, ODDD);
```

## Relationship DDL view

```sql
ALTER TABLE L0_APP.ORDPF
ADD CONSTRAINT FK_ORDPF_CUSTPF
FOREIGN KEY (CUSTNO)
REFERENCES L0_APP.CUSTPF (CUSTNO);
```

## L1 contract

L1 maps one L0 table/view to one or many augmented views.

```sql
CREATE VIEW L1_SALES.ORDER_HEADER AS
SELECT
  CAST(ORDNO AS BIGINT) AS ORDER_ID,
  CAST(CUSTNO AS BIGINT) AS CUSTOMER_ID,
  JET_YMD_DATE(ODYY, ODMM, ODDD) AS ORDER_DATE
FROM L0_APP.ORDPF
WHERE DLTFLG <> 'Y';
```

## L2 contract

L2 composes L1 objects.

```sql
CREATE VIEW L2_SALES.CUSTOMER_ORDER_SUMMARY AS
SELECT CUSTOMER_ID, COUNT(*) AS ORDER_COUNT
FROM L1_SALES.ORDER_HEADER
GROUP BY CUSTOMER_ID;
```

## L3 contract

L3 exposes consumption/reporting views.

```sql
CREATE VIEW L3_REPORTING.ACTIVE_CUSTOMERS AS
SELECT *
FROM L2_SALES.CUSTOMER_ORDER_SUMMARY
WHERE ORDER_COUNT > 0;
```

## Comments

```sql
COMMENT ON VIEW L1_SALES.ORDER_HEADER IS
  'Normalized order header view.';

COMMENT ON COLUMN L1_SALES.ORDER_HEADER.ORDER_DATE IS
  'Date unpacked from ODYY, ODMM, ODDD.';
```
