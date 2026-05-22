# 11 — Validation Rules

## Rule families

| ID | Rule | Severity |
|---|---|---|
| IBMI-L0-001 | Every file fact has system library and system file | error |
| IBMI-L0-002 | Every field fact has system field, ordinal, DDS type or explicit unknown marker | error |
| IBMI-L0-003 | Every fact has provenance source and observed timestamp | error |
| IBMI-L0-004 | QSYS2-derived SQL type must not overwrite DDS type | error |
| IBMI-L0-005 | SQL long name and system name are stored separately | error |
| IBMI-L0-006 | Character/graphic fields include CCSID or unknown marker | warning/error configurable |
| IBMI-L0-007 | LF/JLF/MFLF is classified distinctly from PF/table/view | error |
| IBMI-L0-008 | Multi-member presence captured for PFs | warning |
| IBMI-L1-001 | L1 field references existing L0 source or approved expression | error |
| IBMI-L1-002 | L1 date/boolean reinterpretation includes parse rule | error |
| IBMI-L1-003 | L1 default generation must not replicate all L0 fields as durable truth | error |
| IBMI-REL-001 | Declared SQL FK is fact; heuristic relation is proposal | error |
| IBMI-REL-002 | LF key is access path unless explicitly promoted by user | error |
| IBMI-CALCITE-001 | Every emitted Calcite table has reverse source ref | error |
| IBMI-CCSID-001 | Bidi-sensitive CCSID requires conversion/display probe | warning |
| IBMI-JDBC-001 | Connection naming mode and libraries property captured | error |

## Pseudo-SHACL sketch

See `examples/shacl/ibmi_l0_shapes.ttl`.

## Import reconciliation report

Every import run must emit:

```json
{
  "runId": "import-20260515-001",
  "system": "leumit-dev",
  "warnings": [
    {
      "rule": "IBMI-L0-004",
      "message": "QSYS2 SQL type NUMERIC(8,0) differs from DDS source char field with numeric contents",
      "file": "ARLIB/CUSTMAST",
      "field": "BIRTHDAT"
    }
  ],
  "blocked": false
}
```

## Stop conditions

Block L0 acceptance when:

- no primary source can identify record formats
- field ordinals are missing
- system names are missing for DDS-created files
- the same field identity maps to multiple incompatible raw types
- import connection naming mode is unknown
- CCSID conversion errors affect selected canonical text fields
