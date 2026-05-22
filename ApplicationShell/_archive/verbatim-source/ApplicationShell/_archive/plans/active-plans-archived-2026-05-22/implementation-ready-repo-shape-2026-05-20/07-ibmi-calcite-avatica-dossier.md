---
id: appshell-implementation-ready-ibmi-calcite-avatica-dossier-2026-05-20
status: draft
kind: plan
owner: LeumitDB
readiness: structured
implementationDeps:
  - ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
  - ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
  - ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
  - ApplicationShell/LeumitDB/06-backend/resources/README.md
testingDeps: []
---

# Lane OC-BACKEND — IBM i, Calcite, and Avatica Dossier

## Objective

Produce complete local backend/domain dossiers for IBM i metadata import, Calcite schema generation, and Avatica runtime so future backend packets do not depend on memory, upstream links, or broad donor inspection.

## Contractor and subagents

- Orchestrator-Contractor: OC-BACKEND.
- IBM i inventory subagent: inspect L0 import specs/resources, QSYS2 snippets, type mapping caveats, access-path notes, and current backend scaffold.
- Calcite inventory subagent: inspect Calcite API resources and source-pack mappings.
- Avatica inventory subagent: inspect Avatica runtime resources and URL/health contracts.
- Dossier author subagent: consolidate local prose, SQL snippets, Java templates, and decision tables.
- Quality subagent: verify object classes, type caveats, and unavailable-environment behavior are concrete.

## Owned files

- `ApplicationShell/LeumitDB/06-backend/resources/README.md`
- New allowed file: `ApplicationShell/LeumitDB/06-backend/resources/ibmi/ibmi-l0-import-implementation-dossier.md`
- New allowed file: `ApplicationShell/LeumitDB/06-backend/resources/calcite/calcite-schema-implementation-dossier.md`
- New allowed file: `ApplicationShell/LeumitDB/06-backend/resources/avatica/avatica-runtime-implementation-dossier.md`
- Backend spec files may be updated only to link these dossiers and correct readiness labels:
  - `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md`
  - `ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md`
  - `ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md`
- `ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/07-ibmi-calcite-avatica-dossier.md`

## Forbidden files

- `ApplicationShell/backend/src/main/java/**` except read-only inspection.
- Frontend files.
- Contract schemas unless a separate contract-owned task is created.
- `.obsidian/**`.

## Required IBM i dossier contents

Create `ApplicationShell/LeumitDB/06-backend/resources/ibmi/ibmi-l0-import-implementation-dossier.md` with:

1. IBM i object classes in scope: PF, LF, JLF, IX, table, view, schema/library.
2. QSYS2/JDBC metadata query strategy with bind parameters and expected result columns.
3. Whitelist import-scope behavior and forbidden broad catalog import rule.
4. SQL-visible L0 import result model: relations, columns, access paths, dependencies, constraints, diagnostics.
5. Type/nullability/CCSID caveats: numeric/date/time, binary, `DECFLOAT`, `XML`, `ROWID`, CCSID, bidi, nullable, generated/default columns.
6. Authority and unavailable-environment behavior: how tests skip/report without secrets.
7. Java service/repository template for import phases, diagnostics, and operation progress.
8. Dependency impact table: if QSYS2 query shape, JT400 property, or L0 DTO changes, which specs/contracts/tests/templates update.

## Required Calcite dossier contents

Create `ApplicationShell/LeumitDB/06-backend/resources/calcite/calcite-schema-implementation-dossier.md` with:

1. Namespace mapping from L0/L1 to Calcite schemas/tables/columns.
2. Concrete API usage for `SchemaFactory`, `SchemaPlus`, `Table`, `ProjectableFilterableTable`, `Statistic`, `RelDataTypeFactory`, and `SqlTypeName` where consumed.
3. Type mapping table from SQL-visible IBM i metadata to Calcite types, including unsupported/diagnostic behavior.
4. Java templates for schema factory, table implementation, row type creation, statistics, and filter/project scan boundary.
5. Validation/failure behavior for unknown relation, unsupported type, stale snapshot, and invalid namespace.
6. Dependency impact table for Calcite version/API changes.

## Required Avatica dossier contents

Create `ApplicationShell/LeumitDB/06-backend/resources/avatica/avatica-runtime-implementation-dossier.md` with:

1. Avatica runtime role and boundary: serving compiled virtual database snapshots, not live metadata import.
2. Driver/server URL behavior and connection lifecycle.
3. Health, diagnostics, and operation progress behavior.
4. Error propagation from Calcite planning/execution to frontend diagnostics.
5. Java/Spring template for server lifecycle, config, and health endpoint shape.
6. Dependency impact table for Avatica/Calcite version changes and URL contract changes.

## Implementation tasks for next pass

### Task BACKEND-01 — IBM i import dossier

Acceptance:

- AC-BACKEND-01: Dossier contains concrete SQL snippets or pseudocode query templates with bind parameters for relation, column, access-path, dependency, and constraint import phases.
- AC-BACKEND-02: Dossier includes unavailable-environment behavior and no real secrets.
- AC-BACKEND-03: Dossier states exact files/tests that change if L0 DTO shape changes.

### Task BACKEND-02 — Calcite schema dossier

Acceptance:

- AC-BACKEND-04: Dossier includes concrete Java templates for schema factory/table/type creation.
- AC-BACKEND-05: Dossier includes type mapping and unsupported-type diagnostic policy.

### Task BACKEND-03 — Avatica runtime dossier

Acceptance:

- AC-BACKEND-06: Dossier includes concrete Java/Spring lifecycle template and health/diagnostics behavior.
- AC-BACKEND-07: Dossier separates metadata import, compile/publish, and Avatica serve responsibilities.

## Verification commands

```bash
rg -n "PF|LF|JLF|QSYS2|bind parameter|DECFLOAT|XML|ROWID|CCSID|unavailable-environment" ApplicationShell/LeumitDB/06-backend/resources/ibmi/ibmi-l0-import-implementation-dossier.md
rg -n "SchemaFactory|SchemaPlus|ProjectableFilterableTable|RelDataTypeFactory|SqlTypeName|Statistic" ApplicationShell/LeumitDB/06-backend/resources/calcite/calcite-schema-implementation-dossier.md
rg -n "Avatica|driver URL|connection lifecycle|health|diagnostics|Spring" ApplicationShell/LeumitDB/06-backend/resources/avatica/avatica-runtime-implementation-dossier.md
! rg -n "TBD|TODO|see docs|later|appropriate|link-only" ApplicationShell/LeumitDB/06-backend/resources/ibmi ApplicationShell/LeumitDB/06-backend/resources/calcite ApplicationShell/LeumitDB/06-backend/resources/avatica
python3 ApplicationShell/tools/validate-resource-standard.py
```

## Contractor checklist

- [ ] Inventory IBM i metadata import specs and resources.
- [ ] Inventory Calcite schema/runtime specs and resources.
- [ ] Inventory Avatica runtime specs and resources.
- [ ] Inspect backend scaffold and record current implementation absence/presence.
- [ ] Confirm owned and forbidden files before editing.
- [ ] Create IBM i L0 import dossier.
- [ ] Create Calcite schema dossier.
- [ ] Create Avatica runtime dossier.
- [ ] Add dependency security and secrets check results.
- [ ] Run verification commands or record blockers.
- [ ] Write lane handoff.

## Security acceptance for IBM i lane

- [ ] Dossier defines required env vars using placeholder names only.
- [ ] Dossier defines disabled-by-default live access.
- [ ] Dossier defines deterministic skipped/blocked behavior when IBM i is unavailable.
- [ ] Dossier defines redaction for diagnostics and logs.
- [ ] Dossier forbids broad catalog import without an explicit whitelist.
- [ ] Dossier includes no real IBM i host/user/password/connection string.

## Dependency security checklist

- [ ] Every new npm dependency uses an exact or bounded version, not `latest`, `*`, git URL, or tarball URL.
- [ ] Lockfile changes are reviewed and included in the handoff.
- [ ] `pnpm --dir ApplicationShell/frontend audit` is run when frontend dependencies change, or any exception is recorded.
- [ ] Every new Maven dependency has a declared version source: parent/BOM/property/direct version.
- [ ] `mvn -f ApplicationShell/backend/pom.xml test` is run when backend dependencies change.
- [ ] No postinstall/build-time code generation dependency is added without explicit justification.
- [ ] Dependency impact table includes security impact, transitive risk, and removal/fallback plan.
- [ ] Existing frontend `"latest"` dependency specifiers are either pinned during this plan or explicitly marked as a blocker to implementation-ready dependency security.

## Completion checklist

### IBM i

- [ ] Relation import query template exists.
- [ ] Column import query template exists.
- [ ] Access-path import query template exists.
- [ ] Dependency import query template exists.
- [ ] Constraint import query template exists.
- [ ] Every query template names bind parameters.
- [ ] Type caveat table covers numeric.
- [ ] Type caveat table covers date/time.
- [ ] Type caveat table covers binary.
- [ ] Type caveat table covers `DECFLOAT`.
- [ ] Type caveat table covers `XML`.
- [ ] Type caveat table covers `ROWID`.
- [ ] Type caveat table covers CCSID.
- [ ] Type caveat table covers bidi.
- [ ] Type caveat table covers nullable.
- [ ] Type caveat table covers generated/default columns.
- [ ] Authority failure behavior is explicit.
- [ ] Unavailable-environment test behavior is explicit.
- [ ] No secrets or real hostnames are included.

### Calcite

- [ ] Namespace mapping is defined from L0/L1 to Calcite schema/table/column.
- [ ] Java template includes `SchemaFactory`.
- [ ] Java template includes `SchemaPlus`.
- [ ] Java template includes `Table`.
- [ ] Java template includes `ProjectableFilterableTable` or explicitly justifies a different table interface.
- [ ] Java template includes `Statistic` when statistics are in scope or explicitly says not in scope.
- [ ] Java template includes row type creation with `RelDataTypeFactory`.
- [ ] Java template maps to `SqlTypeName`.
- [ ] Type mapping table includes unsupported-type diagnostic behavior.
- [ ] Failure behavior covers unknown relation.
- [ ] Failure behavior covers unsupported type.
- [ ] Failure behavior covers stale snapshot.
- [ ] Failure behavior covers invalid namespace.

### Avatica

- [ ] Runtime boundary says Avatica serves compiled virtual snapshots, not live metadata import.
- [ ] URL behavior is documented.
- [ ] Connection lifecycle is documented.
- [ ] Health endpoint shape is documented.
- [ ] Diagnostics propagation is documented.
- [ ] Java/Spring lifecycle template exists.
- [ ] Failure behavior distinguishes planning errors.
- [ ] Failure behavior distinguishes execution errors.
- [ ] Failure behavior distinguishes connection errors.
- [ ] Failure behavior distinguishes config errors.

## Dossier usability checklist

- [ ] Names exact files future implementation packets will edit.
- [ ] Names exact dependencies/packages/imports.
- [ ] Includes at least one concrete code/template example.
- [ ] Includes failure behavior.
- [ ] Includes test/verification guidance.
- [ ] Includes dependency impact table.
- [ ] Contains no unresolved TODO/TBD/later/appropriate-control wording.
- [ ] Lists remaining blockers instead of hiding them.

## Lane Definition of Done

- [ ] All owned files edited intentionally.
- [ ] No forbidden files touched.
- [ ] No secrets included.
- [ ] Unavailable IBM i environment behavior documented.
- [ ] Unsupported type/authority/failure diagnostics documented.
- [ ] Dependency security checklist complete or blockers recorded.
- [ ] Verification commands run or blocker recorded.
- [ ] Lane handoff completed with changed files, commands, blockers, and follow-up slices.
