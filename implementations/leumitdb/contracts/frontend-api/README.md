# Frontend API Contract Boundary

This pack is the source contract boundary for LeumitDB frontend-facing HTTP API
adapters.

This slice deliberately does **not** add OpenAPI dependencies or migrate DTOs
broadly. The reusable contract source is a lightweight TypeScript declaration
file:

```text
contracts/frontend-api/source/frontend-api.contract.ts
```

Frontend product API adapters may import generated declarations from
`frontend/src/generated/contracts/leumitdb/**` as they are migrated. Remaining
handwritten shadows must stay explicit in the exception manifest.

## Source artifacts

- `source/frontend-api.contract.ts` — handwritten source declarations derived
  from the currently committed backend controllers/DTO records.
- `adapter-exception-manifest.json` — strict manifest for remaining handwritten
  frontend API adapter DTO shadows. `contracts:check` fails when a detected
  adapter shadow is not listed here, or when a listed exception becomes stale.
- `api/README.md` — OpenAPI authoring location for a future generator packet.

## Generated artifacts

The current generated target is:

```text
frontend/src/generated/contracts/leumitdb/index.ts
```

It is regenerated from `source/frontend-api.contract.ts` by
`node contracts/frontend-api/scripts/generate-frontend-contracts.mjs`. The
exception manifest is not a generated DTO source; it is a cleanup guardrail for
legacy adapter declarations only.
