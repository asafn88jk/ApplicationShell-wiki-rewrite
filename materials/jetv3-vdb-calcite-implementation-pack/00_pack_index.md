# Implementation Pack Index

## Purpose

This pack defines the JETv3 implementation path for user-managed IBM i connections, versioned L0 Catalogs, VDB authoring over explicit L0 versions, admin-authored function packs, Calcite runtime construction, Avatica exposure, and CodeMirror authoring.

## Required reading order

1. `01_final_architecture_decisions.md`
2. `02_end_to_end_authoring_user_flows.md`
3. `04_identity_permissions_visibility.md`
4. `05_ibmi_connection_profiles.md`
5. `06_l0_catalog_authoring_lifecycle.md`
6. `07_vdb_authoring_lifecycle.md`
7. `08_function_pack_lifecycle.md`
8. `09_calcite_runtime_architecture.md`
9. `10_avatica_runtime_management.md`
10. `13_frontend_state_runtime_management.md`
11. `14_codemirror_authoring_surfaces.md`
12. `16_backend_code_templates.md`
13. `17_frontend_code_templates.md`
14. `20_acceptance_tests_and_trace_matrix.md`

## Pack file map

| File | Purpose |
|---|---|
| `01_final_architecture_decisions.md` | Non-negotiable implementation choices. |
| `02_end_to_end_authoring_user_flows.md` | User/admin flows from connection creation to Avatica execution. |
| `03_ui_activity_model.md` | JETv3 activity separation: Connections, Catalogs, Calcite. |
| `04_identity_permissions_visibility.md` | User, owner, admin, public/private, clone/drop rules. |
| `05_ibmi_connection_profiles.md` | User-owned IBM i credentials, UUID resolution, runtime binding. |
| `06_l0_catalog_authoring_lifecycle.md` | Versioned public L0 Catalog lifecycle. |
| `07_vdb_authoring_lifecycle.md` | VDB draft/apply/execute lifecycle and L0 version pinning. |
| `08_function_pack_lifecycle.md` | Admin-only Java function-pack lifecycle. |
| `09_calcite_runtime_architecture.md` | Calcite replay, foreign schemas, views, functions. |
| `10_avatica_runtime_management.md` | Running VDBs, endpoints, JDBC strings, session pinning. |
| `11_sql_ddl_contracts_l0_l1_l2_l3.md` | DDL contracts for all layers. |
| `12_validation_and_apply_pipeline.md` | Validation stages and atomic apply. |
| `13_frontend_state_runtime_management.md` | UI state model and runtime panels. |
| `14_codemirror_authoring_surfaces.md` | SQL/Java editor behavior, completion, diagnostics. |
| `15_backend_models_and_services.md` | Backend domain model and service ownership. |
| `16_backend_code_templates.md` | Java/Spring/Calcite/Avatica templates. |
| `17_frontend_code_templates.md` | React/CodeMirror templates. |
| `18_test_execution_and_diagnostics.md` | Test and diagnostic flows. |
| `19_security_and_admin_boundaries.md` | Security boundaries and hard guards. |
| `20_acceptance_tests_and_trace_matrix.md` | Acceptance checks mapped to requirements. |
| `21_source_reference.md` | Official technical references used by this pack. |

## Terminology

| Term | Definition |
|---|---|
| Connection Activity | JETv3 activity for user-owned IBM i connection profiles, explorer, diagnostics, editor. |
| Catalogs Activity | JETv3 activity for L0 authoring. |
| Calcite Activity | JETv3 activity for VDB authoring, SQL DDL, runtime, Avatica. |
| L0 Catalog | Public, versioned, IBM i-derived relational base model. |
| VDB | User-owned virtual database definition that pins L0 versions and function-pack versions. |
| Running VDB | In-memory Calcite runtime built from an applied VDB version. |
| Function Pack | Admin-authored, versioned Java function bundle usable by VDB SQL. |
| Source Binding Slot | VDB runtime placeholder resolved to a user-owned IBM i connection UUID. |
