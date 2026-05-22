# LeumitDB Connection Repair Plan — 2026-05-21

## Root cause

The live dev backend was started by `implementations/leumitdb/scripts/dev.mjs` with bootstrap admin credentials but **without** an IBM i password encryption key. Connection profile creation calls `AesGcmIbmiPasswordEncryptor.encrypt(...)`; with `leumitdb.crypto.ibmi-password.active-key` unset, the backend throws `IbmiPasswordCryptoException`, and `ConnectionsApiExceptionHandler` masks it as:

```json
{"errorCode":"LEUMITDB_INTERNAL_ERROR","message":"Connection request failed"}
```

That means the UI was failing before it ever reached the real JT400 `connect` / `test` step.

## Execution checklist

- [x] Reproduce the failure against the running backend.
- [x] Confirm the backend process environment lacks the IBM i password encryption key.
- [x] Confirm `/api/leumitdb/connection-profiles` returns 500 after login.
- [x] Add safe dev defaults for the encryption key in the dev launcher only.
- [x] Document required environment variables for non-dev launch paths.
- [x] Replace the opaque masked crypto config error with an actionable backend error message.
- [x] Add backend regression coverage for missing crypto configuration diagnostics.
- [x] Add a dev-launch regression guard so the default dev process can create connection profiles.
- [x] Run backend tests.
- [x] Run frontend checks.
- [x] Restart the live dev backend with the repaired environment.
- [x] Smoke test login, profile creation, and the real connection endpoint path.

## Acceptance criteria

- Profile creation no longer fails with `Connection request failed` under `pnpm run dev`.
- Missing encryption-key configuration is reported as an explicit backend configuration problem, not hidden as a generic connection error.
- `POST /api/leumitdb/connection-profiles` returns `201` when launched through the dev script.
- `POST /api/leumitdb/connection-profiles/{id}/connect` reaches JT400 and returns either:
  - `200` with active runtime connection when credentials/network are valid, or
  - a classified IBM i error (`IBMI_AUTH_FAILED`, `IBMI_CONNECTION_UNREACHABLE`, `IBMI_CONNECTION_TIMEOUT`, `IBMI_TLS_FAILED`) when the external host/credentials reject the connection.
- No fake success is allowed.

## Verification evidence

- `pnpm --dir implementations/leumitdb run check` — passed.
  - contracts check passed.
  - dev environment Node tests passed: 2 tests.
  - frontend typecheck/lint/Vitest/build passed: 16 Vitest files, 60 tests.
  - backend Maven tests passed: 66 tests.
- `pnpm --dir implementations/leumitdb run check:e2e` — passed: 5 Playwright tests.
- Live smoke against restarted dev server on 2026-05-21 10:53 IDT:
  - `POST /api/leumitdb/login` returned `200`.
  - `POST /api/leumitdb/connection-profiles` returned `201` for `PUB400-SMOKE`.
  - `POST /api/leumitdb/connection-profiles/{id}/connect` reached JT400 and returned `502 IBMI_AUTH_FAILED` with dummy smoke credentials, proving the app now gets past credential storage/configuration and performs the real IBM i connection attempt.
