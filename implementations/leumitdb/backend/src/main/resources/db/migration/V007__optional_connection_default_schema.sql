alter table leumitdb_connection_profiles
  drop constraint if exists ck_connection_profile_default_schema_not_blank;

alter table leumitdb_connection_profiles
  alter column default_schema drop not null;
