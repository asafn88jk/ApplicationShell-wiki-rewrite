---

## Supersession note — SemanticShell User Management correction — 2026-05-21

This readiness, QA, or repair artifact is historical. Any user-management ownership, endpoint, placement, route, or implementation-readiness statement that conflicts with [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], or [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] is superseded. Base User Management is first-class SemanticShell TopBar/OverlayHost UI with shell-owned backend machinery.
id: final-cold-exec-readiness-plan-2026-05-19
status: active
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/cold-exec-readiness-reassessment-2026-05-19.md
  - ApplicationShell/plans/verification/current-cold-exec-readiness-2026-05-19.md
  - ApplicationShell/execution-packets/README.md
  - ApplicationShell/execution-packets/wave-01-backend-foundation/002-users-session/packet.md
  - ApplicationShell/tools/check-cold-readiness.sh
testingDeps:
  - ApplicationShell/tools/check-cold-readiness.sh
---

# Final Cold Exec Readiness Plan — 2026-05-19

## Goal

Make ApplicationShell cold-exec ready for the next implementation packet.

Target state:

- Packet 002 has no contradictions that require guessing.
- Cold-exec artifacts are not `status: draft`.
- Readiness tooling catches packet/spec drift that blocked the last council pass.
- Packet 003+ remain planned until packet 002 is implemented and verified.

## Execution model

Run lanes in parallel when file ownership does not overlap. Integrate in main thread and run the final gate.

## Lane A — Users table and DDL reconciliation

### A1. Canonical table shape

- [x] Use `leumitdb_users` everywhere for users persistence.
- [x] Align packet 002 required columns with [[ApplicationShell/LeumitDB/04-contracts/users/persistence/users.sql]].
- [x] Remove stale singular users-table references from packet 002, handoff, backend spec, and users requirements.
- [x] Align password column type with contract SQL: `password_hash text not null`.
- [x] Do not claim boolean defaults unless contract SQL defines them.

### A2. Generated/package drift

- [x] Align backend-root generated package docs with `com.applicationshell.generated.leumitdb.*`.
- [x] Re-run grep for stale generated package references.

## Lane B — Session security reconciliation

### B1. CSRF contract

- [x] Pick the concrete Spring CSRF pattern for packet 002.
- [x] Name the cookie/header/request behavior in packet 002 and backend spec.
- [x] Add required tests for login/logout/admin writes.

### B2. HTTP Basic handoff

- [x] Decide Basic is deferred to Avatica packet unless packet 002 implements path-scoped Basic.
- [x] Remove Basic from packet 002 handoff if deferred.
- [x] Keep `/api/leumitdb/**` browser session endpoints free of Basic challenges.

### B3. Disabled existing sessions

- [x] Add explicit packet 002 acceptance for already-authenticated disabled users.
- [x] Add verification evidence requirements for session invalidation or forced rejection after disable.

## Lane C — Packet-ready evidence and draft cleanup

### C1. Packet-ready checklist

- [x] Add a visible pre-implementation packet-ready checklist to packet 002 verification.
- [x] Mark checklist complete after this reconciliation pass.
- [x] Keep post-implementation checklist separate.

### C2. Status cleanup

- [x] Cold-exec plan and verification artifacts are not `status: draft`.
- [x] Packet 001 artifacts are `status: completed`.
- [x] Packet 002 artifacts are `status: active` with `readiness: packet-ready`.
- [x] Execution packet index is `status: active`.
- [x] Do not mass-change unrelated draft specs in this pass.

## Lane D — Tooling hardening

### D1. Packet/spec drift checks

- [x] Add strict readiness checks for packet 002 users table name and required DDL snippets.
- [x] Add strict readiness checks for packet 002 Basic/CSRF/handoff contradictions.
- [x] Add unit tests for the new readiness checks.

### D2. Draft-artifact check

- [x] Add a checker for draft status under cold-exec artifact roots.
- [x] Wire it into [[ApplicationShell/tools/check-cold-readiness.sh]].
- [x] Keep scope narrow: execution packets, cold-exec plans, current readiness verification.

## Lane E — Final verification

### E1. Run local gate

- [x] Run `ApplicationShell/tools/check-cold-readiness.sh`.
- [x] Confirm packet readiness issues: 0.
- [x] Confirm cold-exec draft artifacts: 0.
- [x] Confirm ApplicationShell diff check passes.

### E2. Final readiness statement

- [x] Update [[ApplicationShell/plans/verification/current-cold-exec-readiness-2026-05-19]] after the gate.
- [x] State packet 002 is ready for implementation and packet 003+ remain planned.

## Stop condition

Stop after packet 002 is cold-exec ready. Do not implement packet 002 in this plan.
