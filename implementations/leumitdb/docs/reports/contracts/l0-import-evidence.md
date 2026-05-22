# L0 Import Contract Evidence

Generated: 2026-05-22

## Implemented Wave 1 contracts

The `contracts/l0-import` pack defines the SQL-visible L0 import boundary:

- `ImportScope`
- `L0ImportResult`
- `L0Relation`
- `L0Column`
- `L0AccessPath`
- `L0RelationDependency`
- `L0Constraint`
- `L0Diagnostic`

## Guardrails

- All object schemas use `additionalProperties: false`.
- `ImportScope` requires `connectionProfileId` and at least one explicit selector: `includeLibraries` or `includeRelations`.
- Public L0 schemas exclude DDS/JT400/native/sample fields.
- Invalid fixtures prove native public fields and unbounded import scopes are rejected by `contracts:kernel`.

## Current verification

```bash
cd implementations/leumitdb
pnpm run contracts:kernel
```

Current result: contract pack validation passes and validates L0 valid/invalid examples.
