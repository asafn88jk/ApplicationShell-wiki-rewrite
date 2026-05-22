# Contract Kernel Evidence

Generated: 2026-05-22

## Implemented Wave 1 gates

- `tools/contract-kernel/validate-contract-packs.mjs` validates every first-level `contracts/*` directory has a `contract-pack.json` manifest.
- Missing manifests and zero-pack runs fail.
- Required manifest fields are enforced: `id`, `kind`, `status`, `ownerLane`, `sourceFiles`, `generatedTargets`, `guardrails`, `evidenceFile`.
- Listed source and evidence files must exist relative to the LeumitDB repo root.
- Generated target paths are restricted to approved generated roots.
- JSON-schema packs parse schemas and validate `examples/valid` must pass while `examples/invalid` must fail.

## Current verification

```bash
cd implementations/leumitdb
node --test tools/contract-kernel/validate-contract-packs.test.mjs
pnpm run contracts:kernel
```

Current result: contract pack validation passes with 9 pack manifests scanned.
