-- Source/ref: ApplicationShell/LeumitDB/06-backend/user-management/spec.md
-- Target: ApplicationShell/backend/src/main/resources/db/migration/V001__access_ownership_schema.sql

create table leumitdb_users (
  id uuid primary key,
  username varchar(128) not null unique,
  password_hash text not null,
  enabled boolean not null,
  admin boolean not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ck_leumitdb_users_username_not_blank
    check (length(trim(username)) > 0),
  constraint ck_leumitdb_users_password_hash_not_blank
    check (length(trim(password_hash)) > 0)
);

create table leumitdb_sessions (
  session_id_hash char(64) primary key,
  user_id uuid not null,
  username varchar(128) not null,
  created_at timestamp not null,
  last_seen_at timestamp not null,
  expires_at timestamp not null,
  constraint fk_leumitdb_sessions_user
    foreign key (user_id) references leumitdb_users(id) on delete cascade,
  constraint ck_leumitdb_sessions_hash_length
    check (length(session_id_hash) = 64),
  constraint ck_leumitdb_sessions_expiry
    check (expires_at > created_at)
);

create index ix_leumitdb_sessions_user_id
  on leumitdb_sessions(user_id);

create index ix_leumitdb_sessions_expires_at
  on leumitdb_sessions(expires_at);

create table leumitdb_connection_profiles (
  id uuid primary key,
  owner_user_id uuid not null,
  name varchar(128) not null,
  host varchar(255) not null,
  default_schema varchar(128) not null,
  tls_enabled boolean not null,
  ibmi_username varchar(128) not null,
  ibmi_password_encrypted text not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint fk_connection_profile_owner
    foreign key (owner_user_id) references leumitdb_users(id),
  constraint ck_connection_profile_name_not_blank
    check (length(trim(name)) > 0),
  constraint ck_connection_profile_host_not_blank
    check (length(trim(host)) > 0),
  constraint ck_connection_profile_default_schema_not_blank
    check (length(trim(default_schema)) > 0),
  constraint ck_connection_profile_ibmi_username_not_blank
    check (length(trim(ibmi_username)) > 0),
  constraint ck_connection_profile_encrypted_password_not_blank
    check (length(trim(ibmi_password_encrypted)) > 0)
);

create unique index ux_leumitdb_connection_profiles_owner_name
  on leumitdb_connection_profiles(owner_user_id, name);
