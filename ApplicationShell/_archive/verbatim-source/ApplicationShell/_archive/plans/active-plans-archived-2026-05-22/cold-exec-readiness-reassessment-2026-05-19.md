---

## Supersession note — SemanticShell User Management correction — 2026-05-21

This readiness, QA, or repair artifact is historical. Any user-management ownership, endpoint, placement, route, or implementation-readiness statement that conflicts with [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], or [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] is superseded. Base User Management is first-class SemanticShell TopBar/OverlayHost UI with shell-owned backend machinery.
id: cold-exec-readiness-reassessment-2026-05-19
status: active
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/execution-packets/README.md
  - ApplicationShell/plans/execution-packet-projection-model-2026-05-19.md
  - ApplicationShell/plans/verification/contract-gap-closure-cold-ready-verification-2026-05-19.md
  - ApplicationShell/tools/readiness-report.py
testingDeps:
  - ApplicationShell/tools/readiness-report.py
  - ApplicationShell/tools/validate-contract-packs.py
  - ApplicationShell/tools/validate-contract-methodology.py
  - ApplicationShell/tools/validate-contract-artifacts.py
  - ApplicationShell/backend/pom.xml
  - ApplicationShell/frontend/package.json
---

# Cold Exec Readiness Reassessment — 2026-05-19

## Council verdict

ApplicationShell is not ready for broad cold execution.

The next narrow backend packet, [[ApplicationShell/execution-packets/wave-01-backend-foundation/002-users-session/packet]], is now reconciled and packet-ready, but not implemented.

## Current measured baseline

Last local baseline:

- 32 contract packs total.
- 32/32 have schemas/examples/tests.
- 32/32 have REQ/AC/TEST coverage.
- 32/32 have executable checks.
- 0 open gap items.
- 0 strict artifact errors.
- 0 broken dependency paths.
- 0 broken wikilinks.
- 0 stale codegen target findings.
- 2 accepted non-strict DDL scan findings:
  - `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/connection-profiles.sql`
  - `ApplicationShell/LeumitDB/04-contracts/users/persistence/users.sql`
- Backend smoke test passes.
- Frontend typecheck/lint/style-boundary/tests/build pass.
- Packet 001 is verified.
- Packet 002 is packet-ready after reconciliation, but not implemented.
- Packets 003–009 are planned only.

## Readiness interpretation

- Contract pack structure is strong enough to support packet work.
- The actual product runtime is still mostly scaffold.
- Packet-level discipline is now the main blocker.
- Do not execute rows 003–009 until they have concrete packet folders with owned files, commands, fixtures, and acceptance checks.

## Lane A — Reconcile current readiness notes

### A1. Current readiness summary

- [x] Add or update one current readiness summary linked from [[ApplicationShell/execution-packets/README]].
- [x] Mark older readiness/verification notes that contain stale counts as superseded, without deleting them.
- [x] State clearly that packet 001 is verified, packet 002 is packet-ready/not implemented, and packets 003–009 are planned.

### A2. Packet state metadata

- [x] Decide whether packet 002 remains `packetState: ready` after reconciliation or is downgraded until split.
- [x] Align packet 002 `readiness:` with the packet state after the decision.
- [x] Add an explicit packet-ready checklist result to packet 002 `verification.md` before implementation starts.

## Lane B — Reconcile users/session packet before coding

### B1. API path contract

- [x] Align packet 002 endpoints with [[ApplicationShell/LeumitDB/04-contracts/users/api/openapi.yaml]].
- [x] Decide whether the implemented base is `/api/leumitdb/*` or packet-local `/api/*` and update all affected specs/packet text.
- [x] Decide admin path shape: `/users` under admin guard vs `/admin/users`.
- [x] Decide update method: `PUT /users/{userId}` vs `PATCH /admin/users/{userId}`.
- [x] Decide whether password change is part of `UpdateUserRequest` or a separate password endpoint.

### B2. Error-code contract

- [x] Align packet 002 error codes with [[ApplicationShell/LeumitDB/06-backend/user-management/spec]].
- [x] Keep one set of user API error codes across users contract, backend spec, OpenAPI examples, and packet acceptance checks.
- [x] Add packet acceptance checks for wrong password, disabled user, non-admin user, duplicate username, missing user, and invalid request.

### B3. Package and DTO boundary

- [x] Decide current packet DTO package: `com.leumitdb.access.dto`, `com.leumitdb.users.dto`, or generated package.
- [x] Update [[ApplicationShell/backend/README]] and [[ApplicationShell/LeumitDB/06-backend/user-management/spec]] to match the packet decision.
- [x] If DTOs stay manual for packet 002, state that generated DTOs are deferred and list what later replaces them.

### B4. Security and session details

- [x] Add the CSRF decision for cookie-backed frontend sessions.
- [x] Scope HTTP Basic to future Avatica use or explicitly defer it from packet 002.
- [x] Add tests/assertions that responses and logs do not include passwords, password hashes, session ids, reset values, or cookies.
- [x] Verify disabled-user session invalidation behavior is either implemented in packet 002 or explicitly deferred.

### B5. Packet size

Decision: keep packet 002 as one packet for now; split only if implementation stalls.

- [x] Decide whether packet 002 stays one packet or splits into:
  - optional future split: 002a persistence/repository/bootstrap admin;
  - optional future split: 002b login/logout/me/session;
  - optional future split: 002c admin user CRUD/password changes;
  - optional future split: 002d no-secret and session invalidation checks.
- No split was applied in this pass.

## Lane C — Generated/manual contract boundary

### C1. Current generator mode

- [x] State clearly that current codegen validates manifests and does not generate DTO/API files.
- [x] Decide when real generated artifacts become required.
- [x] Add a failure condition for packets that claim generated DTOs before generator output exists.

### C2. Package convention

- [x] Choose one backend generated package convention.
- [x] Align codegen manifests, backend README, and backend specs with that convention.
- [x] Keep manual implementation packages separate from generated packages.

## Lane D — Executable contract checks that still matter

### D1. DDL assertions

- [x] Replace or supplement the two accepted non-strict DDL findings with exact assertions for table names, columns, nullability, uniqueness, and key constraints.
- [x] Apply this first to users and IBM i connection profiles.

### D2. High-value behavior checks

- [ ] For users/session, convert prose TEST items into executable backend tests where feasible.
- [ ] For connection profiles, require crypto/redaction tests before packet 003 can become ready.
- [ ] For operation events, require a runtime secret scan test beyond simple schema pattern checks.

## Lane E — Promote execution packets one at a time

### E1. Packet 003: connection profiles and active runtime

- [ ] Create packet folder only after packet 002 verifies.
- [ ] List exact owned files, migrations, tests, commands, fixtures, and forbidden files.
- [ ] Include AES-GCM config fail-closed behavior, per-user profile scope, active runtime connection, and redaction checks.

### E2. Packet 004: command dispatcher and operation events

- [ ] Create packet folder after user/profile basics verify.
- [ ] Include command route, validation response shape, operation dialog event stream, and no-secret event tests.

### E3. Packet 005: metadata fixtures

- [ ] Define the IBM i fixture environment or explicit skip/fail reporter.
- [ ] Define seed/reset commands and required libraries/files for no-mock metadata tests.

### E4. Packet 006: metadata import and refresh

- [ ] Create packet folder after active runtime connection and metadata fixtures are ready.
- [ ] Include L0 object import/refresh, relationship validation, object deletion effects, and fixture-backed checks.

### E5. Packet 007: VDB model, compile, publish

- [ ] Create packet folder after metadata import/refresh verifies.
- [ ] Include L1/L2/L3 model ownership, Calcite mapping, validation issues, preview query limit, and publish checks.

### E6. Packet 008: Avatica endpoint

- [ ] Create packet folder after users/session, connection profiles, and published VDB fixture verify.
- [ ] Include JDBC URL shape, LeumitDB username/password login, per-user connection profile resolution, and no-password URL/log/status checks.

### E7. Packet 009: no-mock Playwright E2E

- [ ] Create packet folder after packets 001–008 verify.
- [ ] Include login → connection profile → connect → import/refresh → publish → Avatica/query smoke path.
- [ ] Include skip/fail accounting for missing external IBM i/Avatica prerequisites.

## Lane F — Frontend selector and UI test readiness

### F1. Selector convention

- [x] Freeze one selector naming convention across shell and LeumitDB product screens.
- [ ] Add a selector manifest or conformance check for documented screen element ids.
- [x] Keep command/action ids separate from element ids where needed.

### F2. Playwright scaffold

- [ ] Add Playwright project only when it can run without mocks or report explicit skips.
- [x] Keep tests scripted and stable; avoid agent-freestyle browser flows as the primary test artifact.

## Lane G — CI/readiness reporting

### G1. Packet metrics

- [x] Extend readiness reporting or add a packet checker that counts planned/ready/implemented/verified packets.
- [x] Fail packet-ready checks when a packet has unresolved API/spec mismatches.
- [ ] Report external fixture skips separately from pass/fail.

### G2. One-command verification

- [x] Define a single command or script that runs validators, backend tests, frontend checks, codegen checks, and packet checks.
- [x] Keep E2E/no-mock checks separate until their fixtures are available, but make skip accounting visible.

## Immediate recommended next action

Implement packet 002 next, or split it first if smaller work slices are preferred.

## Intervention needed

No product decision is required immediately. The existing users OpenAPI contract is the tie-breaker for packet 002.
