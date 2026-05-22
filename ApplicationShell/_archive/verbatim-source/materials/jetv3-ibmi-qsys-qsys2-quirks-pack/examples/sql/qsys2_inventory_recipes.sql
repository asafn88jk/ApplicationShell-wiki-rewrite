-- JETv3 IBM i QSYS2 discovery recipes
-- Parameter placeholders use :LIBRARY, :FILE, :SCHEMA conventions for adaptation.

-- 01. Services and Db2 group levels
select service_category,
       service_schema_name,
       service_name,
       sql_object_type,
       object_type,
       system_object_name,
       latest_db2_group_level
from qsys2.services_info
where service_schema_name in ('QSYS2', 'SYSTOOLS')
order by service_schema_name, service_name;

-- 02. Current job library list
select ordinal_position, schema_name, system_schema_name, type
from qsys2.library_list_info
order by ordinal_position;

-- 03. Object inventory for a library
select objlib, objname, objtype, objowner, objtext, objcreated, last_used_timestamp
from table(qsys2.object_statistics(:LIBRARY, '*FILE')) as o
order by objtype, objname;

-- 04. Tables/files with SQL and system names
select table_schema,
       table_name,
       system_table_schema,
       system_table_name,
       table_type,
       file_type,
       column_count,
       row_length,
       table_text,
       long_comment
from qsys2.systables
where system_table_schema = :LIBRARY
order by system_table_name;

-- 05. Native file detail
select *
from qsys2.sysfiles
where system_table_schema = :LIBRARY
  and system_table_name = :FILE;

-- 06. Columns/fields
select table_schema,
       table_name,
       system_table_schema,
       system_table_name,
       column_name,
       system_column_name,
       ordinal_position,
       data_type,
       length,
       numeric_precision,
       numeric_scale,
       ccsid,
       column_text,
       long_comment
from qsys2.syscolumns2
where system_table_schema = :LIBRARY
  and system_table_name = :FILE
order by ordinal_position;

-- 07. Declared key constraints
select *
from qsys2.syskeycst
where table_schema = :SCHEMA
order by table_schema, table_name, constraint_name, ordinal_position;

-- 08. Referential constraints
select *
from qsys2.sysrefcst
where constraint_schema = :SCHEMA
   or unique_constraint_schema = :SCHEMA
order by constraint_schema, constraint_name;

-- 09. SQL indexes and index keys
select i.index_schema,
       i.index_name,
       i.table_schema,
       i.table_name,
       k.column_name,
       k.column_position,
       k.ordering
from qsys2.sysindexes i
join qsys2.syskeys k
  on k.index_schema = i.index_schema
 and k.index_name = i.index_name
where i.table_schema = :SCHEMA
order by i.table_name, i.index_name, k.column_position;

-- 10. Members
select *
from qsys2.sysmemberstat
where system_table_schema = :LIBRARY
  and system_table_name = :FILE
order by member;

-- 11. Table/partition stats
select *
from qsys2.syspartitionstat
where system_table_schema = :LIBRARY
  and system_table_name = :FILE;

-- 12. Generate SQL evidence to stream file
call qsys2.generate_sql(
  database_object_name => :FILE,
  database_object_library_name => :LIBRARY,
  database_object_type => 'TABLE',
  source_stream_file => '/tmp/' concat :LIBRARY concat '_' concat :FILE concat '.sql',
  replace_option => '1'
);

-- 13. Parse statement dependencies
select *
from table(qsys2.parse_statement(
  statement_text => 'select * from ' concat :SCHEMA concat '.' concat :TABLE
)) as p;
