
# Frontend API Contract Test Notes

- Login, `/me`, users, and connection profile endpoints align with the users and IBM i connection profile packs.
- Frontend server-state cache never stores password values returned by backend because backend never returns them.
- Connection profile create/update requests may include IBM i password; response DTOs may only include `passwordSet`.
- Existing non-Lane-E endpoint schemas are intentionally referenced as owning packs/gaps rather than invented here.
- API client generation should consume Lane E packs for users and connection profiles, then compose them into a LeumitDB frontend API module.

## Traceability

- TEST-frontend-api-openapi-composition: Verify `api/openapi.yaml` references the users and IBM i connection profile packs with `x-contract-pack` for login, `/me`, users, and connection profile endpoints. Covers REQ-frontend-api-composed-entrypoint, REQ-frontend-api-owning-pack-schemas, and AC-frontend-api-openapi-links-owning-packs.
- TEST-frontend-api-error-envelope-schema: Validate `FrontendApiError.schema.json` for required error fields and rejection of undeclared fields. Covers REQ-frontend-api-error-envelope and AC-frontend-api-error-schema-valid.
- TEST-frontend-api-smoke-no-password-response: Run the frontend smoke sequence through login, profile create, connect, current-active read, and disconnect; assert profile responses do not contain IBM i password fields. Covers REQ-frontend-api-no-password-responses, REQ-frontend-api-profile-response-password-set, REQ-frontend-api-smoke-sequence, and AC-frontend-api-smoke-example-no-password-response.
- TEST-frontend-api-non-owned-endpoints-stay-referenced: Verify non-owned endpoint schemas remain referenced to owning packs or gaps rather than being invented here. Covers REQ-frontend-api-non-owned-endpoint-gaps and AC-frontend-api-open-gaps-retained.
