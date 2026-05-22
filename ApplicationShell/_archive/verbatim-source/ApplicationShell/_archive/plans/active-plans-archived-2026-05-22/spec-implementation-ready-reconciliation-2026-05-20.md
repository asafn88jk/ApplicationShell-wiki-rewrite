---
id: appshell-spec-implementation-ready-reconciliation-2026-05-20
status: active
kind: plan
owner: ApplicationShell
readiness: product-blocked
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/appshell-zero-trust-standard-multi-agent-plan-2026-05-20.md
testingDeps:
  - ApplicationShell/tools/readiness-report.py
  - ApplicationShell/tools/validate-zero-trust-packets.py
---

# Spec Implementation-Ready Reconciliation — 2026-05-20

This is the starting reconciliation pass required before any broad ApplicationShell implementation-ready claim. It applies the binding checklist in [[ApplicationShell/spec-system#Mandatory implementation-ready spec checklist]] to all ApplicationShell LeumitDB and SemanticShell markdown specs.

## Scan scope

- Total Markdown files scanned: **592**.
- Implementation-relevant spec candidates requiring checklist reconciliation: **270**.
- Non-candidate resources/artifacts/index/history files scanned but not treated as implementation-ready specs: **322**.

### Files by kind

| kind | count |
|---|---:|
| `(missing)` | 119 |
| `contract` | 101 |
| `resource` | 88 |
| `frontend` | 50 |
| `index` | 44 |
| `quality` | 24 |
| `backend` | 23 |
| `architecture` | 22 |
| `flow` | 20 |
| `implementation-packet-handoff` | 11 |
| `implementation-packet` | 11 |
| `implementation-packet-progress` | 11 |
| `implementation-packet-telemetry` | 11 |
| `implementation-packet-verification` | 11 |
| `product` | 6 |
| `contract-codegen` | 6 |
| `contract-test` | 6 |
| `implementation-wave-progress` | 5 |
| `implementation-wave-telemetry` | 5 |
| `decision` | 3 |
| `implementation-code-review` | 3 |
| `glossary` | 2 |
| `adapter` | 2 |
| `implementation-packet-template` | 2 |
| `diagram` | 1 |
| `prompt` | 1 |
| `implementation-orchestration-runbook` | 1 |
| `implementation-packet-index` | 1 |
| `implementation-readiness-dashboard` | 1 |
| `implementation-code-review-template` | 1 |

### Candidate specs by area

| area | candidate specs |
|---|---:|
| implementation packets | 74 |
| LeumitDB contracts | 40 |
| LeumitDB other | 39 |
| SemanticShell frontend | 28 |
| SemanticShell contracts | 26 |
| LeumitDB frontend | 22 |
| LeumitDB backend | 19 |
| SemanticShell other | 18 |
| SemanticShell backend | 4 |

## Subagent reconciliation summaries

### SemanticShell subagent

- Scanned 191 Markdown files. Existing resource/contract validators pass.
- Top gaps: frontend control manifests, accessibility/focus paths, leaf file manifests, command/API maps, backend runtime detail, explicit SHACL applicability, state ownership maps, dependency impact, offline examples and ACs outside contract packs.
- Highest priority paths: [[ApplicationShell/SemanticShell/05-frontend/proposal-review-ui]], [[ApplicationShell/SemanticShell/05-frontend/operation-status-ui]], shell component specs, command runtime, backend validation, handoff runtime, provider adapter, command/operation/state contract packs.

### LeumitDB product/frontend/architecture subagent

- Scanned 85 files. User management is strongest after the new contribution spec; connections are medium-high; metadata medium; VDB medium-low; function packs low; management medium-low.
- Top gaps: file manifests, command/API maps, explicit SHACL applicability, VDB/function-pack backend DTO/OpenAPI/DDL/session/publish details, no-mock IBM i fixture/profile, credential-safe JDBC examples, frontend-root activity-specific manifests.
- Highest priority paths: [[ApplicationShell/LeumitDB/09-decisions/jetv3-vdb-calcite-pack-reconciliation-2026-05-19]], function-packs layout/flow, virtual database layout/tree, validation/Jena flow, management Avatica examples, frontend root.

### LeumitDB backend/contracts/quality subagent

- Scanned 402 files plus backend scaffold. Contract validators pass; backend Maven smoke test passes but backend is scaffold-only.
- Top gaps: expected classes/services/controllers/repositories/migrations/DTOs are specified but absent in ApplicationShell backend; generated Java DTOs absent; Jena/SHACL dependencies absent; Spring Security/JDBC/JT400/Calcite/Avatica dependencies absent; no integration/no-mock tests.
- Highest priority paths: user management backend spec and users contract, codegen targets, frontend API and connection profiles, command handlers, metadata import, validation/Jena/SHACL, Calcite and Avatica specs.

### Packets/plans subagent

- Scanned 127 files. Wave-04 recovery packets are structurally zero-trust preflight clean but not verified. Historical wave-00 through wave-03 packets claim readiness/verification but fail strict zero-trust with 104 issues.
- Top gaps: historical packet ACs, FM rows, dependency impact, UI controls, state/API, offline examples, missing code-review/manifest locks, incomplete verified evidence, broken template wikilink, product validator still has 8 blockers.

## Mechanical checklist gap counts over candidate specs

| checklist item | candidate specs missing/detected weak |
|---|---:|
| IR-11 preset acceptance criteria | 140 |
| IR-04 command/API map | 108 |
| IR-08 file manifest/codegen | 107 |
| IR-03 concrete UI controls | 106 |
| IR-06 validation/SHACL applicability | 88 |
| IR-10 offline examples/material | 47 |
| IR-09 dependency impact | 46 |
| IR-02 product reachability/shell placement | 42 |
| IR-12 verification commands/evidence | 41 |
| IR-07 state ownership map | 26 |
| IR-13 review/telemetry discipline | 21 |
| IR-05 backend behavior manifest | 5 |
| IR-01 identity/scope metadata | 2 |

These counts are heuristic triage, not final adjudication. They are used to assign reconciliation work; final readiness is determined by the binding checklist and validators.

## Mandatory remediation lanes

| lane | name | required outcome |
|---|---|---|
| LANE-01 | Spec-system validator lane | Turn IR-SPEC-01..15 into mechanical checks in readiness-report/validators, with negative fixtures. |
| LANE-02 | Frontend UI/accessibility lane | Add reachability, concrete controls, command maps, state maps, selectors, and E2E/screenshot criteria to UI specs. |
| LANE-03 | Backend/runtime lane | Convert backend spec manifests into implemented/pending file tables, dependencies, migrations, validation, and tests. |
| LANE-04 | Contract/codegen lane | Align generated DTO targets, stale checks, actual generated/manual DTO policy, and consumer imports. |
| LANE-05 | Validation/SHACL lane | For every spec declare SHACL applies/N/A; add shape/report mapping where applies. |
| LANE-06 | Packet quarantine/upgrade lane | Quarantine or upgrade historical packets; complete wave-04 review/verified evidence. |
| LANE-07 | Product readiness lane | Map the 8 LeumitDB product blockers to active recovery packet ACs/FM rows until validator is clean. |

## Top remediation path set

1. [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]]
2. [[ApplicationShell/LeumitDB/05-frontend/frontend-root]]
3. [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]]
4. [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]]
5. [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]]
6. [[ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect]]
7. [[ApplicationShell/LeumitDB/09-decisions/jetv3-vdb-calcite-pack-reconciliation-2026-05-19]]
8. [[ApplicationShell/LeumitDB/06-backend/user-management/spec]]
9. [[ApplicationShell/LeumitDB/06-backend/frontend-api/spec]]
10. [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec]]
11. [[ApplicationShell/LeumitDB/06-backend/command-handlers/spec]]
12. [[ApplicationShell/LeumitDB/06-backend/validation/spec]]
13. [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec]]
14. [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec]]
15. [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec]]
16. [[ApplicationShell/LeumitDB/06-backend/avatica-server/spec]]
17. [[ApplicationShell/SemanticShell/05-frontend/proposal-review-ui]]
18. [[ApplicationShell/SemanticShell/05-frontend/operation-status-ui]]
19. [[ApplicationShell/SemanticShell/05-frontend/components/app-shell]]
20. [[ApplicationShell/SemanticShell/05-frontend/components/command-bar]]
21. [[ApplicationShell/SemanticShell/06-backend/command-runtime]]
22. [[ApplicationShell/SemanticShell/06-backend/backend-validation]]
23. [[ApplicationShell/LeumitDB/implementation-packets/packet-index]]
24. [[ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard]]
25. [[ApplicationShell/LeumitDB/implementation-packets/templates/packet-template]]


## Full task matrix and remediation packet set — generated 2026-05-20

All 270 implementation-relevant candidate rows have been assigned exactly once in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]]. The executable remediation packet index is [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/packet-index]].

Packet families:

| Packet | Scope | Rows |
|---|---|---:|
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet|RPK-001]] | LeumitDB product/flow/architecture/adapter/decision specs | 39 |
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet|RPK-002]] | LeumitDB frontend UI and shell contribution specs | 22 |
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet|RPK-003]] | LeumitDB contracts and codegen specs | 40 |
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet|RPK-004]] | LeumitDB backend/runtime specs | 19 |
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet|RPK-005]] | SemanticShell frontend UI specs | 28 |
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet|RPK-006]] | SemanticShell contracts and codegen specs | 26 |
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet|RPK-007]] | SemanticShell architecture/backend/adapter/product/flow specs | 22 |
| [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-008-implementation-packet-quarantine-upgrade/packet|RPK-008]] | Historical/current implementation packet quarantine and upgrade | 74 |

The packets are spec-remediation packets, not product implementation packets. They are allowed to make specs truthful and executable under IR-SPEC-01..15; they are not allowed to claim product readiness.

## All implementation-relevant spec candidate inventory

| Path | kind | missing/weak checklist items |
|---|---|---|
| [[ApplicationShell/LeumitDB/01-product/non-goals]] | `product` | IR-06, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/01-product/permissions-model]] | `product` | IR-06, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/01-product/purpose]] | `product` | IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/01-product/users-and-access]] | `product` | IR-06, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/02-flows/access/login]] | `flow` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/connections/connect]] | `flow` | IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles]] | `flow` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/cross-activity/preview-apply-discard]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/02-flows/function-packs/admin-author-function-pack]] | `flow` | IR-03, IR-04, IR-07, IR-11 |
| [[ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect]] | `flow` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/management/avatica-query-execution]] | `flow` | IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/management/manage-server]] | `flow` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/management/manual-save-restore]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/02-flows/metadata-catalog/author-relationships]] | `flow` | IR-04 |
| [[ApplicationShell/LeumitDB/02-flows/metadata-catalog/manage-metadata-sets]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/02-flows/metadata-catalog/propose-relationships]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/02-flows/metadata-catalog/refresh-metadata]] | `flow` | IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish]] | `flow` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-serve]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/03-architecture/activity-model]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/authoring-workbench]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/backend-runtime-overview]] | `architecture` | IR-03, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/calcite-avatica-runtime]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/connection-surfaces]] | `architecture` | IR-03, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/contribution-shape]] | `architecture` | IR-03, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/event-bus-usage]] | `architecture` | IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/permissions-boundary]] | `architecture` | IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/semantic-jena-service]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/semantic-shell-consumption]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/spring-packaging]] | `architecture` | IR-03, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/state-management]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/user-and-profile-model]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/03-architecture/virtual-database-server]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `contract` | IR-03, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/rules/avatica-url-rules]] | `(missing)` | IR-01, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `contract` | IR-03, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/rules/avatica-user-connection-rules]] | `(missing)` | IR-01, IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts]] | `contract` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/commands]] | `contract` | IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `contract` | IR-03, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `contract` | IR-04, IR-06, IR-08, IR-10, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs]] | `contract` | IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `contract` | IR-03, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `contract` | IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes]] | `contract` | IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec]] | `contract` | IR-03, IR-04, IR-07, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `contract` | IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | `contract` | IR-04, IR-08 |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `contract` | IR-04, IR-06, IR-07, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | `contract` | IR-02, IR-03, IR-04, IR-07, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output]] | `contract` | IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states]] | `contract` | IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `contract` | IR-04, IR-06, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | `contract` | IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | `contract` | IR-03, IR-04, IR-07, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | `contract` | IR-04, IR-06, IR-08, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]] | `contract` | IR-07, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/users]] | `contract` | IR-03, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `contract` | IR-04, IR-08, IR-12 |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]] | `frontend` | IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]] | `frontend` | IR-03, IR-04, IR-07, IR-11 |
| [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]] | `frontend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]] | `frontend` | IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]] | `frontend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] | `frontend` | IR-03 |
| [[ApplicationShell/LeumitDB/05-frontend/code-editor-bindings]] | `frontend` | IR-02, IR-03, IR-11 |
| [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/connections-tree]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]] | `frontend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/frontend-root]] | `frontend` | IR-03, IR-11, IR-12 |
| [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/login-and-user-management]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/management-screens]] | `frontend` | IR-03 |
| [[ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]] | `frontend` | IR-11 |
| [[ApplicationShell/LeumitDB/05-frontend/table-editor-bindings]] | `frontend` | IR-04 |
| [[ApplicationShell/LeumitDB/05-frontend/theme-usage]] | `frontend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] | `frontend` | IR-11 |
| [[ApplicationShell/LeumitDB/05-frontend/virtual-database-tree]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/06-backend/avatica-server/spec]] | `backend` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/backend-root]] | `backend` | IR-07, IR-11 |
| [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec]] | `backend` | IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec]] | `backend` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/command-handlers/spec]] | `backend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec]] | `backend` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/frontend-api/spec]] | `backend` | IR-02, IR-03, IR-05 |
| [[ApplicationShell/LeumitDB/06-backend/function-packs/spec]] | `backend` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec]] | `backend` | IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec]] | `backend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/spec]] | `backend` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/LeumitDB/06-backend/runtime-code/spec]] | `backend` | IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/runtime-overview/spec]] | `backend` | IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec]] | `backend` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec]] | `backend` | IR-04 |
| [[ApplicationShell/LeumitDB/06-backend/spring-packaging/spec]] | `backend` | IR-02, IR-03 |
| [[ApplicationShell/LeumitDB/06-backend/user-management/spec]] | `backend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/06-backend/validation/spec]] | `backend` | IR-02, IR-04 |
| [[ApplicationShell/LeumitDB/06-backend/virtual-database-model/spec]] | `backend` | IR-02, IR-03, IR-04, IR-05 |
| [[ApplicationShell/LeumitDB/07-adapters/external-provider-relay]] | `adapter` | IR-11 |
| [[ApplicationShell/LeumitDB/08-quality/backend-required-checks]] | `quality` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/08-quality/required-checks]] | `quality` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/08-quality/ui-binding-required-checks]] | `quality` | IR-03 |
| [[ApplicationShell/LeumitDB/implementation-packets/orchestration-runbook]] | `implementation-orchestration-runbook` | IR-06, IR-09, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/packet-index]] | `implementation-packet-index` | IR-06, IR-08, IR-09, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard]] | `implementation-readiness-dashboard` | IR-02, IR-07, IR-08, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/templates/code-review-report-template]] | `implementation-code-review-template` | IR-02, IR-03, IR-04, IR-06, IR-07, IR-09, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/templates/packet-template]] | `implementation-packet-template` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/LeumitDB/implementation-packets/templates/zero-trust-packet-template]] | `implementation-packet-template` | IR-02, IR-07 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-001-worktree-baseline/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-001-worktree-baseline/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-001-worktree-baseline/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-001-worktree-baseline/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-001-worktree-baseline/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-002-dependency-alignment/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-002-dependency-alignment/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-002-dependency-alignment/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-002-dependency-alignment/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-002-dependency-alignment/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/wave-progress]] | `implementation-wave-progress` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/wave-telemetry]] | `implementation-wave-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-001-codemirror-code-surface/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-001-codemirror-code-surface/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-001-codemirror-code-surface/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-001-codemirror-code-surface/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-001-codemirror-code-surface/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-002-reactflow-graphtool-graph-surface/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-002-reactflow-graphtool-graph-surface/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-002-reactflow-graphtool-graph-surface/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-002-reactflow-graphtool-graph-surface/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-002-reactflow-graphtool-graph-surface/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-003-ui-selector-contract/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-003-ui-selector-contract/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-003-ui-selector-contract/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-003-ui-selector-contract/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-003-ui-selector-contract/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/wave-progress]] | `implementation-wave-progress` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/wave-telemetry]] | `implementation-wave-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/w02-001-ibmi-calcite-avatica-runtime/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/w02-001-ibmi-calcite-avatica-runtime/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/w02-001-ibmi-calcite-avatica-runtime/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/w02-001-ibmi-calcite-avatica-runtime/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/w02-001-ibmi-calcite-avatica-runtime/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/wave-progress]] | `implementation-wave-progress` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/wave-telemetry]] | `implementation-wave-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-001-playwright-smoke/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-001-playwright-smoke/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-001-playwright-smoke/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-001-playwright-smoke/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-001-playwright-smoke/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-002-final-verification/handoff]] | `implementation-packet-handoff` | IR-06, IR-08 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-002-final-verification/packet]] | `implementation-packet` | IR-06 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-002-final-verification/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-002-final-verification/telemetry]] | `implementation-packet-telemetry` | IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-002-final-verification/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/wave-progress]] | `implementation-wave-progress` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/wave-telemetry]] | `implementation-wave-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/code-review]] | `implementation-code-review` | IR-02, IR-03, IR-06, IR-07, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/packet]] | `implementation-packet` | IR-02, IR-07 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-12, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/verification]] | `implementation-packet-verification` | IR-02, IR-03, IR-06, IR-07, IR-08, IR-10 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/code-review]] | `implementation-code-review` | IR-03, IR-06, IR-07, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/packet]] | `implementation-packet` | IR-07 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-12, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/verification]] | `implementation-packet-verification` | IR-06, IR-08, IR-10 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/code-review]] | `implementation-code-review` | IR-02, IR-03, IR-04, IR-06, IR-07, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/handoff]] | `implementation-packet-handoff` | IR-06, IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/packet]] | `implementation-packet` | IR-02, IR-07 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/progress]] | `implementation-packet-progress` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/telemetry]] | `implementation-packet-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-12, IR-13 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/verification]] | `implementation-packet-verification` | IR-02, IR-03, IR-04, IR-06, IR-07, IR-08, IR-10 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/wave-progress]] | `implementation-wave-progress` | IR-08, IR-09, IR-10, IR-11 |
| [[ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/wave-telemetry]] | `implementation-wave-telemetry` | IR-06, IR-08, IR-09, IR-10, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/01-product/non-goals]] | `product` | IR-06, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/01-product/purpose]] | `product` | IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/02-flows/command-preview-apply-flow]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/02-flows/handoff-proposal-review-flow]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/02-flows/manual-save-restore-flow]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/02-flows/selection-to-editor-flow]] | `flow` | IR-02, IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/SemanticShell/03-architecture/event-bus]] | `architecture` | IR-04, IR-11 |
| [[ApplicationShell/SemanticShell/03-architecture/handoff-provider-model]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/SemanticShell/03-architecture/runtime-registries]] | `architecture` | IR-11 |
| [[ApplicationShell/SemanticShell/03-architecture/shell-boundaries]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/SemanticShell/03-architecture/state-management]] | `architecture` | IR-03, IR-04, IR-11 |
| [[ApplicationShell/SemanticShell/03-architecture/workbench-contribution-model]] | `architecture` | IR-03, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `contract` | IR-04, IR-08, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | `contract` | IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `contract` | IR-04, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `contract` | IR-03, IR-07, IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | `contract` | IR-08 |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `contract` | IR-04, IR-06, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `contract` | IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | `contract` | IR-08 |
| [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]] | `contract` | IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec]] | `contract` | IR-08 |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | `contract` | IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]] | `contract` | IR-08 |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `contract` | IR-03, IR-04, IR-07, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | `contract` | IR-03, IR-04, IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract]] | `contract` | IR-04, IR-06, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]] | `contract` | IR-04, IR-06, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `contract` | IR-03, IR-04, IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | `contract` | IR-04, IR-08, IR-11 |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `contract` | IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | `contract` | IR-08 |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]] | `contract` | IR-12 |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]] | `contract` | IR-08 |
| [[ApplicationShell/SemanticShell/05-frontend/components/activity-bar]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/app-shell]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/command-bar]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/context-menu-host]] | `frontend` | IR-03 |
| [[ApplicationShell/SemanticShell/05-frontend/components/editor-area]] | `frontend` | IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog]] | `frontend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/panel]] | `frontend` | IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/components/top-bar]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] | `frontend` | none detected by heuristic; still requires human checklist review |
| [[ApplicationShell/SemanticShell/05-frontend/excalidraw-primitives]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/frontend-root]] | `frontend` | IR-03, IR-04, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/05-frontend/operation-status-ui]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/pane-rules]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/proposal-review-ui]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/settings-modal]] | `frontend` | IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/shell-components]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/shell-frame]] | `frontend` | IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/style-system]] | `frontend` | IR-02, IR-04, IR-07, IR-11 |
| [[ApplicationShell/SemanticShell/05-frontend/test-selectors]] | `frontend` | IR-06, IR-07, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/05-frontend/theme-system]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/ui-binding]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/ui-primitive-api]] | `frontend` | IR-02, IR-03, IR-07, IR-11 |
| [[ApplicationShell/SemanticShell/05-frontend/ui-primitives]] | `frontend` | IR-03, IR-04 |
| [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract]] | `frontend` | IR-11 |
| [[ApplicationShell/SemanticShell/06-backend/backend-validation]] | `backend` | IR-03, IR-05 |
| [[ApplicationShell/SemanticShell/06-backend/command-runtime]] | `backend` | IR-04 |
| [[ApplicationShell/SemanticShell/06-backend/handoff-runtime]] | `backend` | IR-02, IR-03, IR-04, IR-05 |
| [[ApplicationShell/SemanticShell/06-backend/manual-save-restore]] | `backend` | IR-02, IR-03, IR-04, IR-05 |
| [[ApplicationShell/SemanticShell/07-adapters/provider-adapter]] | `adapter` | IR-11 |
| [[ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist]] | `quality` | IR-02, IR-07, IR-11, IR-12 |
| [[ApplicationShell/SemanticShell/08-quality/required-checks]] | `quality` | IR-03 |
| [[ApplicationShell/SemanticShell/08-quality/style-enforcement]] | `quality` | IR-02, IR-06, IR-07, IR-11 |
| [[ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement]] | `quality` | IR-02, IR-03, IR-11 |

## Non-candidate file handling

Resources, examples, schemas, tests, READMEs, indexes, decisions, and historical notes were scanned for context but are not individually allowed to claim implementation-ready. They may only support a candidate spec or executable packet. If any such file is used as implementation evidence, the consuming spec/packet must cite the exact section and satisfy IR-SPEC-10 offline material requirements.

## Reconciliation definition of done

- [ ] Every candidate spec above is either upgraded to satisfy IR-SPEC-01..15, downgraded to a non-ready readiness label, or explicitly linked to a successor spec that carries the missing details.
- [ ] Every UI spec has reachability and concrete control manifests.
- [ ] Every backend spec has endpoint/service/persistence/dependency/test manifests.
- [ ] Every validation-bearing spec states SHACL applies or N/A with reason.
- [ ] Every implementation-ready claim traces to packet ACs, FM rows, code review, verification, and telemetry.
- [ ] Historical packets are quarantined or upgraded before they can be used as evidence.
- [ ] Product readiness remains blocked until LeumitDB product validator returns zero issues.

## Packet implementation completion — 2026-05-20

- Implemented all 8 remediation packet families.
- Completed all 270 candidate task rows.
- Added generated implementation-ready reconciliation sections to each target spec/evidence note.
- Updated packet progress, verification, telemetry, code-review, and handoff files.
- Boundary: spec-remediation only; product readiness remains governed by the implementation-root product gate.

## Generated-files manifest addendum — 2026-05-20

- Added per-spec `Required generated files manifest` sections for all 270 target rows.
- Added source input dependency links for direct contract/codegen dependencies.
- Tightened non-contract specs to explicit N/A unless they have direct local contract/codegen dependency links.
- Added [[ApplicationShell/tools/validate-generated-files-manifests.py]] as a first-class validator for GF rows, source manifests, generated roots, and existence-claim boundaries.
