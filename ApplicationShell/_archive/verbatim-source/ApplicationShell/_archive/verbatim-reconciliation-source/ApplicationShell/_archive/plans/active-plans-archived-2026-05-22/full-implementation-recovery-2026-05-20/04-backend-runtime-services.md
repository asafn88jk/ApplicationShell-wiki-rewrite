---
id: appshell-full-impl-backend-runtime-services-2026-05-20
status: ready
kind: implementation-plan
owner: LeumitDB
readiness: packet-ready
branch: feat/full-impl-backend-runtime
implementationDeps:
  - ApplicationShell/LeumitDB/06-backend/backend-root.md
  - ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md
  - ApplicationShell/LeumitDB/06-backend/function-packs/spec.md
  - ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md
testingDeps:
  - ApplicationShell/backend/pom.xml
---

# Backend Runtime Services Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Implement local deterministic backend services for the product APIs required by frontend adapters: users, connection profiles, metadata catalog, function packs, virtual databases, operations, and save/restore.

**Architecture:** Use Spring controllers with in-memory repositories first, clear service boundaries, and deterministic fixtures. External IBM i/Jena/Avatica behavior is represented by validated local simulation unless an existing dependency is already present.

**Tech Stack:** Spring Boot, Java records/services/controllers, Maven tests.

---

## Lane A — Shared API/error/operation infrastructure

**Primary files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/api/ErrorResponse.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/api/ValidationIssue.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/operations/OperationRecord.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/operations/OperationService.java`
- Test: `ApplicationShell/backend/src/test/java/com/leumitdb/operations/OperationServiceTest.java`

- [x] Write tests for operation lifecycle: started, log appended, succeeded, failed.
- [x] Implement shared `ErrorResponse` with `code`, `message`, `details`.
- [x] Implement shared `ValidationIssue` with `path`, `severity`, `message`.
- [x] Implement `OperationService` generating stable operation IDs and preserving logs.
- [x] Run Maven targeted tests.

## Lane B — Connection profiles API

**Primary files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/connections/ConnectionProfile.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/connections/ConnectionProfileRepository.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/connections/ConnectionProfilesController.java`
- Test: `ApplicationShell/backend/src/test/java/com/leumitdb/connections/ConnectionProfilesControllerTest.java`

- [x] Write tests for create/list/update/delete without returning password.
- [x] Write test for connect creating an active runtime connection view.
- [x] Implement repository seeded with one safe fixture profile.
- [x] Implement REST endpoints under `/api/leumitdb/connection-profiles`.
- [x] Validate required host, username, and password on create.
- [x] Run targeted tests.

## Lane C — Metadata catalog and relationships API

**Primary files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/metadata/MetadataSet.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/metadata/MetadataCatalogService.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/metadata/MetadataCatalogController.java`
- Test: `ApplicationShell/backend/src/test/java/com/leumitdb/metadata/MetadataCatalogControllerTest.java`

- [x] Write tests for list metadata sets and refresh operation.
- [x] Write tests for deterministic imported table/object fixture payloads.
- [x] Implement service with fixture set, tables, columns, and relationship list.
- [x] Implement endpoints under `/api/leumitdb/metadata-catalog`.
- [x] Run targeted tests.

## Lane D — Function packs API

**Primary files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/functionpacks/FunctionPack.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/functionpacks/FunctionPackService.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/functionpacks/FunctionPacksController.java`
- Test: `ApplicationShell/backend/src/test/java/com/leumitdb/functionpacks/FunctionPacksControllerTest.java`

- [x] Write tests for save Java source, compile success, compile failure diagnostics, publish version.
- [x] Implement compile simulation that extracts exported function names from Java source and returns diagnostics for explicit invalid markers.
- [x] Implement publish requiring prior successful compile.
- [x] Implement endpoints under `/api/leumitdb/function-packs`.
- [x] Run targeted tests.

## Lane E — Virtual database compile/publish and Avatica simulation

**Primary files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/VirtualDatabase.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/VirtualDatabaseService.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/VirtualDatabasesController.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/AvaticaSimulationController.java`
- Test: `ApplicationShell/backend/src/test/java/com/leumitdb/vdb/VirtualDatabasesControllerTest.java`

- [x] Write tests for list, preview, compile, publish, and pinned function pack version ID.
- [x] Implement deterministic VDB fixture with L1/L2/L3 objects.
- [x] Implement compile diagnostics and publish version transition.
- [x] Implement preview capped at 200 rows with fixture rows.
- [x] Implement Avatica URL/status simulation endpoint sufficient for management screens.
- [x] Run targeted tests.

## Lane F — Manual save/restore

**Primary files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/SavedStateSnapshot.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/SavedStateController.java`
- Test: `ApplicationShell/backend/src/test/java/com/leumitdb/savedstate/SavedStateControllerTest.java`

- [x] Write tests for save snapshot, list snapshots, restore snapshot.
- [x] Implement snapshot containing users, connection profiles, metadata, function packs, and VDB state references.
- [x] Return validation issue for restoring unknown snapshot ID.
- [x] Run targeted tests.

## Plan-local verification

- [x] `mvn -f ApplicationShell/backend/pom.xml test`
- [x] `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell` backend-dependent frontend blockers are either fixed by merged frontend plans or accurately narrowed.

## Implementation report — 2026-05-20

- Maven verification: `mvn -f ApplicationShell/backend/pom.xml test` passed with 12 tests, 0 failures, 0 errors.
- Product readiness verification: `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell` ran and reported 8 remaining non-backend blockers: frontend entrypoint/activity mounting, missing frontend API adapters, missing generated frontend contracts, missing product journey E2E coverage, and missing screenshot review artifact.
- Frontend files were not modified by this backend runtime services plan.
