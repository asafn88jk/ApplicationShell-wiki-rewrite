# 12 — Failure Modes and Probes

## High-value probes

### Probe 1 — Services and PTF sensitivity

```sql
select service_schema_name, service_name, sql_object_type, latest_db2_group_level
from qsys2.services_info
where service_schema_name in ('QSYS2', 'SYSTOOLS')
order by service_schema_name, service_name;
```

Store output with each import run.

### Probe 2 — Current library list

```sql
select ordinal_position, schema_name, system_schema_name, type
from qsys2.library_list_info
order by ordinal_position;
```

### Probe 3 — File classification

```sql
select table_schema, table_name, system_table_schema, system_table_name,
       table_type, file_type, column_count, row_length
from qsys2.systables
where table_schema = ?
order by table_name;
```

### Probe 4 — Native file detail

```sql
select *
from qsys2.sysfiles
where system_table_schema = ?
  and system_table_name = ?;
```

### Probe 5 — Field metadata cross-check

```sql
select table_schema, table_name, system_table_schema, system_table_name,
       column_name, system_column_name, ordinal_position,
       data_type, length, numeric_scale, ccsid
from qsys2.syscolumns2
where system_table_schema = ?
  and system_table_name = ?
order by ordinal_position;
```

### Probe 6 — SQL constraints

```sql
select *
from qsys2.syskeycst
where constraint_schema = ?
order by table_schema, table_name, constraint_name, ordinal_position;
```

### Probe 7 — SQL indexes and keys

```sql
select i.index_schema, i.index_name, i.table_schema, i.table_name,
       k.column_name, k.column_position, k.ordering
from qsys2.sysindexes i
join qsys2.syskeys k
  on k.index_schema = i.index_schema
 and k.index_name = i.index_name
where i.table_schema = ?
order by i.table_name, i.index_name, k.column_position;
```

### Probe 8 — Members/statistics

```sql
select *
from qsys2.sysmemberstat
where system_table_schema = ?
  and system_table_name = ?
order by member;
```

### Probe 9 — Generated SQL

```sql
call qsys2.generate_sql(
  database_object_name => 'CUSTMAST',
  database_object_library_name => 'ARLIB',
  database_object_type => 'TABLE',
  source_stream_file => '/tmp/CUSTMAST.sql',
  replace_option => '1'
);
```

Generated SQL is useful evidence, not canonical L0 truth.

### Probe 10 — QDBRTVFD/JT400 record format

Run QDBRTVFD or JT400 file record-description retrieval for the same object and compare:
- field count
- ordinals
- DDS type
- decimal positions
- CCSID
- text/headings
- key info
- base PFs for LFs

## Failure mode table

| Symptom | Cause | Response |
|---|---|---|
| Table visible in object inventory but absent from SQL catalog | program-described/non-relational/authority/scope | store object fact; mark SQL-access unknown |
| Field names differ between client and SQL | long/system name confusion | preserve both names |
| Unqualified SQL uses wrong library | naming/default schema/libraries mismatch | require explicit connection profile |
| UI shows reversed Hebrew | CCSID 424 visual/logical conversion | run bidi probe and display with direction metadata |
| LF appears as table/view but is really access path | catalog flattening | QDBRTVFD/DSPFD cross-check |
| Missing index info from SYSINDEXES | DDS LF/access path not SQL index | use LF/access-path import surface |
| Generated DDL fails | LF dependencies or legacy constraints | preflight dependencies |
| Date appears numeric | semantic date encoded as number/string | L1 proposal only |
| SQL FK absent but application clearly relates files | DDS-era application relationship | relationship proposal with evidence |
