# 00 — Index

## Pack purpose

Produce a dense implementation reference for JETv3 around QSYS, QSYS2, and IBM i AS/400-era database quirks.

## Pack stance

1. **L0MetadataSnapshot is imported IBM i truth.**
2. **DDS/QDBRTVFD-style record facts outrank SQL catalog facts for field typing.**
3. **QSYS2 is a high-value discovery and supplement surface, not a complete semantic replacement for DDS.**
4. **QSYS2 catalog data is PTF/TR-sensitive; services and columns can appear with PTF group levels.**
5. **L1ProjectionDefinition is authored truth, not a persisted copy of L0.**
6. **Calcite, SQL previews, graph instances, Jena facts, and frontend read models are emitted artifacts.**

## Files

| File | Role |
|---|---|
| `01_executive_findings.md` | Compressed findings and decisions |
| `02_qsys_vs_qsys2_reference.md` | QSYS, QSYS2, SYSIBM, SYSTOOLS, QTEMP model |
| `03_catalog_surface_matrix.md` | What to retrieve from which surface |
| `04_l0_import_policy.md` | Import truth/provenance rules for JETv3 |
| `05_dss_pf_lf_ix_quirks.md` | DDS/PF/LF/JLF/MFLF/access-path notes |
| `06_namespaces_naming_library_lists.md` | LIB.FILE, SQL/schema, long/short names, JDBC properties |
| `07_data_types_and_conversion.md` | DDS/SQL/JT400/Calcite mapping guidance |
| `08_ccsid_bidi_hebrew.md` | CCSID, Hebrew 424, bidi and UI implications |
| `09_relationships_keys_indexes_access_paths.md` | Keys, constraints, logical-file overlays |
| `10_calcite_and_jena_mapping.md` | Calcite facade and semantic validation shape |
| `11_validation_rules.md` | Pseudo-SHACL and import validators |
| `12_failure_modes_and_probes.md` | Failure modes, queries, checks |
| `13_implementation_slices.md` | Implementation plan slices for JETv3 |
| `resources/source_index.md` | Source index and evidence notes |
