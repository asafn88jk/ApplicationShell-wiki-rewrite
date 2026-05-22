
# Users Contract Test Notes

- Login accepts enabled `asaf/secret` and `GET /me` returns `username`, `enabled`, `admin` only.
- Disabled user login is rejected and cannot connect through Avatica.
- Wrong password returns typed error and creates no frontend session.
- Non-admin user cannot call `/users` endpoints.
- User list/create/update responses never include `password`, `passwordHash`, or password reset-code fields.
- Create/update schemas reject unknown response-like password hash fields.

## Traceability

- TEST-users-schema-examples: Validate `examples/valid/create-user.json`, `examples/valid/login-request.json`, and `examples/valid/me-response.json`; assert invalid examples fail their schemas. Covers REQ-users-password-write-only, REQ-users-user-view-shape, AC-users-valid-examples-match-schemas, and AC-users-invalid-examples-fail-schemas.
- TEST-users-login-me-no-secret-state: Login as enabled `asaf/secret`, call `/me`, and assert only `username`, `enabled`, and `admin` are returned. Covers REQ-users-local-credentials, REQ-users-enabled-gates-access, REQ-users-user-view-shape, and AC-users-me-omits-secret-state.
- TEST-users-admin-and-disabled-guards: Verify disabled users cannot use frontend or Avatica login and non-admin users cannot access `/users` management endpoints. Covers REQ-users-enabled-gates-access, REQ-users-admin-only-management, AC-users-disabled-rejected, and AC-users-admin-gate-enforced.
- TEST-users-password-hashing-session-bootstrap: Verify create/reset/bootstrap store `{bcrypt}` BCrypt strength `12` hashes, login rotates `leumitdb_session`, logout invalidates it, disabled-user sessions are rejected, and bootstrap admin runs only for empty user tables with non-blank bootstrap credentials. Covers REQ-users-password-hashing, REQ-users-password-hash-migration, REQ-users-frontend-session, REQ-users-avatica-basic-session-independent, REQ-users-bootstrap-admin, AC-users-password-policy-fixed, AC-users-session-fixed, and AC-users-bootstrap-admin-fixed.
