# Wave 2 Execution Readiness Index

Created: 2026-05-22 03:45 IDT

Wave 1 is complete and committed. Guardrail self-tests confirmed:

- missing `contract-pack.json` fails `contracts:kernel`;
- broken valid L0 fixture fails `contracts:kernel`;
- stale generated command artifact fails `contracts:check`.

## Required Wave 2 mini-plans

Execute in this order unless a later blocker forces reordering:

1. [x] [[ApplicationShell/docs/superpowers/plans/2026-05-22-wave2a-command-inventory-migration.md]] — complete; strict local command drift is zero.
2. [ ] [[ApplicationShell/docs/superpowers/plans/2026-05-22-wave2b-semantic-persistence-jena-replacement.md]]
3. [ ] [[ApplicationShell/docs/superpowers/plans/2026-05-22-wave2c-shacl-apply-validation-gate.md]]
4. [ ] [[ApplicationShell/docs/superpowers/plans/2026-05-22-wave2d-avatica-runtime-enforcement.md]]
5. [ ] [[ApplicationShell/docs/superpowers/plans/2026-05-22-wave2e-frontend-generated-contract-migration.md]]
6. [ ] [[ApplicationShell/docs/superpowers/plans/2026-05-22-wave2f-style-theme-shell-cleanup.md]]

## Mandatory decision checkpoint before Wave 2B

Complete [[ApplicationShell/docs/superpowers/plans/2026-05-22-backend-persistence-decision-checkpoint.md]] before deleting or replacing relational persistence.

## Global Wave 2 acceptance

- [x] `cd implementations/leumitdb && pnpm run contracts:check` passes.
- [x] `cd implementations/leumitdb && pnpm run check:semantic-shell` passes or only fails on explicitly documented future Wave 3 product behavior.
- [x] No H2, JPA, Flyway, or relational canonical-state dependency remains in main-source/backend dependencies.
- [x] Command inventory strict mode is passing with no alias manifest.
- [x] Backend apply commands run JSON-schema validation plus SHACL/Jena semantic validation before mutation for registered `SemanticApplyCommandHandler`s. *(Candidate-delta staging remains a follow-up.)*
- [ ] Avatica endpoints cannot author/mutate working state and read active compiled snapshots only.
- [ ] Frontend backend-changing actions dispatch generated commands, not direct fetch/local DTO shadows.

## Wave 2B note — 2026-05-22

- Main backend compile and semantic-shell guard pass after relational dependency removal.
- Backend test compilation intentionally breaks on relational-era test fixtures; migrate tests to semantic fixtures before claiming backend test health.
- Semgrep still blocks mutating REST endpoints; route mutations through command runtime in Wave 2C/2E.

## Jena caveat resolution — 2026-05-22

- [x] Opaque `payloadJson` semantic-store projection removed.
- [x] Semantic guard now rejects future Java main-source payload-literal persistence regressions.
- [ ] Wave 2C still owns domain SHACL shape coverage and command-runtime validation before mutation.

## Wave 2C note — 2026-05-22

- Command dispatcher now runs declared SHACL/Jena validation for semantic apply handlers before invoking mutation logic.
- Domain shapes exist for first semantic store resources.
- Remaining blockers: relational-era test fixtures and mutating REST endpoints outside command runtime.

## No-exceptions command ingress enforcement — 2026-05-22

- [x] Core semantic guard now fails on every mutating REST endpoint outside `CommandController`.
- [x] Current expected failing controllers: admin users, self login/logout, metadata catalog, connections, VDB, connection profile, runtime connection, operations.
- [ ] Repair means command-runtime routing, not guard relaxation.
