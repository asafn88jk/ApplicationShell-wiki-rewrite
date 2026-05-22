# Greenfield JETv3 Full Scope Evidence Index

Status: implementation-started on branch `feat/greenfield-jetv3-semantic-scope`.

## Boundary

This ledger records JETv3 source evidence for greenfield ApplicationShell implementation. JETv3 donor/runtime files are reference material only. ApplicationShell runtime code must not import Java or TypeScript modules from `materials/repos/JETv3/**`.

## Evidence Map

| Evidence area | Source path | ApplicationShell target | Direct-copy rule |
|---|---|---|---|
| Jena dependencies and SHACL runtime | `materials/repos/JETv3/backend/semantic-jena/pom.xml`; `materials/repos/JETv3/backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/validation/**` | `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/validation/**` | Adapt concepts and tests; package names, records, resources, and errors must be ApplicationShell-owned. |
| Semantic models and shapes | `materials/repos/JETv3/semantic/**` | `ApplicationShell/backend/src/main/resources/semantic/**`; `ApplicationShell/backend/src/main/resources/shapes/**`; `ApplicationShell/SemanticShell/04-contracts/**` | Harvest vocabulary and constraint patterns; preserve ApplicationShell naming and contract ownership. |
| Semantic authoring services | `materials/repos/JETv3/backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/authoring/**` | Future `com.leumitdb.semantic.jena.authoring/**` or platform-neutral module after backend reactor split | Re-implement behind command/runtime contracts; no direct controller shape import. |
| Projection compiler and graph command router | `materials/repos/JETv3/backend/projection/**` | Future `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/graph/**` | Re-implement as command-candidate and projection services aligned with ApplicationShell validation issues. |
| Graphtool React Flow patterns | `materials/repos/JETv3/donors/graphtool/src/**` | `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/**` | Donor is UI reference only. Raw renderer imports stay inside approved graph adapter files. |
| Donor risk register | `ApplicationShell/docs/qa/graphtool-to-semanticshell-greenfield-review.md` | QA gates and implementation constraints in this plan | Every high-severity do-not-carry-forward item is a gate before PR. |

## Started Implementation Rows

- [x] Created plan: `ApplicationShell/docs/superpowers/plans/2026-05-20-greenfield-jetv3-full-scope.md`.
- [x] Created evidence ledger: `ApplicationShell/plans/greenfield-jetv3-full-scope-2026-05-20/evidence-index.md`.
- [x] Added initial ApplicationShell SHACL validation service and tests.
- [x] Added semantic source asset runtime and dataset provider.
- [x] Added command-runtime SHACL mapping.
- [x] Added graph projection runtime.
- [x] Added frontend graph command-candidate support.
- [x] Added client integration adapters.
