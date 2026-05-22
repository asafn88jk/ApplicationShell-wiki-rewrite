---
id: leumitdb-user-and-profile-model
status: draft
kind: architecture
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# User And Profile Model

LeumitDB users and IBM i users are separate.

## LeumitDB User

```ts
type LeumitDbUser = {
  id: string
  username: string
  passwordHash: string
  enabled: boolean
  admin: boolean
}
```

LeumitDB username/password is used for frontend login and Avatica login. New password hashes use Spring Security BCrypt strength `12` with a `{bcrypt}` prefix. Legacy BCrypt strings without the prefix may be accepted and rewritten after successful password verification or password reset. No other login method is part of this model.

Frontend login creates a server-side Spring Security HTTP session identified by the `leumitdb_session` cookie. Avatica login uses HTTP Basic credentials from `avatica_user` and `avatica_password` and does not use the browser session.

Bootstrap admin creation runs only when the user table is empty and both `LEUMITDB_BOOTSTRAP_ADMIN_USERNAME` and `LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD` are non-blank. It creates one enabled admin user with a BCrypt hash and no default password.

## IBM i Connection Profile

```ts
type IbmiConnectionProfile = {
  ownerUsername: string
  name: string
  host: string
  defaultSchema: string
  tlsEnabled: boolean
  ibmiUsername: string
  ibmiPasswordEncrypted: string
}
```

Connection profiles are per LeumitDB user.

`name`, `host`, `defaultSchema`, `tlsEnabled`, `ibmiUsername`, and IBM i password are required when saving a usable profile. Profile names are unique only within one owner user.

IBM i username/password values are set in Connections activity. IBM i passwords are encrypted with the profile encryption key before persistence. New ciphertext uses an AES-GCM envelope with key id, random nonce, and authentication tag; the encryption key is supplied by backend secret configuration and is never stored in the database or returned by APIs.

## Active Runtime Connection

Each logged-in LeumitDB user/session has at most one active runtime connection.

Only one browser window per user is assumed. Active state lives in the frontend server-side HTTP session and stores only user id, profile id/name, and timestamps. The selected profile is reloaded and owner-checked before use.

Connecting to a profile means:

```text
backend opens or verifies direct JT400 JDBC access using selected profile
→ backend records that profile as active runtime connection for that LeumitDB user
```

No sidecar process is started.

No Avatica connection is involved in this frontend connect action.

Metadata Catalog import and refresh use the current user's active runtime connection.

If the current user has no active runtime connection, Metadata Catalog import and refresh are disabled.

## Avatica Profile Selection

Avatica JDBC URL selects `connectionProfileName`.

Avatica username/password authenticates the LeumitDB user.

After authentication, backend loads the IBM i connection profile with that name owned by the authenticated LeumitDB user.

The selected profile supplies IBM i username/password for backend runtime access to IBM i.

## Port Rule

LeumitDB does not expose a custom port field for IBM i profiles.

JT400/JDBC port follows TLS choice:

```text
tlsEnabled = false -> 8471
tlsEnabled = true  -> 9471
```

## Purpose

Define the runtime shape and boundaries for User And Profile Model.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid state or unavailable dependency is rejected before saved data changes.
- Errors are surfaced through the consuming UI contract.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Architecture check: implementation keeps stated boundaries.
- Contract check: consuming specs reference this model explicitly.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-034`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.user.and.profile.model.open` | User And Profile Model | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.user.and.profile.model.open` | `data-testid="leumitdb.user.and.profile.model.open"; aria-label="Open User And Profile Model"` |
| `leumitdb.user.and.profile.model.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.user.and.profile.model.refresh` | `data-testid="leumitdb.user.and.profile.model.refresh"` |
| `leumitdb.user.and.profile.model.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.user.and.profile.model.filter.local` | `data-testid="leumitdb.user.and.profile.model.search"` |
| `leumitdb.user.and.profile.model.list` | User And Profile Model list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.user.and.profile.model.select` | `data-testid="leumitdb.user.and.profile.model.list"; role="tree" or role="table"` |
| `leumitdb.user.and.profile.model.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.user.and.profile.model.apply` | `data-testid="leumitdb.user.and.profile.model.primary"` |
| `leumitdb.user.and.profile.model.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.user.and.profile.model.select` | `data-testid="leumitdb.user.and.profile.model.details"` |
| `leumitdb.user.and.profile.model.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.user.and.profile.model.cancel` | `data-testid="leumitdb.user.and.profile.model.cancel"` |
| `leumitdb.user.and.profile.model.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.user.and.profile.model.submit` | `data-testid="leumitdb.user.and.profile.model.submit"` |
| `leumitdb.user.and.profile.model.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.user.and.profile.model.error"; role="alert"` |
| `leumitdb.user.and.profile.model.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.user.and.profile.model.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.user.and.profile.model.open` | ActivityBar/Explorer/menu selection | `UserAndProfileModelContribution.open` | `local shell selection` | `none` | `UserAndProfileModelViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.user.and.profile.model.refresh` | Refresh button or initial load | `UserAndProfileModelApi.refresh` | `GET /api/leumitdb/user-and-profile-model` | `query params from filter state` | `UserAndProfileModelView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.user.and.profile.model.validate` | Field blur, form submit, or explicit validate command | `UserAndProfileModelApi.validate` | `POST /api/leumitdb/user-and-profile-model/validate or backend validation service` | `UserAndProfileModelRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.user.and.profile.model.apply` | Primary action / Apply / Save / Compile | `UserAndProfileModelApi.apply` | `POST /api/leumitdb/user-and-profile-model` | `UserAndProfileModelRequest` | `UserAndProfileModelResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.user.and.profile.model.cancel` | Cancel button or Escape | `UserAndProfileModelDialog.cancel` | `local UI-only` | `none` | `UserAndProfileModelViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-034-001: User And Profile Model has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-034-002: Missing items `IR-03, IR-04, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-034-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-034-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/03-architecture/user-and-profile-model.md` plus row `IRT-034` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-034`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-034-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
