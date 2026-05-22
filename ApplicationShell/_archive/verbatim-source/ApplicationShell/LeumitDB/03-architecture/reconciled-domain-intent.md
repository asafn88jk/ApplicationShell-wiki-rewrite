---
id: leumitdb.reconciled-domain-intent
status: recovered-needs-review
kind: architecture
owner: LeumitDB
sourceMaterial:
  - "materials/"
---

# Reconciled Domain Intent

## Purpose

This note identifies high-signal domain reference material that should inform LeumitDB specs. `materials/` remains reference material; it is not active spec authority until curated into an active doc.

| Source | Domain signals |
|---|---|
| materials/LeumitDB-auth-permission-spec.md | IBM i, Calcite, Avatica, CCSID, VDB, L0 |
| materials/calcite-avatica-afsql-implementation-pack/00_index.md | IBM i, JT400, QSYS, QSYS2, Calcite, Avatica, DDS, L0, L1, L2 |
| materials/calcite-avatica-afsql-implementation-pack/resources/source_index.md | IBM i, QSYS, QSYS2, Calcite, Avatica, DDS |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/13_implementation_slices.md | IBM i, JT400, QSYS, QSYS2, Calcite, DDS, CCSID, Bidi, L0, L1 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/02_qsys_vs_qsys2_reference.md | IBM i, JT400, QSYS, QSYS2, Calcite, DDS, L0, L1 |
| materials/jetv3-vdb-calcite-implementation-pack/02_end_to_end_authoring_user_flows.md | IBM i, QSYS, QSYS2, Calcite, Avatica, CCSID, VDB, L0, L1, L2, L3 |
| materials/jetv3-vdb-calcite-implementation-pack/17_frontend_code_templates.md | Calcite, VDB, L1 |
| materials/calcite-avatica-afsql-implementation-pack/04_ibmi_dds_pf_lf_ix_context.md | IBM i, JT400, QSYS, QSYS2, Calcite, Avatica, DDS, CCSID, L0, L1 |
| materials/jetv3-qsys2-sql-visible-l0-import-pack/README.md | IBM i, QSYS, QSYS2, Calcite, DDS, L0 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/01_executive_findings.md | IBM i, JT400, QSYS, QSYS2, Calcite, DDS, CCSID, Bidi, L0, L1, L2 |
| materials/calcite-avatica-afsql-implementation-pack/resources/source_extracts.md | IBM i, QSYS, QSYS2, Calcite, Avatica, DDS, L0, L1 |
| materials/jetv3-vdb-calcite-implementation-pack/00_pack_index.md | IBM i, Calcite, Avatica, VDB, L0, L1, L2, L3 |
| materials/calcite-avatica-afsql-implementation-pack/01_executive_summary.md | IBM i, JT400, QSYS, QSYS2, Calcite, Avatica, DDS, CCSID, L0, L1, L2 |
| materials/jetv3-vdb-calcite-implementation-pack/11_sql_ddl_contracts_l0_l1_l2_l3.md | IBM i, Calcite, L0, L1, L2, L3 |
| materials/jetv3-vdb-calcite-implementation-pack/01_final_architecture_decisions.md | IBM i, Calcite, Avatica, VDB, L0, L1, L2, L3 |
| materials/jetv3-vdb-calcite-implementation-pack/20_acceptance_tests_and_trace_matrix.md | IBM i, Calcite, Avatica, VDB, L0, L1 |
| materials/calcite-avatica-afsql-implementation-pack/03_current_architecture_model.md | IBM i, Calcite, Avatica, CCSID, L0, L1, L2 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/README.md | IBM i, JT400, QSYS, QSYS2, Calcite, DDS, CCSID, Bidi, L0, L1 |
| materials/calcite-avatica-afsql-implementation-pack/10_avatica_sidecar_design.md | Calcite, Avatica, L1, L2 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/11_validation_rules.md | QSYS, QSYS2, Calcite, DDS, CCSID, Bidi, L0, L1 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/03_catalog_surface_matrix.md | JT400, QSYS, QSYS2, Calcite, DDS, CCSID, Bidi, L0 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/12_failure_modes_and_probes.md | JT400, QSYS, QSYS2, DDS, CCSID, Bidi, L0, L1 |
| materials/calcite-avatica-afsql-implementation-pack/12_recommended_architecture_decisions.md | IBM i, JT400, QSYS, QSYS2, Calcite, Avatica, DDS, L0, L1, L2 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/00_index.md | IBM i, JT400, QSYS, QSYS2, Calcite, DDS, CCSID, Bidi, L0, L1 |
| materials/jetv3-vdb-calcite-implementation-pack/16_backend_code_templates.md | Calcite, Avatica, VDB, L0, L1, L2, L3 |
| materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/01-ibmi-layered-background.md | IBM i, QSYS, QSYS2, DDS, L0 |
| materials/calcite-avatica-afsql-implementation-pack/02_calcite_terms_glossary.md | IBM i, Calcite, Avatica, L0, L1, L2 |
| materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/02-sql-visible-point-of-view.md | JT400, QSYS, QSYS2, Calcite, DDS, L0 |
| materials/jetv3-vdb-calcite-implementation-pack/07_vdb_authoring_lifecycle.md | Calcite, Avatica, CCSID, VDB, L0, L1, L2, L3 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/08_ccsid_bidi_hebrew.md | IBM i, JT400, CCSID, Bidi, L0 |
| materials/jetv3-vdb-calcite-implementation-pack/09_calcite_runtime_architecture.md | Calcite, Avatica, VDB, L0, L1, L2, L3 |
| materials/jetv3-vdb-calcite-implementation-pack/21_source_reference.md | Calcite, Avatica, Bidi, VDB |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/10_calcite_and_jena_mapping.md | IBM i, Calcite, DDS, L0, L1, L2 |
| materials/calcite-avatica-afsql-implementation-pack/07_field_transform_unpack_mapping_model.md | JT400, Calcite, DDS, CCSID, Bidi, L0, L1, L2 |
| materials/calcite-avatica-afsql-implementation-pack/06_l0_l1_to_calcite_mapping.md | JT400, QSYS, QSYS2, Calcite, Avatica, DDS, L0, L1 |
| materials/calcite-avatica-afsql-implementation-pack/15_risks_unknowns_and_blockers.md | IBM i, JT400, QSYS, QSYS2, Calcite, Avatica, DDS, CCSID |
| materials/jetv3-vdb-calcite-implementation-pack/03_ui_activity_model.md | IBM i, Calcite, Avatica, VDB, L0, L1, L2, L3 |
| materials/jetv3-vdb-calcite-implementation-pack/04_identity_permissions_visibility.md | VDB, L0 |
| materials/jetv3-vdb-calcite-implementation-pack/06_l0_catalog_authoring_lifecycle.md | Calcite, VDB, L0 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/04_l0_import_policy.md | IBM i, JT400, QSYS, QSYS2, DDS, CCSID, Bidi, L0, L1 |
| materials/calcite-avatica-afsql-implementation-pack/05_namespace_mapping_strategy.md | IBM i, Calcite, L1, L2 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/07_data_types_and_conversion.md | JT400, QSYS, QSYS2, Calcite, DDS, CCSID, L0, L1 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/resources/source_index.md | IBM i, JT400, QSYS, QSYS2, DDS, CCSID, Bidi |
| materials/codemirror-implementation-pack/resources/source_index.md | Calcite, CCSID, Bidi, L0, L1, L2, L3 |
| materials/jetv3-qsys2-sql-visible-l0-import-pack/tests/import-classification-test-cases.md | QSYS, QSYS2, Calcite, DDS, L0 |
| materials/jetv3_ibmi_research_pack/00_INDEX/README.md | IBM i, JT400, QSYS, QSYS2, CCSID, Bidi |
| materials/calcite-avatica-afsql-implementation-pack/14_spike_plan_and_test_matrix.md | IBM i, Calcite, Avatica, DDS, CCSID, L1 |
| materials/jetv3_ibmi_research_pack/07_backend_implementation_plans/backend_repair_plan.md | IBM i, JT400, QSYS, QSYS2, CCSID, Bidi |
| materials/jetv3-vdb-calcite-implementation-pack/19_security_and_admin_boundaries.md | IBM i, Avatica, VDB, L0 |
| materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/08-data-type-mapping-caveats.md | QSYS, QSYS2, Calcite, DDS, L0 |
| materials/codemirror-implementation-pack/05_sql_over_calcite_editor_design.md | IBM i, Calcite, CCSID, L0, L1, L2 |
| materials/codemirror-implementation-pack/07_bidi_hebrew_rtl_design.md | Calcite, CCSID, Bidi |
| materials/jetv3-vdb-calcite-implementation-pack/05_ibmi_connection_profiles.md | IBM i, Avatica, CCSID, VDB, L0 |
| materials/jetv3-vdb-calcite-implementation-pack/10_avatica_runtime_management.md | Calcite, Avatica, VDB, L1 |
| materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/05-import-flow-algorithm.md | QSYS, QSYS2, DDS, L0 |
| materials/jetv3_ibmi_research_pack/00_INDEX/deep_research_summary.md | IBM i, JT400, QSYS, QSYS2, Calcite, DDS, CCSID, Bidi |
| materials/calcite-avatica-afsql-implementation-pack/13_phase_plan_for_implementation.md | IBM i, Calcite, Avatica, CCSID, L1 |
| materials/jetv3-vdb-calcite-implementation-pack/12_validation_and_apply_pipeline.md | Calcite, Avatica, VDB, L0, L1, L2, L3 |
| materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/06_namespaces_naming_library_lists.md | IBM i, JT400, Calcite, DDS, CCSID, L0, L1 |
| materials/jetv3_ibmi_research_pack/11_source_map/sources.md | IBM i, QSYS, QSYS2, DDS, CCSID, Bidi |


## Reconciliation implications

- IBM i, JT400, QSYS/QSYS2, CCSID/Bidi, DDS, Calcite, Avatica, and VDB material should be curated into domain and feature specs when it affects product behavior.
- Do not import raw execution plans from `materials/` as active specification structure.
