# Greenfield JETv3 Full Scope Matrix

## Purpose

Track de-facto JETv3 semantic and graphtool scope against ApplicationShell greenfield targets.

| Row | JETv3 evidence | ApplicationShell target | Status | Acceptance evidence |
|---|---|---|---|---|
| SEM-01 | `backend/semantic-jena` Jena dependencies | `ApplicationShell/backend/pom.xml` Jena dependencies | started | Maven backend tests. |
| SEM-02 | SHACL validation service | `com.leumitdb.semantic.jena.validation` | started | `ShaclValidationServiceTest`. |
| SEM-03 | Named graph dataset runtime | `com.leumitdb.semantic.jena.store` | started | `DatasetRuntimeTest`. |
| SEM-04 | Semantic Turtle/TriG assets | `ApplicationShell/backend/src/main/resources/semantic/**` | started | Valid and invalid fixtures validated through Jena. |
| CMD-01 | Backend command verdict flow | `com.leumitdb.commands` | started | `SemanticValidationIssueMapperTest`. |
| GRAPH-01 | Graph projection DTOs | `com.leumitdb.semantic.graph` | started | `GraphProjectionRuntimeTest`. |
| GRAPH-02 | Graph command router | `GraphCommandRouter` | started | Unknown command rejection test. |
| CONTRACT-01 | Graph runtime contract | `ApplicationShell/SemanticShell/04-contracts/graph-runtime` | started | Contract-pack validator. |
| CLIENT-01 | Client command adapter contract | `ApplicationShell/SemanticShell/04-contracts/client-integration` | started | Contract-pack validator. |
| UI-01 | Shell-owned graph host | `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/**` | started | Vitest graph candidate tests. |
| QA-01 | Donor boundary gate | Future lint/check script | planned | No runtime imports from `materials/repos/JETv3/**`. |

## Decomposition Rule

Each row can become a separate implementation story. Rows marked `started` are foundation slices only and do not claim full JETv3 parity.
