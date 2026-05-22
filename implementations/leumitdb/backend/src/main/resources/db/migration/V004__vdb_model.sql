create table virtual_database (
  id uuid primary key,
  name varchar(128) not null,
  display_name varchar(256) not null,
  description varchar(2000),
  model_version bigint not null default 0,
  created_by_user_id uuid not null references leumitdb_users(id),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_virtual_database_name unique (name),
  constraint ck_virtual_database_name_not_blank check (length(trim(name)) > 0),
  constraint ck_virtual_database_display_name_not_blank check (length(trim(display_name)) > 0)
);

create table vdb_schema (
  id uuid primary key,
  virtual_database_id uuid not null references virtual_database(id) on delete cascade,
  ordinal_position integer not null,
  schema_name varchar(128) not null,
  display_name varchar(256),
  description varchar(2000),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_vdb_schema_name unique (virtual_database_id, schema_name),
  constraint ux_vdb_schema_ordinal unique (virtual_database_id, ordinal_position),
  constraint ck_vdb_schema_name_not_blank check (length(trim(schema_name)) > 0)
);

create table vdb_sql_object (
  id uuid primary key,
  schema_id uuid not null references vdb_schema(id) on delete cascade,
  ordinal_position integer not null,
  model_layer varchar(8) not null,
  object_kind varchar(32) not null,
  object_name varchar(128) not null,
  source_relation_id uuid references l0_relation(id),
  calcite_sql text,
  avatica_exposed boolean not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_vdb_sql_object_name unique (schema_id, object_name),
  constraint ux_vdb_sql_object_ordinal unique (schema_id, ordinal_position),
  constraint ck_vdb_sql_object_name_not_blank check (length(trim(object_name)) > 0)
);

create table vdb_field_mapping (
  id uuid primary key,
  object_id uuid not null references vdb_sql_object(id) on delete cascade,
  ordinal_position integer not null,
  field_name varchar(128) not null,
  source_column_id uuid references l0_column(id),
  field_expression text,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_vdb_field_mapping_name unique (object_id, field_name),
  constraint ux_vdb_field_mapping_ordinal unique (object_id, ordinal_position),
  constraint ck_vdb_field_mapping_name_not_blank check (length(trim(field_name)) > 0)
);
