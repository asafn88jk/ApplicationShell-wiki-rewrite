# Test Execution and Diagnostics

## Connection diagnostics

- Sign-on.
- JDBC connect.
- QSYS2 query.
- Remote command.
- Record-format read.
- Text decode sample.

## L0 diagnostics

- Import scope.
- Field count.
- Type mapping.
- Access paths.
- Relationship overlay.
- L0 SQL DDL render.
- VDB impact.

## VDB draft diagnostics

- DDL parse.
- Dependency resolution.
- Function resolution.
- View type derivation.
- Source binding resolution.
- L0 compatibility.
- Query plan generation.

## Function diagnostics

- Java syntax.
- Java types.
- Bounded classpath violations.
- Function annotation extraction.
- SQL type mapping.
- Unit test failures.
- Dependent VDB impact.

## Avatica diagnostics

- Endpoint health.
- Authentication result.
- VDB use authorization.
- Runtime version.
- Source binding UUIDs.
- Open sessions.
- Active statements.
- Last query error.

## Draft query execution report

```json
{
  "vdbId": "sales-vdb",
  "draftVersion": 18,
  "runtimeHash": "sha256:...",
  "success": true,
  "columns": [
    {"name": "ORDER_ID", "type": "BIGINT"}
  ],
  "rows": [],
  "plan": "EnumerableCalc(...",
  "diagnostics": []
}
```
