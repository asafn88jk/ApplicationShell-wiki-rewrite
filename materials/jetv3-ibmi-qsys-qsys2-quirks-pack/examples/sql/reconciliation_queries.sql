-- Reconciliation templates for comparing QSYS2 facts to QDBRTVFD/JT400 imported facts staged in JETv3 temp tables.
-- Assumes local staging tables:
--   jet_l0_field_fact(system_library, system_file, record_format, ordinal, system_field, dds_type, dds_length, dds_scale, ccsid, primary_source)
--   jet_qsys2_column_fact(system_table_schema, system_table_name, ordinal_position, system_column_name, data_type, length, numeric_scale, ccsid)

-- 01. Field count mismatch
select q.system_table_schema,
       q.system_table_name,
       count(*) as qsys2_columns,
       d.dds_fields
from jet_qsys2_column_fact q
join (
  select system_library, system_file, count(*) as dds_fields
  from jet_l0_field_fact
  where primary_source in ('QDBRTVFD', 'JT400_RECORD_FORMAT')
  group by system_library, system_file
) d
  on d.system_library = q.system_table_schema
 and d.system_file = q.system_table_name
group by q.system_table_schema, q.system_table_name, d.dds_fields
having count(*) <> d.dds_fields;

-- 02. Ordinal/name mismatch
select d.system_library,
       d.system_file,
       d.ordinal,
       d.system_field as dds_field,
       q.system_column_name as qsys2_field
from jet_l0_field_fact d
join jet_qsys2_column_fact q
  on q.system_table_schema = d.system_library
 and q.system_table_name = d.system_file
 and q.ordinal_position = d.ordinal
where q.system_column_name <> d.system_field;

-- 03. CCSID gap
select *
from jet_l0_field_fact
where dds_type in ('A', 'G', 'O', 'E', 'J')
  and ccsid is null;
