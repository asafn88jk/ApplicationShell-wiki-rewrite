create table compiled_vdb_artifact (
  id uuid primary key,
  virtual_database_id uuid not null references virtual_database(id) on delete cascade,
  virtual_database_version bigint not null,
  model_version varchar(64) not null,
  global_metadata_revision_id varchar(128) not null,
  artifact_json text not null,
  compiled_by_user_id uuid references leumitdb_users(id),
  compiled_at timestamp not null,
  created_at timestamp not null
);

create index ix_compiled_vdb_artifact_database
  on compiled_vdb_artifact(virtual_database_id, compiled_at);

create table published_vdb_artifact (
  virtual_database_id uuid primary key references virtual_database(id) on delete cascade,
  artifact_id uuid not null references compiled_vdb_artifact(id),
  published_by_user_id uuid references leumitdb_users(id),
  published_at timestamp not null
);
