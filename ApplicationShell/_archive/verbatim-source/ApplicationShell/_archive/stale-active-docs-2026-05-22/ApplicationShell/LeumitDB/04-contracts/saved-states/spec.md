---
id: leumitdb-saved-states-pack
status: draft
kind: contract
owner: LeumitDB
sourceNote: ApplicationShell/LeumitDB/04-contracts/saved-states.md
contractKind:
  - schema
  - command
  - persistence
implementationDeps: []
testingDeps: []
---

# LeumitDB Saved States Pack

This pack specializes SemanticShell manual saved states for LeumitDB authoring data.

## Artifacts

- Requirements: [[ApplicationShell/LeumitDB/04-contracts/saved-states/requirements.md]]
- Saved state schema: [[ApplicationShell/LeumitDB/04-contracts/saved-states/schemas/saved-state.schema.json]]
- Saved-state manifest schema: [[ApplicationShell/LeumitDB/04-contracts/saved-states/schemas/saved-state-manifest.schema.json]]
- Commands: [[ApplicationShell/LeumitDB/04-contracts/saved-states/commands/saved-state-commands.yaml]]
- Persistence rules: [[ApplicationShell/LeumitDB/04-contracts/saved-states/persistence/persistence-rules.md]]
- Examples: [[ApplicationShell/LeumitDB/04-contracts/saved-states/examples/valid-saved-state-manifest.json]], [[ApplicationShell/LeumitDB/04-contracts/saved-states/examples/invalid-session-included.json]]
- Tests: [[ApplicationShell/LeumitDB/04-contracts/saved-states/tests/contract-tests.md]]
- Open gaps: [[ApplicationShell/LeumitDB/04-contracts/saved-states/open-gaps.md]]

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `saved-states` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
- Inputs: request payloads, examples, schemas, commands, API files, or persistence files present in this pack.
- Outputs: validated contract artifacts, generated target declarations, and implementation-facing test cases.
- Validation rules: local validators must pass for pack structure, methodology, artifact syntax, examples, and references.
- Failure mapping: invalid examples and rejected commands/API requests must produce typed validation failures in the consuming implementation.
- Version rule: schema/API changes that break examples or generated targets require a contract-pack update in the same change.
- Artifact map:
  - `codegen`
  - `commands`
  - `examples`
  - `open-gaps.md`
  - `persistence`
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 3 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Saved states are stored in backend relational tables under the LeumitDB application schema.
- Each saved state stores searchable metadata columns and a JSON snapshot payload.
- Included entity categories are users, connection profile metadata without IBM i password values, metadata catalog, relationships, VDB authoring model, function packs, and UI layout state.
- Saved states are manually deleted by user/admin action; no automatic retention is defined.
- Restore first creates a preview conflict report; apply overwrites only selected authoring entities.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-064`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: saved state contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/management-screens]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| saved-state commands | save, restore, delete selected state | management activity handlers | SemanticShell command runtime backed by saved-state service | `SavedStateManifest` payload | command result with toast/Panel targets | state list refreshes; restore reloads authoring data | validation error or restore failure routed to Panel/toast |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Saved-state manifest | backend saved data | save state command | save/restore/delete commands | saved-state persistence | restore/delete | saved-state contract tests |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java` | `ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/saved-states/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/saved-states` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/saved-states --max-errors 120` |
| SemanticShell command runtime and LeumitDB persistence | local saved-state schemas and persistence rules | manual save/restore/delete flows | Scope or include/exclude changes require command registry, persistence rules, and management UI to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/saved-states/examples/valid-saved-state-manifest.json`.

```json
{
  "savedState": {
    "id": "6a17ab2e-7dc9-4e22-b781-8f18e64f4b31",
    "title": "before-claims-change",
    "createdAt": "2026-05-18T12:46:00Z",
    "note": "Manual recovery point before editing CLAIMS view.",
    "createdByUserId": "11111111-1111-4111-8111-111111111111"
  },
  "scope": "leumitdb-authoring-data",
  "includes": [
    "users",
    "connectionProfiles",
    "metadataSets",
    "virtualDatabases",
    "publishedVirtualDatabases",
    "savedStates",
    "l0Relationships"
  ],
  "excludes": [
    "activeJdbcClientSessions",
    "ibmiExternalState",
    "hiddenAutomaticRevisions",
    "ibmiPasswords",
    "avaticaPasswords"
  ],
  "sourceCommandId": "saveState"
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-064-001: The generated target paths for `saved-states` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-064-002: Local schemas/API/command manifests and valid/invalid fixtures for `saved-states` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-064-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/saved-states/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/saved-states --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-064`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/saved-states` | [[ApplicationShell/LeumitDB/04-contracts/saved-states]]; source spec [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/requirements]] | requirements input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/schemas/saved-state-manifest.schema.json]] | schema input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/schemas/saved-state.schema.json]] | schema input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/commands/saved-state-commands.yaml]] | command catalog input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/examples/invalid-session-included.json]] | fixture/example input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/examples/valid-saved-state-manifest.json]] | fixture/example input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/tests/contract-tests]] | contract test input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/tests/executable-checks]] | contract test input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/tests/gap-closure-tests]] | contract test input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-064-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-064-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
