# Wave 2B Semantic Persistence / Jena Replacement Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development. Complete [[ApplicationShell/docs/superpowers/plans/2026-05-22-backend-persistence-decision-checkpoint.md]] first.

**Goal:** Remove H2/JPA/Flyway relational canonical state and replace it with semantic persistence that survives restart.

**Architecture:** Canonical state is persisted in Jena/Turtle named graphs. JSON may exist only for explicitly contracted config/secret/evidence roles.

## Tasks

- [x] Remove H2, Flyway, and Spring Data JPA dependencies from `backend/pom.xml`.
- [x] Add Jena dependency set selected for local persistent dataset use.
- [x] Create `SemanticStore` abstraction with transactional read/write APIs.
- [x] Implement Jena-backed store using the decided dataset location.
- [x] Replace user repository persistence.
- [x] Replace connection profile persistence.
- [x] Replace metadata catalog persistence.
- [x] Replace relationship overlay persistence.
- [x] Replace VDB working state/snapshot/artifact persistence.
- [ ] Add restart persistence tests for users, profiles, metadata imports, VDBs, snapshots. *(blocked by relational-era test fixtures still compiling against JdbcTemplate/H2/JPA; needs dedicated test migration pass.)*
- [x] Update semantic-shell guard allowlists so no relational imports remain. *(No allowlist relaxation; main-source relational imports removed.)*

## Verification

```bash
cd implementations/leumitdb
mvn -f backend/pom.xml test
pnpm run check:semantic-shell
```

## Execution note — 2026-05-22 04:04 IDT

- [x] `pnpm run check:semantic-shell` passes after removing main-source H2/JPA/Flyway/JdbcTemplate canonical-state usage.
- [x] `mvn -f backend/pom.xml compile -DskipTests` passes with the Maven enforcer active.
- [x] `pnpm run contracts:check` passes.
- [ ] `mvn -f backend/pom.xml test -DskipTests` fails during test compilation because old tests still import `JdbcTemplate`, embedded H2 builders, and JPA test annotations. This is desirable breakage, not a papered-over pass.
- [ ] `pnpm run check:semgrep` / `pnpm run lint` now fail only on mutating REST endpoints outside command runtime; relational canonical-state findings are gone.
- [x] Jena persistence caveat resolved: generic `payloadJson` projection removed; records now persist as first-class RDF field/array/object triples. SHACL domain shapes are still Wave 2C work.

## Caveat resolution — 2026-05-22 04:12 IDT

- [x] Removed the opaque `payloadJson` literal projection from `SemanticRecordStore`.
- [x] `SemanticRecordStore` now emits stable record subjects plus `urn:leumitdb:semantic:field/*` RDF properties. Nested objects and arrays are represented as owned RDF resources with ordered item triples.
- [x] Added semantic-shell guard coverage to reject future Java main-source `payloadJson` / `PAYLOAD` persistence regressions.
- [x] Verified `mvn -f backend/pom.xml compile -DskipTests`, `pnpm run check:semantic-shell`, and `pnpm run contracts:check`.
- [ ] Domain-specific SHACL shape coverage remains Wave 2C: the data is now inspectable RDF, but domain conformance constraints must still be encoded as Turtle shapes and executed before mutation.
