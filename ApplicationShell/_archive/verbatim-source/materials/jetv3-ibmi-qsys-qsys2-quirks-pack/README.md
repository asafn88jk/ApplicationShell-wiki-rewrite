# JETv3 IBM i QSYS/QSYS2 and AS/400-era Quirks Implementation Pack

Generated: 2026-05-15

This pack is built for the JETv3 IBM i workbench and focuses on the practical boundary between:

- **QSYS / old IBM i object space**: libraries, objects, DDS-created physical/logical files, QADB* cross-reference files, record formats, members, access paths, authorities.
- **QSYS2 / Db2 for i catalog and SQL services**: SQL-readable views, table functions, procedures, metadata surfaces, PTF/TR-evolving services.
- **DDS / AS/400-era database semantics**: PF/LF/JLF/MFLF, short system names, field reference, packed/zoned/binary types, CCSID, physical-order Hebrew, select/omit and key access paths.
- **JETv3 L0/L1/Calcite/Jena usage**: L0 imported truth, L1 authored projection truth, Calcite SQL facade artifacts, and Jena/SHACL validation.

Primary conclusion:

> Use **QSYS2** for broad discovery, operational probes, member/stat/index/service metadata, and SQL-friendly access; use **QDBRTVFD/DDS/JT400 record facts** for canonical L0 field/record-format typing when available. Do not collapse DDS type, SQL type, JT400 converter type, and L1 semantic shape into one field.

## Directory layout

```text
docs/
  00_index.md
  01_executive_findings.md
  02_qsys_vs_qsys2_reference.md
  03_catalog_surface_matrix.md
  04_l0_import_policy.md
  05_dss_pf_lf_ix_quirks.md
  06_namespaces_naming_library_lists.md
  07_data_types_and_conversion.md
  08_ccsid_bidi_hebrew.md
  09_relationships_keys_indexes_access_paths.md
  10_calcite_and_jena_mapping.md
  11_validation_rules.md
  12_failure_modes_and_probes.md
  13_implementation_slices.md
examples/
  sql/
  java/
  json/
  shacl/
diagrams/
resources/
```

## Fast entry points

- Start with `docs/01_executive_findings.md`.
- Use `examples/sql/qsys2_inventory_recipes.sql` as the probe suite.
- Use `examples/json/l0_metadata_snapshot_sample.json` as the shape contract seed.
- Use `docs/13_implementation_slices.md` for cold-executable implementation planning.
