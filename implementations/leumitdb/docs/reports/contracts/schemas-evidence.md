# Schemas Contract Evidence

Status: implemented-scope-boundary.

This pack records the current schema index boundary. Concrete executable schemas live in repo-local packs such as commands, frontend-api, Avatica runtime, and L0 import.

## Current executable schema families

- Command ID/result/reachability schemas under `contracts/commands/schemas/**`.
- Avatica URL runtime schema under `contracts/avatica-runtime/schemas/**`.
- L0 import schemas under `contracts/l0-import/schemas/**`.
- Frontend API source contract and generated TypeScript under `contracts/frontend-api/**` and `frontend/src/generated/contracts/**`.

## Guardrails

- `node tools/contract-kernel/validate-contract-packs.mjs`
- `node tools/contract-kernel/model-dialect.mjs`
- `node tools/contract-kernel/validate-command-inventory.mjs --strict --check`

Schemas not listed in repo-local contract-pack manifests are source material only, not implementation evidence.
