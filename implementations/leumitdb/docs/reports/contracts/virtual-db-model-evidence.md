# Virtual DB Model Contract Evidence

Status: implemented-scope-boundary

## What moved

The repository-root `contracts/packages/ibmi-calcite-virtual-db` mirror was removed as active authority. Its still-useful model contracts and reference examples were copied into this implementation-owned pack:

- `contracts/virtual-db-model/models/*.model.jsonc`
- `contracts/virtual-db-model/examples/reference/*.jsonc`

## What this enforces today

- The implementation repo contract inventory now owns the virtual DB model source material.
- `contracts:release-gate` sees this pack as a repo-local contract pack with evidence.
- `validate-contract-packs.mjs` verifies the pack manifest and listed files exist.

## What this does not yet enforce

These files are model-dialect source contracts, not runtime-validated JSON Schema packs yet. They preserve the useful contract content and remove the dangling root mirror, but they do not by themselves prove backend runtime behavior.

## Next hardening

Promote each JSONC model to either:

1. JSON Schema under a focused contract pack with valid/invalid examples, or
2. generated backend/frontend DTO contracts checked by `contracts:check-generated`.
