-- Member-level facts: essential for legacy PFs.
select
  table_schema,
  table_name,
  system_table_schema,
  system_table_name,
  member_name,
  number_rows,
  deleted_rows,
  data_size,
  source_type,
  last_change_timestamp,
  last_used_timestamp
from qsys2.sysmemberstat
where table_schema = ? and table_name = ?
order by member_name;
