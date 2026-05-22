---
id: module.ibmi-calcite-workbench.resource.lexicon
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
sourceMaterial:
  - materials/jetv3_ibmi_research_pack/02_terminology/ibmi_domain_dictionary.md
  - materials/jetv3-ibmi-qsys-qsys2-quirks-pack/
---

# IBM i Workbench Lexicon

Use IBM i native terms in contracts, generated docs, UI labels, diagnostics, and tests. Do not flatten IBM i concepts into generic SQL database terms when the native distinction affects behavior.

| Term | Required meaning |
|---|---|
| IBM i | Operating system and platform formerly AS/400 and iSeries. Use `IBM i` in user-facing labels unless referring to legacy class names such as JT400. |
| Library | IBM i object container. Often maps to SQL schema, but the workbench must preserve both native and SQL naming. |
| Physical file | Native file that stores data records. May enter public L0 as `L0Relation(kind = BASE)` when visible through SQL. |
| Logical file | Native projection, selection, join, or access-path object. May enter public L0 as `L0Relation(kind = DERIVED)` only when imported as a selectable SQL-visible relation. |
| Index | Native or SQL index object when discoverable. Public L0 represents it as `L0AccessPath`, not as a selectable relation. |
| Member | Named data partition inside a file. Member selection must be explicit when relevant. |
| Record format | Runtime record layout used by native I/O. Show format name and format level identifier. |
| Format level identifier | Compatibility identifier for a record format. Use for drift detection and diagnostics. |
| Access path | Keyed ordering/index structure. Show key sequence, direction when known, select/omit rules, and based-on files. |
| DDS | Data Description Specifications. Public L0 does not expose DDS-native DTO fields; importer diagnostics may mention DDS concepts when QSYS2/JDBC metadata comes from DDS-defined objects. |
| Program-described file | File without externally described fields. Mark as limited metadata and require raw layout handling. |
| Field | Native record field. Also show SQL column name when QSYS2 exposes one. |
| CCSID | Coded Character Set Identifier. Fixed to 424 for this workbench unless a later spec changes the IBM i text model. CCSID casts are authored L1 expression choices, not connection settings. |
| Bidi string type | IBM i bidirectional text interpretation parameter. Used only in explicit per-field L1 bidi conversion mappings. No default bidi conversion is implied by metadata import. |

## Required Label Replacements

| Avoid | Use |
|---|---|
| Catalog Sets | Connection profiles, catalog profiles, or library sets depending context |
| Records | Relations, rows, native files, or record formats depending context |
| Relationships | Based-on files, access paths, or constraints depending source |
| Column | Field, with SQL column name shown separately when present |
| Format | Record format |
| Type | Native type plus derived SQL/Calcite type |

## Naming Rule

Every implementation-facing model that represents IBM i files or fields must carry native names separately from SQL names. System names such as `LIB/FILE` and SQL names such as `LIB.FILE` are not interchangeable strings.
