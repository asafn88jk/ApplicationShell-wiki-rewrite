# Avatica Runtime Contract Evidence

Generated: 2026-05-22

## Implemented Wave 1 contracts

The `contracts/avatica-runtime` pack defines a minimal runtime-only Avatica URL contract:

- URL parts include `virtualDatabaseId` and `connectionProfileName`.
- `serialization` is `protobuf`.
- `authentication` is `BASIC`.
- IBM i credentials and low-level IBM i runtime fields are forbidden in the URL/client properties.

## Guardrails

- Valid/invalid Avatica examples are checked by `contracts:kernel`.
- `tools/semantic-shell-guard/run.mjs` now scans Avatica Java files for DDL text and imports of authoring repositories/services/compilers.
- Broader no-DDL/no-authoring runtime enforcement remains a Wave 2 migration target.

## Current verification

```bash
cd implementations/leumitdb
pnpm run contracts:kernel
pnpm run check:semantic-shell
```

Current result: `contracts:kernel` passes. `check:semantic-shell` intentionally fails on pre-existing backend semantic violations that Wave 2 must remediate.
