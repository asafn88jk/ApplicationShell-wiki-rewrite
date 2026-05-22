# Wave 2C SHACL Apply Validation Gate Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development.

**Goal:** Ensure every backend mutation command validates JSON schema and SHACL/Jena semantic constraints before durable state changes.

**Architecture:** Apply/operation/job handlers declare `SemanticValidationPlan`; command runtime executes schema validation and SHACL shapes against proposed graph deltas before commit.

## Tasks

- [x] Define SHACL/Turtle resource directory and shape registry contract.
- [x] Add initial shapes for semantic users, connection profiles, metadata sets, VDB working state, and compiled VDB artifacts. *(Relationship endpoint compatibility/import boundedness/no-Avatica-authoring need deeper domain shapes after test migration.)*
- [x] Implement command-facing semantic validation using Jena SHACL.
- [x] Wire command runtime to run validation before `SemanticApplyCommandHandler` mutation.
- [x] Map SHACL results to validation issue shape with `source: jena-shacl`.
- [ ] Add tests proving invalid graph deltas are rejected before mutation. *(Blocked by relational-era test compilation; main-source compile/guards verified.)*

## Verification

```bash
cd implementations/leumitdb
mvn -f backend/pom.xml test
pnpm run check:semantic-shell
```

## Execution note — 2026-05-22 04:16 IDT

- [x] Added `SemanticCommandValidationService` to execute declared `SemanticValidationPlan` resources against the declared Jena named graph before invoking semantic apply handlers.
- [x] `LeumitDbCommandDispatcher` now rejects non-conforming semantic graphs with `source: jena-shacl` validation issues before handler mutation.
- [x] `ShaclValidationService` is now a Spring bean.
- [x] Extended `semantic-shapes.ttl` with first Semantic Shell domain shapes for users, IBM i connection profiles, metadata sets, virtual databases, and compiled VDB artifacts.
- [x] Verified `mvn -f backend/pom.xml compile -DskipTests`, `pnpm run check:semantic-shell`, and `pnpm run contracts:check`.
- [ ] `mvn -f backend/pom.xml test -DskipTests` still fails in test compilation because relational-era tests import JdbcTemplate/H2/JPA. Do not reintroduce relational dependencies; migrate tests to semantic fixtures.
- [ ] `pnpm run check:semgrep` still fails on mutating REST endpoints outside command runtime; route those endpoints through command runtime next.
- [ ] Current runtime validates the declared graph state before handler execution. True candidate-delta validation requires handlers to stage proposed graph changes before commit; that is the next refinement once mutating REST routes are converted into command handlers.

## No-exceptions enforcement — 2026-05-22 04:30 IDT

- [x] Promoted the mutating REST ban into `pnpm run check:semantic-shell`; it is no longer only a Semgrep finding.
- [x] The only permitted mutating HTTP ingress is the command runtime endpoint (`CommandController`). Domain/login/profile/catalog/VDB/operation controllers now hard-fail the core Semantic Shell guard if they expose `POST`, `PUT`, `PATCH`, or `DELETE`.
- [x] Verified `pnpm run check:semantic-shell` fails on exactly the current mutating REST controllers. This is intentional enforcement breakage.
- [x] Verified `mvn -f backend/pom.xml compile -DskipTests` and `pnpm run contracts:check` still pass.
- [ ] Next repair: replace or remove each failing mutating REST method by routing through command handlers with candidate graph staging and SHACL validation.
