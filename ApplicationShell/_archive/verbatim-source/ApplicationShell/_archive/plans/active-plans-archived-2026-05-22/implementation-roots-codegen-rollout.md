---
id: applicationshell-implementation-roots-codegen-rollout-plan
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/plans/contract-artifact-semantic-validation-rollout.md
  - ApplicationShell/spec-system.md
  - ApplicationShell/implementation-detail-map.md
testingDeps: []
---

# Implementation Roots and Codegen Rollout Plan

Goal: define real frontend/backend package roots and choose the first contract-to-code generation path after artifact checks are in place.

Do not execute this plan until [[ApplicationShell/plans/contract-artifact-semantic-validation-rollout]] is complete.

## Operating rules

- [x] SemanticShell frontend is reusable platform code.
  - [x] Product UI consumes it through contribution contracts.
- [x] LeumitDB backend is the first concrete backend.
  - [x] Do not scaffold a generic ApplicationShell backend first.
- [x] Generated files must be stale-checkable.
  - [x] Generation command and target files must be named before implementation packets depend on them.

## Lane A — Orchestrator / integration

- [x] Confirm prerequisite validators pass.
  - [x] Resource standard.
  - [x] Contract pack structure.
  - [x] Contract methodology.
  - [x] Contract artifact semantic validation.
- [x] Dispatch workers by root.
  - [x] Lane B: frontend root.
  - [x] Lane C: LeumitDB backend root.
  - [x] Lane D: codegen command and target maps.
- [x] Integrate outputs.
  - [x] Update [[ApplicationShell/implementation-detail-map]].
  - [x] Update relevant quality specs.

## Lane B — Frontend root

- [x] Define `ApplicationShell/frontend` build shape.
  - [x] Package manager, app entry, source root, test runner, lint runner.
- [x] Map SemanticShell frontend packages.
  - [x] Shell components.
  - [x] UI primitives.
  - [x] state/event bus.
  - [x] editor surface hosts.
- [x] Map LeumitDB frontend contribution packages.
  - [x] activities.
  - [x] node classes.
  - [x] surface bindings.
  - [x] API client bindings.

## Lane C — Concrete LeumitDB backend root

- [x] Define `ApplicationShell/backend` as concrete LeumitDB backend location for current scope.
  - [x] Java package root.
  - [x] build tool and module layout.
  - [x] test runner.
- [x] Map backend modules from [[ApplicationShell/LeumitDB/06-backend/README]].
  - [x] users/profile/session.
  - [x] connection profiles/JT400.
  - [x] metadata catalog.
  - [x] Calcite model/runtime.
  - [x] Avatica server.
  - [x] validation.
  - [x] commands/operations.

## Lane D — Codegen path

- [x] Choose first generator path.
  - [x] JSON Schema to TypeScript.
  - [x] JSON Schema/OpenAPI to Java DTOs.
  - [x] command YAML to registries.
- [x] Define generated output rules.
  - [x] Generated files are checked or stale-checked.
  - [x] Manual edits to generated files are forbidden.
- [x] Update contract `codegen/target-files.md` or `targets.yaml` where needed.

## Execution log

- 2026-05-18 Plan created.
- 2026-05-18 Prerequisite validators passed and workers dispatched for lanes B, C, and D.

- 2026-05-18 Wave 1 integrated. Added frontend root map, concrete LeumitDB backend root map, and first codegen path. No executable package/codegen files were created. Validators pass.
