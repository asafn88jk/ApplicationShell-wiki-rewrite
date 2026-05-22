create table leumitdb_users (
  id uuid primary key,
  username varchar(128) not null unique,
  password_hash text not null,
  enabled boolean not null,
  admin boolean not null,
  display_name varchar(255),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ck_leumitdb_users_username_not_blank check (length(trim(username)) > 0),
  constraint ck_leumitdb_users_password_hash_not_blank check (length(trim(password_hash)) > 0)
);

create unique index ux_leumitdb_users_username_ci
  on leumitdb_users (lower(username));

-- API response DTOs select id, username, enabled, and admin only; password_hash is write-only persistence state.
