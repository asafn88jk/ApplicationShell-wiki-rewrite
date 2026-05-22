-- JETv3 QSYS2 discovery snippets.
-- These queries are implementation starting points. Bind schema/name parameters.

-- 1. Resolve target and classify broad SQL-visible object shape.
select
    f.table_schema,
    f.table_name,
    f.system_table_schema,
    f.system_table_name,
    f.native_type,
    f.sql_object_type
from qsys2.sysfiles f
where f.table_schema = ?
  and f.table_name = ?;

-- 2. Relation metadata fallback / cross-check.
select
    t.table_schema,
    t.table_name,
    t.system_table_schema,
    t.system_table_name,
    t.table_type
from qsys2.systables t
where t.table_schema = ?
  and t.table_name = ?;

-- 3. Columns and SQL-visible types.
select
    c.table_schema,
    c.table_name,
    c.column_name,
    c.ordinal_position,
    c.data_type,
    c.length,
    c.numeric_precision,
    c.numeric_scale,
    c.is_nullable
from qsys2.syscolumns c
where c.table_schema = ?
  and c.table_name = ?
order by c.ordinal_position;

-- 4. SQL indexes for a base relation.
select
    i.index_schema,
    i.index_name,
    i.system_index_schema,
    i.system_index_name,
    i.table_schema,
    i.table_name,
    i.system_table_schema,
    i.system_table_name,
    i.is_unique,
    i.column_count
from qsys2.sysindexes i
where i.table_schema = ?
  and i.table_name = ?;

-- 5. Ordered index key columns.
select
    k.index_schema,
    k.index_name,
    k.system_index_schema,
    k.system_index_name,
    k.ordinal_position,
    k.column_name,
    k.system_column_name,
    k.ordering,
    k.key_expression
from qsys2.syskeys k
where k.index_schema = ?
  and k.index_name = ?
order by k.ordinal_position;

-- 6. Formal constraints for a relation.
select
    c.constraint_schema,
    c.constraint_name,
    c.table_schema,
    c.table_name,
    c.constraint_type,
    c.enforced
from qsys2.syscst c
where c.table_schema = ?
  and c.table_name = ?;

-- 7. Key columns for PK/unique/FK constraints.
select
    k.constraint_schema,
    k.constraint_name,
    k.table_schema,
    k.table_name,
    k.column_name,
    k.ordinal_position
from qsys2.syskeycst k
where k.table_schema = ?
  and k.table_name = ?
order by k.constraint_schema, k.constraint_name, k.ordinal_position;

-- 8. Foreign key reference targets.
select
    r.constraint_schema,
    r.constraint_name,
    r.unique_constraint_schema,
    r.unique_constraint_name,
    r.match_option,
    r.update_rule,
    r.delete_rule
from qsys2.sysrefcst r
where r.constraint_schema = ?
  and r.constraint_name = ?;

-- 9. View dependencies where available on the target release.
select
    d.view_schema,
    d.view_name,
    d.object_schema,
    d.object_name,
    d.object_type
from qsys2.sysviewdep d
where d.view_schema = ?
  and d.view_name = ?;

-- 10. Direct import of an access-path provider.
select
    i.index_schema,
    i.index_name,
    i.table_schema,
    i.table_name,
    i.is_unique
from qsys2.sysindexes i
where i.index_schema = ?
  and i.index_name = ?;
