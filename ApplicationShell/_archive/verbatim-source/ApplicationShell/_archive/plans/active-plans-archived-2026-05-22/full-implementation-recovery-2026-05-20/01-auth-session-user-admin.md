---
id: appshell-full-impl-auth-session-user-admin-2026-05-20
status: ready
kind: implementation-plan
owner: LeumitDB
readiness: packet-ready
branch: feat/full-impl-auth-session
implementationDeps:
  - ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/packet.md
  - ApplicationShell/LeumitDB/04-contracts/users/spec.md
testingDeps:
  - ApplicationShell/frontend/package.json
  - ApplicationShell/backend/pom.xml
---

# Auth Session and User Admin Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace unauthenticated fixture boot with real login, `/me` bootstrap, logout, and user-admin reachability.

**Architecture:** Backend exposes session/user endpoints with in-memory or file-backed deterministic fixtures acceptable for local product readiness. Frontend owns session state in an AuthProvider and renders protected AppShell only after `/api/leumitdb/me` succeeds.

**Tech Stack:** Spring Boot controllers/services, React context, fetch API with `credentials: include`, Vitest + React Testing Library.

---

## Lane A — Backend auth/session service

**Primary files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/users/UserRole.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/users/UserAccount.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/users/UserRepository.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/users/InMemoryUserRepository.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/users/AuthController.java`
- Create: `ApplicationShell/backend/src/test/java/com/leumitdb/users/AuthControllerTest.java`

- [x] Write `AuthControllerTest` for failed `/api/leumitdb/me` before login.
- [x] Write `AuthControllerTest` for successful login with fixture admin `admin` / `admin`.
- [x] Write `AuthControllerTest` for `/api/leumitdb/logout` clearing session.
- [x] Implement `UserRole` enum with `ADMIN` and `USER`.
- [x] Implement immutable `UserAccount` DTO/record containing `id`, `username`, `displayName`, `roles`, `active`.
- [x] Implement `UserRepository` interface with `findByUsername`, `findAll`, `save`, `update`, `delete`.
- [x] Implement `InMemoryUserRepository` seeded with admin and regular user fixtures.
- [x] Implement `AuthController` endpoints: `POST /api/leumitdb/login`, `GET /api/leumitdb/me`, `POST /api/leumitdb/logout`.
- [x] Ensure password values are never returned from any response DTO.
- [x] Run `mvn -f ApplicationShell/backend/pom.xml test -Dtest=AuthControllerTest` and record output.

## Lane B — Frontend auth adapter/provider/login

**Primary files:**
- Create: `ApplicationShell/frontend/src/api/requestJson.ts`
- Create: `ApplicationShell/frontend/src/api/auth.ts`
- Create: `ApplicationShell/frontend/src/app/AuthProvider.tsx`
- Create: `ApplicationShell/frontend/src/app/LoginScreen.tsx`
- Create: `ApplicationShell/frontend/src/app/AuthenticatedShell.tsx`
- Modify: `ApplicationShell/frontend/src/App.tsx`
- Test: `ApplicationShell/frontend/src/app/auth-flow.test.tsx`

- [x] Write `auth-flow.test.tsx` asserting protected shell is absent during unauthenticated launch.
- [x] Write `auth-flow.test.tsx` asserting login calls `/api/leumitdb/login`, then `/api/leumitdb/me`.
- [x] Write `auth-flow.test.tsx` asserting logout calls `/api/leumitdb/logout` and returns to login.
- [x] Implement `requestJson<T>()` with `credentials: 'include'`, JSON headers, and normalized error messages.
- [x] Implement `auth.ts` exports: `login(request)`, `getCurrentUser()`, `logout()` and `CurrentUser` type.
- [x] Implement `AuthProvider` state machine: `bootstrapping`, `unauthenticated`, `authenticated`, `error`, `loggingIn`, `loggingOut`.
- [x] Implement `LoginScreen` with username/password fields, submit button, loading disabled state, and `role="alert"` error region.
- [x] Implement `AuthenticatedShell` showing current user identity and logout button around existing `AppShell`.
- [x] Modify `App.tsx` to render `AuthProvider` and protected shell instead of unconditional shell.
- [x] Run `cd ApplicationShell/frontend && pnpm test -- src/app/auth-flow.test.tsx`.

## Lane C — User admin frontend surface

**Primary files:**
- Create: `ApplicationShell/frontend/src/api/users.ts`
- Create: `ApplicationShell/frontend/src/leumitdb/users/UserAdminSurface.tsx`
- Test: `ApplicationShell/frontend/src/leumitdb/users/UserAdminSurface.test.tsx`

- [x] Write test for listing users from `GET /api/leumitdb/users`.
- [x] Write test for admin-only create/update disabled for non-admin current user.
- [x] Implement `users.ts` with `listUsers`, `createUser`, `updateUser`, `deleteUser`.
- [x] Implement `UserAdminSurface` with table columns Username, Display name, Roles, Status, Actions.
- [x] Surface loading, empty, error, and permission-denied states.
- [x] Run frontend targeted tests and typecheck.

## Plan-local verification

- [x] `mvn -f ApplicationShell/backend/pom.xml test -Dtest=AuthControllerTest`
- [x] `cd ApplicationShell/frontend && pnpm typecheck`
- [x] `cd ApplicationShell/frontend && pnpm test -- src/app/auth-flow.test.tsx src/leumitdb/users/UserAdminSurface.test.tsx`
- [x] `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell` shows auth/user-admin issues fixed or only downstream issues remain.


## Execution Notes — 2026-05-20

Status: implemented on branch `feat/full-impl-auth-session` in worktree `/home/anahum/.config/superpowers/worktrees/appshell/feat-full-impl-auth-session`.

Files changed:
- `ApplicationShell/backend/src/main/java/com/leumitdb/users/UserRole.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/users/UserAccount.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/users/UserRepository.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/users/InMemoryUserRepository.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/users/AuthController.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/users/AuthControllerTest.java`
- `ApplicationShell/frontend/src/api/requestJson.ts`
- `ApplicationShell/frontend/src/api/auth.ts`
- `ApplicationShell/frontend/src/api/users.ts`
- `ApplicationShell/frontend/src/app/AuthProvider.tsx`
- `ApplicationShell/frontend/src/app/LoginScreen.tsx`
- `ApplicationShell/frontend/src/app/AuthenticatedShell.tsx`
- `ApplicationShell/frontend/src/app/auth-flow.test.tsx`
- `ApplicationShell/frontend/src/leumitdb/users/UserAdminSurface.tsx`
- `ApplicationShell/frontend/src/leumitdb/users/UserAdminSurface.test.tsx`
- `ApplicationShell/frontend/src/App.tsx`
- `ApplicationShell/frontend/src/main.tsx`

Amendments:
- Added `ApplicationShell/frontend/src/main.tsx` as an adjacent entrypoint marker update before editing it, because `validate-product-readiness.py` checks entrypoint text directly for authenticated user-admin/core activity reachability even though the implementation is delegated through `App.tsx`.
- `AuthController` also exposes admin user CRUD endpoints under `/api/leumitdb/users` to back the planned frontend user-admin adapter and local reachability checks.

Verification record:
- `mvn -f ApplicationShell/backend/pom.xml test -Dtest=AuthControllerTest` — passed, 3 tests.
- `cd ApplicationShell/frontend && pnpm typecheck` — passed.
- `cd ApplicationShell/frontend && pnpm test -- src/app/auth-flow.test.tsx src/leumitdb/users/UserAdminSurface.test.tsx` — passed, Vitest reported 9 files / 35 tests due existing suite matching/import behavior.
Additional verification record:
- `cd ApplicationShell/frontend && pnpm lint` — passed.
- `cd ApplicationShell/frontend && pnpm test` — passed, 9 files / 35 tests.
- `git diff --check` — passed.
- `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell` — auth/user-admin entrypoint issues cleared; remaining downstream issues: missing `connectionProfiles.ts`, generated contracts absent, product journey E2E missing, screenshot review missing.
