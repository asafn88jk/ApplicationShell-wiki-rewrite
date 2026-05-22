-- Native file inventory with IBM i terminology.
select
  t.table_schema,
  t.table_name,
  t.system_table_schema,
  t.system_table_name,
  t.table_type,
  f.file_type,
  f.program_described,
  f.number_members,
  f.number_record_formats,
  f.record_format_name,
  f.format_level_identifier,
  f.based_on_file_schema,
  f.based_on_file_name,
  f.join_logical_file,
  f.keyed_access_path,
  f.maximum_record_length,
  f.contains_null_capable_field,
  f.contains_variable_length_field,
  f.contains_graphic_field
from qsys2.systables t
left join qsys2.sysfiles f
  on f.system_table_schema = t.system_table_schema
 and f.system_table_name = t.system_table_name
where t.table_schema = ?
order by t.table_schema, t.table_name;
