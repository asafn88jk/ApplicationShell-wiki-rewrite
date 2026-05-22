# IBM i Native and SQL Data Types

## DDS-era field kinds to preserve

| Native/DDS concept | Common representation | Java/JT400 converter direction |
|---|---|---|
| Character | `A`, char fields | `AS400Text(length, ccsid)` |
| Packed decimal | `P`, digits/scale | `AS400PackedDecimal(precision, scale)` |
| Zoned decimal / signed numeric | `S`, digits/scale | `AS400ZonedDecimal(precision, scale)` |
| Binary integer | binary 2/4/8 byte | `AS400Bin2`, `AS400Bin4`, `AS400Bin8` |
| Floating point | single/double | `AS400Float4`, `AS400Float8` |
| Date/time/timestamp | DDS/SQL date types | JDBC preferred; native conversion policy required |
| DBCS/graphic | graphic/vargraphic | CCSID-aware text handling |
| Variable length | VARLEN | record-format metadata required |
| Null-capable | ALWNULL/SQL null | null bitmap/metadata required |

## Workbench rule

Display both the **native field type** and the **derived SQL/Calcite type**. Never replace native facts with only a normalized SQL type.
