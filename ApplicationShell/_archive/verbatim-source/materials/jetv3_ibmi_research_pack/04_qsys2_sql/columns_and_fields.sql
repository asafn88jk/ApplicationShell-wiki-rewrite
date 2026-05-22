-- Field/column inventory. Keep both SQL and system names.
select
  table_schema,
  table_name,
  system_table_schema,
  system_table_name,
  ordinal_position,
  column_name,
  system_column_name,
  data_type,
  length,
  numeric_precision,
  numeric_scale,
  ccsid,
  is_nullable,
  column_text,
  column_heading
from qsys2.syscolumns
where table_schema = ? and table_name = ?
order by ordinal_position;
