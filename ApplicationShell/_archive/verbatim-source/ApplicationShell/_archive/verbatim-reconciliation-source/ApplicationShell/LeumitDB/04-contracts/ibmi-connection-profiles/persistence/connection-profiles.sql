-- LeumitDB IBM i connection profile persistence contract.
-- Password values are encrypted before persistence and never selected into API DTOs.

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

-- No custom port column: application code derives 8471 when tls_enabled=false and 9471 when tls_enabled=true.
-- Active runtime connection is current-user runtime/session state and is not stored in this table.
