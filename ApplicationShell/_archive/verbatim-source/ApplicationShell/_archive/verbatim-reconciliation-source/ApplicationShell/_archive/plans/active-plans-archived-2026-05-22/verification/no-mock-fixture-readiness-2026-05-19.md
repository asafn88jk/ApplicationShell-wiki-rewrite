---

## Supersession note — SemanticShell User Management correction — 2026-05-21

This verification/readiness artifact is historical. Any user-management ownership, endpoint, or implementation-readiness statement that conflicts with [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], or [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] is superseded. Base User Management is first-class SemanticShell TopBar/OverlayHost UI with shell-owned backend machinery.
id: no-mock-fixture-readiness-2026-05-19
status: draft
kind: verification
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md
  - ApplicationShell/LeumitDB/08-quality/backend-required-checks.md
  - ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack.md
  - ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql
testingDeps:
  - real IBM i test profile for LDBFIX fixture library
  - executable backend package
  - executable frontend Playwright package
date: 2026-05-19
---

# No-Mock Fixture Readiness Matrix — 2026-05-19

## Scope

Lane H defines documentation-only readiness for no-mock fixtures. It does not add backend code, frontend source, Playwright specs, seed loaders, or CI jobs.

This matrix is the handoff point for later implementation lanes that will wire backend/runtime fixtures and Playwright smoke checks.

## Fixture class definitions

| Class | Meaning | Allowed sources | Must not do |
|---|---|---|---|
| Contract example | Small valid/invalid artifact used to validate schema, command, API, or UI-binding semantics. | `04-contracts/**/examples/**`, `04-contracts/**/tests/**`, quality lint fixture folders. | Must not be treated as runtime seed data or proof that a real IBM i / Avatica path works. |
| Checker fixture | Positive/negative source snippet used by static quality tooling. | SemanticShell style/UI binding fixture folders and contract semantic validation examples. | Must not require external services or credentials. |
| Runtime fixture pack | Deterministic data, setup instructions, expected results, or query files intended to run against real services without mocks. | `ApplicationShell/LeumitDB/06-backend/**/resources/fixtures/**`. | Must not contain real secrets, mock-only assumptions, or invented backend state. |
| Smoke path | Thin end-to-end path that proves a minimal real runtime can start, authenticate, connect, query, and render expected shell state. | [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]]. | Must not silently downgrade to mocked APIs. |

## Readiness states

| State | Meaning |
|---|---|
| Ready for docs | Fixture is documented with owner, target behavior, and no committed secrets. |
| Ready for local no-mock | Fixture can run locally once the implementation package exists and documented environment values are supplied. |
| Blocked by external fixture | Requires a real IBM i library/profile, Avatica endpoint, or destructive reset approval that is not part of this repository. |
| Contract-only | Example validates contract semantics only and is intentionally excluded from runtime smoke readiness. |

## Runtime fixture readiness matrix

| Fixture pack | Class | Primary file | Runtime purpose | Readiness | Blocking requirements |
|---|---|---|---|---|---|
| User / access ownership seed | Runtime fixture pack | [[ApplicationShell/LeumitDB/06-backend/user-management/resources/fixtures/access-ownership-e2e.sql|access-ownership-e2e.sql]] | Seed enabled admin, enabled analyst, disabled user, legacy bcrypt user, and per-user connection profiles. | Ready for docs | Backend persistence schema and a safe test database reset hook. |
| Avatica URL login examples | Contract example with smoke reference | [[ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples|jdbc-url-login-examples]] | Document canonical JDBC URL and LeumitDB credential use; feed local smoke tools after log scrubbing. | Contract-only until Avatica server exists | Running Avatica endpoint, published virtual database id, authenticated LeumitDB user, profile name. |
| L0 IBM i import pack | Runtime fixture pack | [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack|l0-import-fixture-pack]] | Create `LDBFIX` PF/LF/JLF/IX/SQL table/view/FK objects and import them from a real IBM i catalog. | Blocked by external fixture | Reachable IBM i test server, `LDBFIX` library setup permission, JT400/JDBC profile, idempotent cleanup agreement. |
| L0 expected results | Runtime expected-results artifact | [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-fixture-expected-results.json|l0-fixture-expected-results.json]] | Assert imported object identity, columns, access paths, constraints, relationships, and named-set/global-set rules. | Ready for docs | Must be regenerated only by fixture-owner review when import semantics change. |
| Saved state v1 | Runtime fixture pack | [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/fixtures/saved-state-v1.json|saved-state-v1.json]] | Restore deterministic authoring data without external IBM i state or passwords. | Ready for docs | Backend save/restore loader and password restoration policy implementation. |
| Operation event sequences | Checker fixture | [[ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/fixtures/operation-event-sequences.json|operation-event-sequences.json]] | Verify operation overlay progress, labels, and success event ordering. | Ready for docs | Event emitter implementation; no external service needed for sequence-only tests. |
| Command routing cases | Checker fixture | [[ApplicationShell/LeumitDB/06-backend/command-handlers/resources/fixtures/command-routing-cases.json|command-routing-cases.json]] | Verify command id to handler routing and operation overlay requirements. | Ready for docs | Command dispatcher implementation. Runtime execution still depends on each command fixture. |
| Compiled claims production model | Runtime fixture pack | [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json|compiled-model.claims-prod.json]] | Seed or compare a published Calcite model that contains no credentials and binds IBM i profile at runtime only. | Ready for docs | Compile/publish loader, matching authoring rows, active user profile, Avatica registry refresh. |
| Calcite smoke query | Smoke path fixture | [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql|smoke-query.sql]] | Query `BILLING.CLAIMS` through Avatica using `claims-prod` and `PROD` after publish/connect. | Blocked by external fixture | Running backend, Avatica server, published compiled model, user-owned `PROD` profile, reachable IBM i data for `BILLING.CLAIMS`. |
| Jena validation report mapping | Checker fixture | [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/fixtures/validation-report-mapping.json|validation-report-mapping.json]] | Map SHACL report facts to frontend validation targets. | Ready for docs | Jena validation adapter implementation. |
| Invalid virtual database | Checker fixture | [[ApplicationShell/LeumitDB/06-backend/validation/resources/fixtures/invalid-virtual-database.json|invalid-virtual-database.json]] | Produce deterministic validation issue for a missing imported metadata object. | Ready for docs | Validation service implementation. |

## Contract examples excluded from runtime readiness

The following packs are intentionally contract-only. They may contain invalid examples, minimal schemas, or synthetic ids for semantic validation:

- SemanticShell contract examples under `ApplicationShell/SemanticShell/04-contracts/**/examples/**`.
- LeumitDB contract examples under `ApplicationShell/LeumitDB/04-contracts/**/examples/**`.
- Contract test notes under `ApplicationShell/**/04-contracts/**/tests/**`.
- Style and UI binding fixture snippets referenced by [[ApplicationShell/SemanticShell/08-quality/style-enforcement]] and [[ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement]].

Runtime smoke lanes may link these examples for expected shapes, but they must use runtime fixture packs for seeded users, connection profiles, saved state, IBM i catalog objects, compiled model, and query data.

## Playwright no-mock smoke path

The planned smoke spec should follow [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]] selectors and keep one minimal happy path:

1. Load runtime seed data from [[ApplicationShell/LeumitDB/06-backend/user-management/resources/fixtures/access-ownership-e2e.sql|access-ownership-e2e.sql]] and [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/fixtures/saved-state-v1.json|saved-state-v1.json]].
2. If IBM i metadata import is in scope, ensure [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack|l0-import-fixture-pack]] has been applied to the real `LDBFIX` library.
3. Start backend and frontend against no-mock service URLs only.
4. Sign in through `login.username`, `login.password`, and `login.submit` as the enabled admin fixture user.
5. Open `activity.connections`, select `connections.explorer.profile.PROD`, run `connectionProfile.connect`, and assert `connectionProfile.status` plus OperationDialog behavior.
6. Open `activity.virtualDatabases`, select `virtualDatabases.explorer.vdb.claims`, run `virtualDatabase.compile` and `virtualDatabase.publish`, and assert blocking errors are absent.
7. Open `activity.management`, select `management.explorer.server.avatica`, assert `avatica.jdbcUrl` uses `claims-prod/PROD`, and copy URL through `avatica.copyJdbcUrl`.
8. Run the Avatica/JDBC smoke query from [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql|smoke-query.sql]] outside Playwright or through a test helper that fails the same job.
9. Return to the UI and assert `panel.previewResults` or the relevant command result panel shows a bounded result set; Preview 200 never renders more than 200 rows.

## Skip policy

- No-mock smoke may skip only when an explicit prerequisite is absent: real IBM i profile, `LDBFIX` library, backend package, frontend package, Avatica endpoint, safe database reset approval, or required secret environment variable.
- Skip output must name the missing prerequisite and link this matrix; silent fallback to mocks is a failure.
- Contract-pack, artifact, style-boundary, and resource-standard checks must not be skipped because external no-mock fixtures are unavailable.
- Once all prerequisites in this matrix are supplied, no-mock smoke failures block release for the affected lane.
- Fixture secrets come only from local environment or secret storage. Committed fixtures may include placeholder hashes, placeholder encrypted blobs, and example hostnames, but never real IBM i or LeumitDB passwords.
- Destructive fixture setup must require an explicit test-library name and may only target documented fixture libraries such as `LDBFIX`.

## Required follow-up owners

| Follow-up | Owner lane |
|---|---|
| Implement backend seed/reset loader for user, saved state, compiled model, and expected-results fixtures. | Backend implementation lane |
| Implement IBM i `LDBFIX` setup/cleanup script or runbook from the fixture pack. | Backend / infrastructure lane |
| Implement Playwright project and skip reporter for no-mock smoke. | Frontend E2E lane |
| Wire Avatica JDBC helper to execute `smoke-query.sql`. | Backend/runtime verification lane |

## Verification for this Lane H pass

This pass verifies documentation shape only. Runtime readiness remains partially blocked until implementation and external fixture prerequisites exist.
## Checks run — Lane H

| Command | Result |
|---|---|
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB --max-errors 200` | PASS, 218 notes |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200` | PASS, 109 notes |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19.md --max-errors 200` | PASS, 1 note |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/plans --max-errors 200` | FAIL on 6 pre-existing issues outside Lane H-owned file |
| `git diff --check -- ApplicationShell/LeumitDB/08-quality ApplicationShell/SemanticShell/08-quality ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md ApplicationShell/LeumitDB/06-backend ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19.md` | PASS |
