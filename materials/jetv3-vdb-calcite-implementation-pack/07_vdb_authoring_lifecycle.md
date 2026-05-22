# VDB Authoring Lifecycle

## VDB model

```text
VirtualDb
  id
  ownerUserId
  displayName
  useVisibility: private|public
  activeVersion
  draftVersion
  createdAt
```

```text
VirtualDbVersion
  id
  vdbId
  versionNumber
  status: draft|validated|active|retired
  l0Dependencies
  functionPackDependencies
  sourceBindingSlots
  ddlArtifacts
  validationReport
  createdAt
  appliedAt
```

## VDB creation

1. User creates VDB in Calcite activity.
2. Backend stores empty draft version.
3. User selects explicit L0 Catalog version.
4. User selects published function-pack versions.
5. User creates source binding slots.
6. User authors L1/L2/L3 DDL.

## L1 mapping

```sql
CREATE SCHEMA L1_SALES;

CREATE VIEW L1_SALES.ORDER_HEADER AS
SELECT
  CAST(ORDNO AS BIGINT) AS ORDER_ID,
  CAST(CUSTNO AS BIGINT) AS CUSTOMER_ID,
  JET_YMD_DATE(ODYY, ODMM, ODDD) AS ORDER_DATE,
  JET_MONEY_CENTS(AMTCEN) AS ORDER_AMOUNT,
  JET_ORDER_STATUS(TRIM(STAT)) AS ORDER_STATUS,
  TRIM(JET_CCSID_TEXT(CUSTNM, 424, 'hebrew-visual')) AS CUSTOMER_NAME
FROM L0_APP.ORDPF
WHERE DLTFLG <> 'Y';
```

## L2 mapping

```sql
CREATE SCHEMA L2_SALES;

CREATE VIEW L2_SALES.CUSTOMER_ORDER_SUMMARY AS
SELECT
  CUSTOMER_ID,
  COUNT(*) AS ORDER_COUNT,
  SUM(ORDER_AMOUNT) AS TOTAL_ORDER_AMOUNT,
  MIN(ORDER_DATE) AS FIRST_ORDER_DATE,
  MAX(ORDER_DATE) AS LAST_ORDER_DATE
FROM L1_SALES.ORDER_HEADER
GROUP BY CUSTOMER_ID;
```

## L3 mapping

```sql
CREATE SCHEMA L3_REPORTING;

CREATE VIEW L3_REPORTING.TOP_CUSTOMERS AS
SELECT
  CUSTOMER_ID,
  ORDER_COUNT,
  TOTAL_ORDER_AMOUNT
FROM L2_SALES.CUSTOMER_ORDER_SUMMARY
WHERE TOTAL_ORDER_AMOUNT > 10000;
```

## Apply

Apply creates a new active VDB version and starts or swaps the running VDB runtime. Existing Avatica sessions remain pinned to the old active version until they close or expire.
