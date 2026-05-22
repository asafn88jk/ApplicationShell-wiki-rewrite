create table l0_relationship (
  id uuid primary key,
  kind varchar(32) not null,
  source_object_id uuid not null references l0_relation(id) on delete cascade,
  target_object_id uuid not null references l0_relation(id) on delete cascade,
  cardinality varchar(32) not null,
  status varchar(16) not null,
  created_at timestamp not null,
  updated_at timestamp not null
);

create table l0_relationship_column_pair (
  id uuid primary key,
  relationship_id uuid not null references l0_relationship(id) on delete cascade,
  ordinal_position integer not null,
  source_column_id uuid not null references l0_column(id) on delete cascade,
  target_column_id uuid not null references l0_column(id) on delete cascade,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ux_l0_relationship_pair_ordinal unique (relationship_id, ordinal_position)
);

create index ix_l0_relationship_source_object on l0_relationship(source_object_id);
create index ix_l0_relationship_target_object on l0_relationship(target_object_id);
create index ix_l0_relationship_pair_source_column on l0_relationship_column_pair(source_column_id);
create index ix_l0_relationship_pair_target_column on l0_relationship_column_pair(target_column_id);
