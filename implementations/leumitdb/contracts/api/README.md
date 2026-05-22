# API Contracts

This directory is reserved for frontend-facing API contract artifacts.

## Rules

- Prefer OpenAPI `3.1.0` for API entrypoints.
- Name OpenAPI files by the boundary they describe, for example
  `frontend-api.openapi.yaml` or `<contract-pack>.openapi.yaml`.
- Keep endpoint-specific payload schemas in `contracts/schemas/` or in the
  owning contract pack; API files should reference them instead of duplicating
  field definitions.
- Operation ids should be stable, descriptive, and scoped to the frontend
  boundary.
- Error responses must use typed error envelopes.
- Passwords and secrets must not appear in API responses, examples, or fixtures.
- Do not put generated clients, server controllers, or handwritten runtime code
  in this directory.
