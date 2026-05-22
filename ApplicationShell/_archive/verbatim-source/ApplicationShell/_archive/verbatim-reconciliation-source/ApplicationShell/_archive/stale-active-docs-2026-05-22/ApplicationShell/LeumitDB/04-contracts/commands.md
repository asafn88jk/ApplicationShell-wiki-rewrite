---
id: leumitdb-commands
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide.md
testingDeps:
  - LeumitDB backend command handlers implemented
  - frontend command service implemented
---

# Commands

LeumitDB commands are stable action ids executed through the SemanticShell command runtime.

The cold implementation pack is [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]. It contains:

- command id, request envelope, result envelope, and selection schemas;
- command registry YAML with all ids currently declared by this spec;
- valid/invalid examples;
- contract tests and codegen targets;
- open gaps for command-specific payload DTOs.

## Preserved rules

- Explorer context menus and editor toolbars use the same command ids.
- Backend validation decides command results.
- Saved data changes go through command runtime unless another contract explicitly declares a CRUD API.
- `importMetadata` and `refreshMetadata` use the current user's active runtime connection.
- Connection test/connect/disconnect, metadata import/refresh, compile, and publish use [[ApplicationShell/LeumitDB/04-contracts/operation-overlays|operation overlays]].

## Pack links

- [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]
- [[ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml]]
- [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]]
- [[ApplicationShell/LeumitDB/04-contracts/commands/tests/contract-tests]]

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-045`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: LeumitDB command envelope/registry contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/commands]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/commands/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | Applies for semantic validation reports: Jena/SHACL findings map to [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] with `source: "jena-shacl"` and targets from [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]]. Shape files are local contract artifacts only when explicitly added by a future SHACL packet. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| LeumitDB command runtime | toolbar/context/menu/lifecycle command dispatch | command registry and activity handlers | SemanticShell command runtime or explicit REST API where specified | `CommandRequest` / command-specific payload | `CommandResult` with result targets and issues | declared frontend resources refresh and result targets update | invalid id, permission, validation, or backend errors return typed command result |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/commands/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | `ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | `ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/commands/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/commands` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/commands --max-errors 120` |
| SemanticShell command runtime | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | command dispatch/registry | Command id, envelope, or result target changes require registry, UI bindings, and operation overlays to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-import-command-request.json`.

```json
{
  "commandId": "importMetadata",
  "source": "metadataCatalog.toolbar",
  "primarySelection": {
    "activityId": "metadataCatalog.activity",
    "nodeKind": "metadataSet",
    "nodeId": "33333333-3333-4333-8333-333333333333"
  },
  "payload": {
    "metadataSetId": "33333333-3333-4333-8333-333333333333"
  },
  "kind": "apply",
  "requestId": "cmd-2026-05-18-001"
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-045-001: The generated target paths for `commands` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-045-002: Local schemas/API/command manifests and valid/invalid fixtures for `commands` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-045-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/commands.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/commands --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-045`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/commands` | [[ApplicationShell/LeumitDB/04-contracts/commands]]; source spec [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/commands/requirements]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-request.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-result.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/selection-ref.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/invalid-command-id.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-import-command-request.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-rejected-result.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/contract-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/executable-checks]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/gap-closure-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-045-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-045-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-045-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
