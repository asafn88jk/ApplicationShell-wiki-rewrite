---
id: leumitdb-backend-hardening-rollout-plan
status: completed
kind: plan
owner: LeumitDB
implementationDeps:
  - ApplicationShell/plans/implementation-roots-codegen-rollout.md
  - ApplicationShell/LeumitDB/06-backend/README.md
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md
  - ApplicationShell/LeumitDB/04-contracts/users/spec.md
testingDeps: []
---

# LeumitDB Backend Hardening Rollout Plan

Goal: turn LeumitDB backend specs into cold execution packets with concrete Java files, library usage, DDL, fixtures, and no-mock checks.

Do not execute this plan until [[ApplicationShell/plans/implementation-roots-codegen-rollout]] defines the concrete backend root and codegen path.

## Operating rules

- [x] Backend is concrete LeumitDB backend first.
  - [x] Extract reusable runtime only after concrete repetition exists.
- [x] Use current credential model.
  - [x] IBM i username/password live in per-user connection profiles.
  - [x] LeumitDB username/password are separate frontend/Avatica login credentials.
- [x] No-mock checks need concrete running dependencies or fixture packs.
  - [x] Do not call conceptual tests complete.

## Lane A — Orchestrator / integration

- [x] Confirm prerequisite plans are complete.
  - [x] Artifact semantic validation.
  - [x] implementation roots and codegen.
- [x] Dispatch backend lanes by module.
  - [x] Lane B: users/session/profile ownership.
  - [x] Lane C: JT400 connection profiles and active runtime connection.
  - [x] Lane D: L0 metadata import/refresh.
  - [x] Lane E: Calcite model/runtime and Avatica server.
  - [x] Lane F: validation, commands, operations, save/restore.
- [x] Integrate outputs.
  - [x] Update backend specs.
  - [x] Update fixtures.
  - [x] Update quality gates.

## Lane B — Users/session/profile ownership

- [x] Define DDL and repository classes.
  - [x] users.
  - [x] per-user connection profile ownership links.
- [x] Define session mechanism exactly.
  - [x] Login.
  - [x] logout.
  - [x] current user.
- [x] Define password storage details.
  - [x] algorithm.
  - [x] migration behavior.
  - [x] test fixtures.

## Lane C — JT400 connection profiles

- [x] Curate exact JT400 class/package resources.
  - [x] JDBC URL and property assembly.
  - [x] TLS port rule: 8471/9471.
  - [x] timeout/default properties.
- [x] Define active runtime connection storage.
  - [x] per logged-in user/browser session.
  - [x] connect/test/disconnect behavior.
- [x] Add no-mock or fixture-backed checks.
  - [x] success.
  - [x] failure.
  - [x] no password leaks.

## Lane D — L0 metadata import/refresh

- [x] Curate QSYS2/JDBC discovery resources.
  - [x] PF/LF/JLF/IX/table/view handling.
  - [x] related entity import algorithm.
  - [x] key tuple/access path rules.
- [x] Define persistence schema and repositories.
  - [x] global metadata objects.
  - [x] named sets as references.
  - [x] virtual schema namespace UI grouping.
- [x] Add fixture pack.
  - [x] PF.
  - [x] LF.
  - [x] JLF.
  - [x] IX.
  - [x] SQL table.
  - [x] SQL view.

## Lane E — Calcite and Avatica

- [x] Curate exact Calcite resources.
  - [x] SchemaFactory.
  - [x] SchemaPlus.
  - [x] Table/ProjectableFilterableTable.
  - [x] RelDataTypeFactory mapping.
- [x] Curate exact Avatica resources.
  - [x] server lifecycle.
  - [x] JDBC URL.
  - [x] LeumitDB login credentials.
- [x] Define smoke checks.
  - [x] compile model.
  - [x] start server.
  - [x] connect via Avatica.
  - [x] run smoke query.

## Lane F — Validation, commands, operations, save/restore

- [x] Curate exact Jena/SHACL usage.
  - [x] rule files.
  - [x] issue target mapping.
- [x] Define command handlers.
  - [x] request DTOs.
  - [x] result DTOs.
  - [x] error mapping.
- [x] Define operation progress events.
  - [x] connection.
  - [x] import/refresh.
  - [x] compile/publish.
- [x] Define manual save/restore format.
  - [x] included entities.
  - [x] restore conflicts.

## Execution log

- 2026-05-18 Plan created.
- 2026-05-18 Prerequisite plans/validators passed and backend lane workers dispatched.

- 2026-05-18 Backend lane outputs integrated; resource/contract validators passed; no backend Maven tests available yet because the backend scaffold is not present.
