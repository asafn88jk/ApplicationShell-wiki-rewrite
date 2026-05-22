# Fixtures Contract Evidence

Status: implemented-scope-boundary.

Fixtures are executable only when consumed by a repo-local contract validator or implementation test. Current contract fixtures are the Avatica runtime and L0 import JSON schema examples.

## Validated fixture roots

- `contracts/avatica-runtime/examples/valid/**`
- `contracts/avatica-runtime/examples/invalid/**`
- `contracts/l0-import/examples/valid/**`
- `contracts/l0-import/examples/invalid/**`

## Guardrail

`node tools/contract-kernel/validate-contract-packs.mjs` validates every `examples/valid` fixture must pass its schema and every `examples/invalid` fixture must fail.

No unconsumed fixture directory is claimed as implemented.
