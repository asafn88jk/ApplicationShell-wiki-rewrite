---
id: leumitdb-frontend-api-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/frontend-api/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Frontend API Requirements

## Requirements

- REQ-frontend-api-composed-entrypoint: The frontend API OpenAPI entrypoint composes user and IBM i connection profile endpoints by referencing their owning contract packs.
- REQ-frontend-api-owning-pack-schemas: Endpoint-specific payload schemas stay in the owning contract pack rather than being duplicated in this pack.
- REQ-frontend-api-error-envelope: Frontend API errors use the `FrontendApiError` shape with `errorCode`, `message`, and optional `fieldErrors`.
- REQ-frontend-api-no-password-responses: Password values never appear in frontend API responses; IBM i password may appear only in connection profile create/update request bodies owned by that pack.
- REQ-frontend-api-profile-response-password-set: Connection profile responses expose `passwordSet` rather than IBM i password values.
- REQ-frontend-api-smoke-sequence: The smoke sequence covers login, current user, connection profile create, connect, current-active read, and disconnect for the same LeumitDB frontend session.
- REQ-frontend-api-non-owned-endpoint-gaps: Status, virtual database, object surface, command, proposal, and saved-state response schemas are referenced as owning-pack work or open gaps rather than invented here.

## Acceptance Criteria

- AC-frontend-api-openapi-links-owning-packs: Login, logout, `/me`, users, and connection profile paths in `api/openapi.yaml` use `x-contract-pack` references to the users and IBM i connection profile packs.
- AC-frontend-api-error-schema-valid: `FrontendApiError.schema.json` validates typed error envelopes and rejects undeclared fields.
- AC-frontend-api-smoke-example-no-password-response: `examples/frontend-api-smoke-sequence.yaml` includes `mustNotContain` checks for IBM i password fields after profile creation.
- AC-frontend-api-compose-not-duplicate: Generated frontend client targets compose specific pack clients instead of duplicating DTO definitions.
- AC-frontend-api-open-gaps-retained: Exact schemas for non-owned endpoints, exact frontend session transport, and current-active endpoint alignment remain in `open-gaps.md`.
