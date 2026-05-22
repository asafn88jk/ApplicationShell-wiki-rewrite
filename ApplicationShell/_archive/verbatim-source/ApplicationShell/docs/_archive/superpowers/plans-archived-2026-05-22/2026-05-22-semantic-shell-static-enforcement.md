# Semantic Shell Static Enforcement — First Pass

Created: 2026-05-22 02:26 IDT
Implementation repo: `implementations/leumitdb`

## Intent

The backend must stop treating relational storage as canonical state. LeumitDB is a Semantic Shell implementation: canonical state must be RDF/Jena/Turtle with SHACL validation, while JDBC/JT400/Calcite/Avatica remain runtime or adapter concerns only.

This pass intentionally installs failing guardrails before the backend migration is complete. The backend is allowed to be red until the relational/H2/Flyway/JPA implementation is removed or quarantined behind explicitly allowed external adapter boundaries.

## Implemented guardrails

- [x] Maven Enforcer bans relational canonical-state dependencies in `backend/pom.xml`.
  - [x] `com.h2database:h2`
  - [x] `org.flywaydb:flyway-core`
  - [x] `org.springframework.boot:spring-boot-starter-data-jpa`
  - [x] `org.hibernate.orm:*`
- [x] Backend command contract marker added.
  - [x] `SemanticValidationPlan`
  - [x] `SemanticApplyCommandHandler<P>`
- [x] ArchUnit rules added to `ArchitectureRulesTest`.
  - [x] no relational/JPA/Flyway/JdbcTemplate canonical state outside adapter/runtime boundaries
  - [x] backend mutating HTTP endpoints must enter through command runtime
  - [x] command handlers must declare semantic validation plans
- [x] Semgrep static rules added.
  - [x] JPA/Flyway imports forbidden
  - [x] JdbcTemplate forbidden outside external adapter/runtime boundaries
  - [x] mutating REST annotations forbidden outside command runtime
  - [x] plain `LeumitDbCommandHandler` without `SemanticApplyCommandHandler` forbidden
  - [x] command inventory apply/operation/job rows must mention semantic validation, SHACL, or Jena
- [x] Semantic Shell guard script added.
  - [x] dependency scan
  - [x] Java import scan
  - [x] command-handler contract scan
  - [x] command-inventory semantic validation scan
  - [x] SHACL resource presence scan
- [x] `pnpm run lint` now includes semantic-shell enforcement.

## Verification results

These failures are expected and desired in this phase: they prove the guardrails catch the current wrong architecture.

### `pnpm run semgrep:validate`

- [x] PASS
- Result: Semgrep configuration is valid; 23 rules found.

### `pnpm run check:semgrep`

- [x] FAILS AS EXPECTED
- Result: 51 blocking findings.
- Main classes of findings:
  - [x] JPA canonical-state entities/repositories still exist.
  - [x] JdbcTemplate canonical-state repositories still exist.
  - [x] mutating REST controllers bypass command runtime.
  - [x] command handlers exist without semantic validation plans.

### `pnpm run lint`

- [x] FAILS AS EXPECTED
- Earlier stages pass:
  - [x] frontend ESLint
  - [x] shell policy check
  - [x] dependency-cruiser architecture check
- Fails at Semgrep with the 51 blocking backend findings above.

### `mvn -f backend/pom.xml validate`

- [x] FAILS AS EXPECTED
- Fails on Maven Enforcer because banned relational dependencies are still present:
  - [x] `spring-boot-starter-data-jpa`
  - [x] `flyway-core`
  - [x] `h2`

### `mvn -f backend/pom.xml -Denforcer.skip=true -Dtest=ArchitectureRulesTest test`

- [x] FAILS AS EXPECTED
- Fails strict architecture rules:
  - [x] relational canonical-state dependency rule: 289 violations in current code/test graph
  - [x] mutating REST endpoint rule
  - [x] command semantic-validation contract rule

### `pnpm run check:semantic-shell`

- [x] FAILS AS EXPECTED
- Findings include:
  - [x] banned dependencies still present in `backend/pom.xml`
  - [x] relational imports outside allowed adapter boundary
  - [x] command handlers without `SemanticApplyCommandHandler`
  - [x] command inventory rows missing explicit semantic validation language

## Current red backlog unlocked by these guardrails

### Remove relational canonical state

- [ ] Remove H2 dependency.
- [ ] Remove Flyway dependency and migrations as canonical state.
- [ ] Remove Spring Data JPA dependency.
- [ ] Replace `LeumitUser` JPA entity with RDF-backed user/account resource model.
- [ ] Replace `IbmiConnectionProfile` JPA entity with RDF-backed profile resource model.
- [ ] Replace `JpaRepository` interfaces with Jena-backed repositories/services.
- [ ] Replace JdbcTemplate repositories that store product state with Jena/TDB2/Turtle repositories.
- [ ] Keep direct JDBC/JT400 only at IBM i adapter/runtime boundaries.
- [ ] Keep Calcite/Avatica JDBC only as query/runtime boundary, not shell state.

### Make command runtime mandatory

- [ ] Move user create/update/delete through command runtime.
- [ ] Move login/logout decision through an explicit shell/auth command boundary or document a non-mutating exception.
- [ ] Move connection profile create/update/delete/test/connect/disconnect through command runtime.
- [ ] Move metadata set create/update/import through command runtime.
- [ ] Move VDB create/save/validate/compile/publish through command runtime.
- [ ] Move operation progress/log/success/failure transitions through command runtime or make operation runtime an explicit allowed event sink.

### Add semantic validation contracts

- [ ] Every mutating command handler implements `SemanticApplyCommandHandler<P>`.
- [ ] Every mutating command declares candidate graph source.
- [ ] Every mutating command declares SHACL shape resources.
- [ ] Command runtime executes Jena/SHACL validation before commit.
- [ ] Failed validation returns structured command feedback, not partial state.
- [ ] Update command inventory so every apply/operation/job command names semantic validation.

### SHACL/Jena persistence readiness

- [ ] Define core SHACL shape modules for users, connection profiles, metadata catalog, VDB, L1 mappings, augmented schemas, and runtime operation state.
- [ ] Define named graph layout.
- [ ] Define Turtle import/export path for durable state.
- [ ] Define TDB2 or equivalent local RDF dataset lifecycle.
- [ ] Define migration/import from current mock/H2 state only if useful; otherwise delete mock data and restart from semantic state.

## Notes

This is deliberately a hard stop. Any agent trying to sneak H2/JPA/Flyway/JdbcTemplate canonical state back into the backend now gets caught by at least one layer: Maven Enforcer, ArchUnit, Semgrep, or the shell guard script. Tiny net, very sharp teeth.
