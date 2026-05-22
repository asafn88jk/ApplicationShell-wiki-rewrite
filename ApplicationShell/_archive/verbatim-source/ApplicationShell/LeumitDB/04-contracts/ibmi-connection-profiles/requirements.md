---
id: leumitdb-ibmi-connection-profiles-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# IBM i Connection Profiles Requirements

## Requirements

- REQ-ibmi-connection-profiles-owned-by-user: Each IBM i connection profile is owned by exactly one LeumitDB user, and profile names are unique within that owner.
- REQ-ibmi-connection-profiles-owner-scoped-operations: List, read, update, delete, test, connect, and disconnect operations are scoped to the authenticated LeumitDB user.
- REQ-ibmi-connection-profiles-ibmi-credentials-in-profile: IBM i username and password belong in the saved IBM i connection profile; create requires both and update may replace them.
- REQ-ibmi-connection-profiles-password-never-returned: API responses and frontend server-state cache expose `passwordSet` only and never expose IBM i password plaintext or encrypted persistence values.
- REQ-ibmi-connection-profiles-encrypted-at-rest: Persistence stores IBM i password only as non-blank `ibmi_password_encrypted` using the AES-GCM envelope in `persistence/rules.md`.
- REQ-ibmi-connection-profiles-key-config: The active encryption key is a 32-byte base64 backend secret with a configured key id; old keys may be configured for decrypt-only rotation, and keys are never stored in profile rows, API responses, logs, or operation events.
- REQ-ibmi-connection-profiles-no-custom-port: Profiles have no custom port field or column; runtime derives IBM i database host server port `8471` when `tlsEnabled=false` and `9471` when `tlsEnabled=true`.
- REQ-ibmi-connection-profiles-connect-request-empty: Connect request body carries no owner, profile name, or credential fields; owner comes from the LeumitDB session and profile name comes from the path.
- REQ-ibmi-connection-profiles-active-runtime-session: Connect sets the active runtime connection in the current server-side frontend HTTP session only after direct JT400 access succeeds; test does not set it and disconnect clears it.
- REQ-ibmi-connection-profiles-active-state-shape: Active state stores only `userId`, `connectionProfileId`, `connectionProfileName`, `connectedAt`, and `lastValidatedAt`; it never stores IBM i credentials, JDBC properties, or open connections.
- REQ-ibmi-connection-profiles-active-not-authoring-data: Active runtime connection is runtime/session state and is not persisted in the connection profile table.

## Acceptance Criteria

- AC-ibmi-connection-profiles-valid-examples-match-schemas: Valid create, update, connect, profile view, and active runtime examples validate against their owning schemas.
- AC-ibmi-connection-profiles-invalid-examples-fail-schemas: Missing IBM i password, custom `port`, and password-bearing view examples fail schema validation.
- AC-ibmi-connection-profiles-owner-isolation: The same profile name can exist for different LeumitDB users, and one user cannot read or mutate another user's profile.
- AC-ibmi-connection-profiles-test-vs-connect: `testConnectionProfile` opens and closes direct JT400 access without changing active runtime state, while `connectConnectionProfile` sets the current user's active runtime profile after successful access.
- AC-ibmi-connection-profiles-encryption-fixed: Create/update persist only AES-GCM envelope ciphertext with key id and never leak plaintext, ciphertext, key ids, keys, or JDBC properties in API responses or logs.
- AC-ibmi-connection-profiles-session-fixed: Current-active state is isolated by frontend session and user id, survives no logout, and is cleared when the active owned profile disappears.
- AC-ibmi-connection-profiles-delete-active-clears-current-user: Deleting the current user's active profile clears only that user's active runtime connection.
- AC-ibmi-connection-profiles-open-gaps-retained: JT400 property names/defaults outside the local verified packet and product TLS truststore rollout remain in `open-gaps.md`.
