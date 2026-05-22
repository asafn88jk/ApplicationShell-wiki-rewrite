---
id: leumitdb-users-requirements
status: active
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/users/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Users Requirements

## Boundary correction — shell-owned user management — 2026-05-21

These requirements are retained for host-adapter user/session persistence and Avatica identity. Base user-management UI, admin CRUD semantics, password reset behavior, and product access-matrix extension are governed by [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]].

## Requirements

- REQ-users-local-credentials: Frontend login and Avatica login authenticate host shell users with `username` and `password` fields defined by `LoginRequest`; no alternate login methods are in scope.
- REQ-users-enabled-gates-access: `enabled=false` users cannot use the frontend or open Avatica connections.
- REQ-users-admin-only-management: Listing, creating, updating, and deleting shell users are SemanticShell admin-only operations; LeumitDB may only provide the host adapter.
- REQ-users-password-write-only: Password values are request-only inputs, and API response DTOs expose neither plaintext password nor `password_hash` data.
- REQ-users-user-view-shape: Public user responses use `UserView` with `id`, `username`, `enabled`, and `admin`, and may add `displayName` only through a contract revision without exposing password data.
- REQ-users-persistence-shape: User persistence stores stable `id`, `username`, `password_hash`, `enabled`, `admin`, optional `display_name`, `created_at`, and `updated_at`, with non-blank username and password-hash checks.
- REQ-users-password-hashing: New and reset passwords are hashed with Spring Security BCrypt strength `12`, stored with a `{bcrypt}` prefix, and never stored or logged in plaintext.
- REQ-users-password-hash-migration: Legacy BCrypt hashes without a `{bcrypt}` prefix may be verified and rewritten with the current `{bcrypt}` format after successful login or password reset; unsupported hash formats reject login.
- REQ-users-frontend-session: Frontend login creates a server-side Spring Security HTTP session using the `leumitdb_session` cookie; login rotates the session id and logout invalidates it.
- REQ-users-avatica-basic-session-independent: Avatica login uses LeumitDB username/password via BASIC `avatica_user` and `avatica_password` and does not use the frontend browser session.
- REQ-users-bootstrap-admin: Bootstrap admin seeding runs only when the user table is empty and both bootstrap username/password values are non-blank; it creates one enabled admin user with a BCrypt hash and never creates a default password.
- REQ-users-object-owner-id: Object ownership uses `leumitdb_users.id`, not username.
- REQ-users-self-registration-absent: Self-registration is not implemented in this phase.
- REQ-users-error-envelope: User API errors use the declared `ErrorResponse` envelope shape while exact error code strings remain in `open-gaps.md`.

## Acceptance Criteria

- AC-users-valid-examples-match-schemas: `examples/valid/create-user.json`, `examples/valid/login-request.json`, and `examples/valid/me-response.json` validate against their owning schemas.
- AC-users-invalid-examples-fail-schemas: `examples/invalid/create-user-missing-password.json` and `examples/invalid/user-view-leaks-password-hash.json` fail the corresponding schema checks.
- AC-users-me-omits-secret-state: `GET /me`, login response, list response, create response, and update response contain only `UserView` fields for users.
- AC-users-disabled-rejected: Disabled users are rejected for frontend login and Avatica login.
- AC-users-admin-gate-enforced: Non-admin users are rejected from shell user-management endpoints and host adapter endpoints.
- AC-users-password-policy-fixed: Create, reset, and bootstrap admin flows store `{bcrypt}` hashes with strength `12`; API responses and logs omit plaintext and hashes.
- AC-users-session-fixed: Frontend login rotates `leumitdb_session`, logout invalidates it, and disabled users cannot keep or create sessions.
- AC-users-disabled-existing-session-rejected: If an admin disables an already-authenticated user, that user's next `/me` call or protected write returns `401` or `403`, and the server invalidates or rejects the existing session.
- AC-users-bootstrap-admin-fixed: Empty-database startup creates exactly one bootstrap admin only from non-blank bootstrap username/password configuration and fails closed otherwise.
- AC-users-open-gaps-retained: Exact user error code strings remain in `open-gaps.md` until shared backend error-contract work finalizes them.
