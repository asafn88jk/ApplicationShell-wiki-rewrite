create table metadata_set (
  id uuid primary key,
  set_kind varchar(16) not null,
  name varchar(128) not null,
  display_name varchar(256) not null,
  description varchar(2000),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_metadata_set_kind_name unique (set_kind, name)
);

create table l0_relation (
  id uuid primary key,
  stable_key varchar(320) not null,
  sql_schema varchar(128) not null,
  sql_name varchar(128) not null,
  system_schema varchar(10),
  system_name varchar(10),
  relation_kind varchar(16) not null,
  source_kind varchar(32) not null,
  source_native_type varchar(64),
  source_sql_object_type varchar(64),
  source_table_type varchar(64),
  import_status varchar(32) not null,
  last_imported_at timestamp not null,
  last_observed_at timestamp not null,
  import_generation bigint not null,
  source_fingerprint varchar(128),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_relation_stable_key unique (stable_key),
  constraint ux_l0_relation_sql_name unique (sql_schema, sql_name)
);

create table l0_column (
  id uuid primary key,
  relation_id uuid not null references l0_relation(id) on delete cascade,
  ordinal_position integer not null,
  column_name varchar(128) not null,
  system_column_name varchar(10),
  source_sql_type_name varchar(64) not null,
  jdbc_type integer,
  calcite_type_name varchar(64) not null,
  length integer,
  numeric_precision integer,
  numeric_scale integer,
  nullable boolean not null,
  large_object boolean not null default false,
  special_type boolean not null default false,
  hidden boolean not null default false,
  column_expression text,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_column_ordinal unique (relation_id, ordinal_position),
  constraint ux_l0_column_name unique (relation_id, column_name)
);

create table l0_access_path (
  id uuid primary key,
  stable_key varchar(512) not null,
  base_relation_id uuid not null references l0_relation(id) on delete cascade,
  provider_sql_schema varchar(128) not null,
  provider_sql_name varchar(128) not null,
  provider_system_schema varchar(10),
  provider_system_name varchar(10),
  provider_kind varchar(32) not null,
  unique_tuple boolean not null,
  usable boolean not null,
  sparse_or_filtered boolean not null default false,
  encoded_vector boolean not null default false,
  diagnostic_code varchar(128),
  last_imported_at timestamp not null,
  import_generation bigint not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_access_path_stable_key unique (stable_key),
  constraint ux_l0_access_path_provider unique (base_relation_id, provider_sql_schema, provider_sql_name, provider_kind)
);

create table l0_access_path_key_part (
  id uuid primary key,
  access_path_id uuid not null references l0_access_path(id) on delete cascade,
  ordinal_position integer not null,
  column_name varchar(128),
  system_column_name varchar(10),
  ordering varchar(8),
  key_expression text,
  expression_key boolean not null default false,
  usable_for_column_predicate boolean not null default true,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_access_path_key_ordinal unique (access_path_id, ordinal_position)
);

create table l0_constraint (
  id uuid primary key,
  stable_key varchar(512) not null,
  relation_id uuid not null references l0_relation(id) on delete cascade,
  constraint_schema varchar(128) not null,
  constraint_name varchar(128) not null,
  constraint_kind varchar(32) not null,
  enforced varchar(32),
  referenced_constraint_schema varchar(128),
  referenced_constraint_name varchar(128),
  referenced_relation_id uuid references l0_relation(id),
  match_option varchar(32),
  update_rule varchar(32),
  delete_rule varchar(32),
  last_imported_at timestamp not null,
  import_generation bigint not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_constraint_stable_key unique (stable_key),
  constraint ux_l0_constraint_name unique (constraint_schema, constraint_name)
);

create table l0_constraint_key_part (
  id uuid primary key,
  constraint_id uuid not null references l0_constraint(id) on delete cascade,
  ordinal_position integer not null,
  column_name varchar(128) not null,
  referenced_column_name varchar(128),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_constraint_key_ordinal unique (constraint_id, ordinal_position)
);

create table l0_relation_dependency (
  id uuid primary key,
  derived_relation_id uuid not null references l0_relation(id) on delete cascade,
  target_relation_id uuid references l0_relation(id),
  target_sql_schema varchar(128) not null,
  target_sql_name varchar(128) not null,
  dependency_kind varchar(32) not null,
  evidence_source varchar(64) not null,
  diagnostic_code varchar(128),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_relation_dependency_target unique (derived_relation_id, target_sql_schema, target_sql_name, dependency_kind)
);

create table metadata_set_input_sql_name (
  id uuid primary key,
  set_id uuid not null references metadata_set(id) on delete cascade,
  ordinal_position integer not null,
  sql_schema varchar(128) not null,
  sql_name varchar(128) not null,
  include_related_access_paths boolean not null default true,
  include_related_derived_relations boolean not null default false,
  last_status varchar(32) not null,
  last_diagnostic_code varchar(128),
  last_target_relation_id uuid references l0_relation(id),
  last_target_access_path_id uuid references l0_access_path(id),
  last_imported_at timestamp,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_metadata_set_input_name unique (set_id, sql_schema, sql_name),
  constraint ux_metadata_set_input_ordinal unique (set_id, ordinal_position)
);

create table metadata_virtual_schema_namespace (
  id uuid primary key,
  set_id uuid not null references metadata_set(id) on delete cascade,
  namespace_name varchar(128) not null,
  label varchar(256) not null,
  description varchar(2000),
  sort_order integer not null default 0,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_metadata_virtual_schema_namespace unique (set_id, namespace_name)
);

create table metadata_set_member_reference (
  id uuid primary key,
  set_id uuid not null references metadata_set(id) on delete cascade,
  relation_id uuid not null references l0_relation(id) on delete cascade,
  access_path_id uuid references l0_access_path(id) on delete cascade,
  namespace_id uuid references metadata_virtual_schema_namespace(id) on delete set null,
  added_from_input_id uuid references metadata_set_input_sql_name(id) on delete set null,
  member_role varchar(32) not null,
  member_target_key varchar(512) not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_metadata_set_member_target unique (set_id, member_target_key)
);

create table l0_diagnostic (
  id uuid primary key,
  severity varchar(16) not null,
  diagnostic_code varchar(128) not null,
  message varchar(4000) not null,
  sql_schema varchar(128),
  sql_name varchar(128),
  input_id uuid references metadata_set_input_sql_name(id) on delete set null,
  relation_id uuid references l0_relation(id) on delete cascade,
  access_path_id uuid references l0_access_path(id) on delete cascade,
  evidence_source varchar(64),
  created_at timestamp not null
);
