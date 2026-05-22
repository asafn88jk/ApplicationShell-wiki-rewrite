# LeumitDB Runtime Connection + Profile Editability Repair Plan

Date: 2026-05-21

## Root cause record

The live backend stack trace for Test/Connect showed `com.ibm.as400.access.ExtendedIllegalStateException: socketProperties: Property was not changed.` escaping from the JT400 JDBC driver during `DriverManager.getConnection(...)`. The current runtime tester only caught `SQLException`, so this unchecked JT400 failure bypassed the runtime exception mapper and surfaced in the UI as a raw HTTP 500.

The selected connection editor was also a static read-only detail card. The backend and frontend API already expose `PUT /api/leumitdb/connection-profiles/{id}`, but the workbench never rendered an edit form or save command for selected profiles.

## Acceptance criteria

- Test and Connect must never leak the JT400 unchecked driver/property exception as a raw HTTP 500.
- Unsupported JT400 socket properties must not be sent by runtime validation or metadata discovery connection creation.
- Driver/runtime failures must return structured LeumitDB error bodies so the panel displays actionable feedback.
- Selecting a connection profile must allow editing host, schema, IBM i user, TLS, and optional password replacement.
- Saving a selected profile must call the existing update API, refresh the tree/editor state, and not force password re-entry unless changing it.
- Automated regression coverage must exist for the connection-property/runtime failure and editable profile save path.
- Live smoke must prove the running app no longer returns the raw HTTP 500 for connection requests.

## Execution checklist

- [x] Inspect the live backend exception and identify the failing component boundary.
- [x] Confirm the selected connection profile editor is read-only despite an available update API.
- [x] Remove unsupported JT400 socket timeout properties from runtime and metadata connection factories.
- [x] Classify unchecked JT400 driver/runtime failures into structured runtime API errors.
- [x] Add backend regression tests for JT400 property construction and unchecked driver failure classification.
- [x] Add an editable selected-profile form with an explicit Save changes command.
- [x] Add frontend regression tests for editing and saving a selected connection profile.
- [x] Run focused backend/frontend checks for the repaired scope.
- [x] Restart the local dev stack and live-smoke connection Test/Connect so raw HTTP 500 is eliminated.
- [x] Update this checklist with verification evidence.


## Verification evidence

- `mvn -f implementations/leumitdb/backend/pom.xml -Dtest=Jt400RuntimeConnectionTesterTest test` completed successfully for the new JT400 property/runtime-classification regression coverage.
- `mvn -f implementations/leumitdb/backend/pom.xml test` completed successfully for the backend suite after the runtime repair.
- `pnpm --dir implementations/leumitdb --filter @leumitdb/frontend typecheck`, frontend test run, lint, and build completed successfully after the editable-profile UI change.
- `pnpm --dir implementations/leumitdb run check` completed successfully for contracts, dev-env, frontend, and backend gates.
- `pnpm --dir implementations/leumitdb run check:e2e` completed successfully after restarting the local dev stack.
- Live smoke on `localhost:8080` logged in, created `PUB400-SMOKE`, saved an edit through `PUT /api/leumitdb/connection-profiles/{id}`, then called Test and Connect. Both connection actions returned structured `502` `IBMI_AUTH_FAILED` for the dummy password instead of raw HTTP 500 / JT400 `socketProperties` leakage.
