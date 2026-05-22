# IBM i Workbench Terminology Dictionary

| Term | Meaning | UI usage |
|---|---|---|
| IBM i | Operating system/platform formerly AS/400, iSeries. | Product/platform label. Avoid saying only AS400 except in legacy/JT400 class names. |
| Library | Object container, often maps to SQL schema. | Primary catalog grouping. |
| Physical file (PF) | Native file storing data records. | Badge as `PF`; can have members and record formats. |
| Logical file (LF) | Native access path/projection/selection/join over one or more PFs. | Badge as `LF`; show based-on files and access path. |
| Member | Data partition/member inside a file. | Show under PF/LF where applicable. |
| Record format | Runtime record layout used by native I/O. | Show format name and format level ID. |
| Access path | Keyed ordering/index structure. | Show key sequence and select/omit constraints. |
| DDS | Data Description Specifications, legacy schema source. | Show source-derived/native facts. |
| Program-described file | File without externally described fields. | Mark as limited metadata; require raw layout handling. |
| CCSID | Coded Character Set Identifier. | Mandatory field/file/job text metadata. |
| Bidi string type | IBM i bidirectional text interpretation metadata. | Required for Hebrew/Arabic fields. |
| Format level ID | Compatibility identifier for record format. | Show prominently; use in drift checks. |

## Replace weak labels

| Current/generic | Replace with |
|---|---|
| Catalog Sets | Connection/catalog profiles or Library sets |
| Records | Native files / Record formats depending context |
| Relationships | Based-on files / Access paths / Constraints |
| Column | Field; also show SQL column name where present |
| Format | Record format |
| Type | Native type + SQL/Calcite type |
