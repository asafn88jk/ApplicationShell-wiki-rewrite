-- Source/ref: ApplicationShell/LeumitDB/06-backend/user-management/spec.md
-- Target: ApplicationShell/backend/src/test/resources/fixtures/access-ownership-e2e.sql
-- Fixture passwords:
--   admin / AdminPassw0rd!
--   analyst / UserPassw0rd!
--   disabled_user / DisabledPassw0rd!
--   legacy_bcrypt / LegacyPassw0rd!

insert into leumitdb_users (id, username, password_hash, enabled, admin, created_at, updated_at) values
  ('11111111-1111-4111-8111-111111111111', 'admin', '{bcrypt}$2y$12$W0vUZDvSHHZFaORi.mVRC.u0HcJOCre9LFmeDxCuDVk1DgZXiTkJW', true, true, timestamp '2026-01-01 00:00:00', timestamp '2026-01-01 00:00:00'),
  ('22222222-2222-4222-8222-222222222222', 'analyst', '{bcrypt}$2y$12$fX4Fly08sr6m1e2wF1pzT.NVTAH1jtetX8UnOFCHmvuPvGxE8xJnu', true, false, timestamp '2026-01-01 00:00:00', timestamp '2026-01-01 00:00:00'),
  ('33333333-3333-4333-8333-333333333333', 'disabled_user', '{bcrypt}$2y$12$t6st4m6zf.iJNFVbAx9OFuZhimX2rVuJ/UGQzWpEDfUbo4UXJIn6i', false, false, timestamp '2026-01-01 00:00:00', timestamp '2026-01-01 00:00:00'),
  ('44444444-4444-4444-8444-444444444444', 'legacy_bcrypt', '$2y$12$stNuEaiknQ3LowB1urrdQ.IbBP7F0j1RxrP1k761r478sb44bdxZu', true, false, timestamp '2026-01-01 00:00:00', timestamp '2026-01-01 00:00:00');

insert into leumitdb_connection_profiles
  (id, owner_user_id, name, host, default_schema, tls_enabled, ibmi_username, ibmi_password_encrypted, created_at, updated_at)
values
  ('55555555-5555-4555-8555-555555555551', '11111111-1111-4111-8111-111111111111', 'prod', 'admin-prod.example.test', 'ADMINDATA', true, 'IBMADMIN', 'fixture-encrypted-admin-prod', timestamp '2026-01-01 00:00:00', timestamp '2026-01-01 00:00:00'),
  ('55555555-5555-4555-8555-555555555552', '11111111-1111-4111-8111-111111111111', 'admin-only', 'admin-only.example.test', 'ADMINONLY', false, 'IBMADMIN', 'fixture-encrypted-admin-only', timestamp '2026-01-01 00:00:00', timestamp '2026-01-01 00:00:00'),
  ('55555555-5555-4555-8555-555555555553', '22222222-2222-4222-8222-222222222222', 'prod', 'analyst-prod.example.test', 'ANALYSTDATA', true, 'IBMANALYST', 'fixture-encrypted-analyst-prod', timestamp '2026-01-01 00:00:00', timestamp '2026-01-01 00:00:00');
