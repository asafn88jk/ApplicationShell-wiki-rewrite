---
id: leumitdb-node-classes
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/node-selection-contract.md
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
testingDeps: []
---

# Node Classes

This note is the readable index for the contract pack at [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec.md|node-classes/spec]].

## Pack summary

The pack provides node-class and activity-tree schemas, examples for all activities, and tests for no settings nodes plus one node to one editor surface set.

## Artifacts

- [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec.md|node-classes/spec]]
- `ApplicationShell/LeumitDB/04-contracts/node-classes/schemas`
- `ApplicationShell/LeumitDB/04-contracts/node-classes/examples`
- `ApplicationShell/LeumitDB/04-contracts/node-classes/tests`
- [[ApplicationShell/LeumitDB/04-contracts/node-classes/open-gaps|open-gaps]]

## Contract stance

- LeumitDB carries product-specific node, surface, provider, and handoff shapes.
- SemanticShell contracts remain product-neutral and are linked from the pack.
- Unknowns are recorded in the pack `open-gaps.md` rather than being treated as implementation behavior.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-057`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: node class registry contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/node-classes]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | Applies as binding/routing data only; this file renders no controls. Concrete controls, selectors, focus behavior, and shell placement are carried by [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]] and [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]]. |
| Backend/runtime behavior | N/A: no backend service, controller, repository, migration, or generated backend DTO is owned by this contract note. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| node-classes contract validation | local contract-pack validation and consuming command/API checks | consuming frontend/backend handlers from linked specs | N/A in this note; consuming specs own runtime endpoints | local schema/example DTOs | generated DTO/registry types listed below | valid fixtures pass and consumers import stable DTOs | invalid fixtures fail with local schema/test evidence |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/node-classes/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| N/A | no `codegen/target-files.md` or `codegen/targets.yaml` declares generated output for this pack | N/A | Add a local codegen manifest in a future packet before creating generated files; handwritten consumers must stay outside generated roots. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/node-classes/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/node-classes` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/node-classes --max-errors 120` |
| SemanticShell node selection contract | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | activity tree registry consumers | Node kind or surface binding changes require node examples, surface bindings, and frontend activity layouts to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/node-classes/examples/valid-connections-activity.json`.

```json
{
  "activityId": "connections.activity",
  "node": {
    "id": "profile:claims-prod",
    "kind": "connectionProfile",
    "label": "Claims PROD",
    "surfaceBindingId": "connectionProfile.form",
    "properties": {
      "profileName": "claims-prod",
      "activeRuntime": true
    },
    "children": []
  }
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-057-001: The generated target paths for `node-classes` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-057-002: Local schemas/API/command manifests and valid/invalid fixtures for `node-classes` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-057-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/node-classes.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/node-classes --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-057`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/node-classes` | [[ApplicationShell/LeumitDB/04-contracts/node-classes]]; source spec [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/requirements]] | requirements input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/schemas/activity-tree-node.schema.json]] | schema input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/schemas/node-class-manifest.schema.json]] | schema input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/invalid-metadata-input-tree-node.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/invalid-settings-node.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/valid-connections-activity.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/valid-function-packs-activity.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/valid-management-activity.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/valid-metadata-catalog-activity.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/valid-node-class-manifest.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/examples/valid-virtual-databases-activity.json]] | fixture/example input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/tests/contract-cases.yaml]] | contract test input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/tests/contract-tests]] | contract test input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/tests/executable-checks]] | contract test input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes/tests/gap-closure-tests]] | contract test input for `LeumitDB/node-classes` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-057-001 | N/A | Direct dependency `LeumitDB/node-classes` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/node-classes/spec]] | [[ApplicationShell/LeumitDB/04-contracts/node-classes]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
