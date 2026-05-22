# 06 — Simplified DTOs

The DTOs are SQL-visible and Calcite-facing. They do not expose DDS-native object semantics.

## TypeScript DTO source

See `code/typescript/l0-metadata-dtos.ts`.

## Java DTO direction

The Java skeletons in `code/java/` show service boundaries and classifier outputs. Keep DTO records close to the TypeScript definitions.

## Naming rules

Use SQL-visible naming:

```json
{
  "schema": "LIB",
  "name": "CUSTOMER"
}
```

Represent provider names as names of access-path providers, not as entities:

```json
{
  "providerName": { "schema": "LIB", "name": "CUSTOMER_CITY_IDX" }
}
```

## Type rules

`L0Column` carries both source SQL type and Calcite type:

```json
{
  "sourceSqlTypeName": "CLOB",
  "jdbcType": 2005,
  "calciteTypeName": "VARCHAR",
  "largeObject": true
}
```

The `sourceSqlTypeName` preserves SQL-visible fidelity. The `calciteTypeName` drives Calcite row type construction.

## Constraint rules

`L0Constraint` represents catalog-backed constraints. It includes FK target relation and target columns only when imported from formal relationship metadata.
