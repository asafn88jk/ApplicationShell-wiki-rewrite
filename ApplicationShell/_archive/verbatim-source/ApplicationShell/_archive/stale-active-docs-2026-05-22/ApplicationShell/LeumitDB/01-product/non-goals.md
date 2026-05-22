---
id: leumitdb-non-goals
status: draft
kind: product
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Non-Goals

## Shell And Product Boundary

LeumitDB does not define a custom shell frame.

LeumitDB does not fork SemanticShell editor hosts, command runtime, activity layout, overlay host, or saved-state pattern.

LeumitDB does not put product-specific behavior into SemanticShell.

## Access

LeumitDB does not add login methods beyond username/password.

LeumitDB does not treat LeumitDB users as IBM i users.

LeumitDB does not put IBM i username/password in the Avatica URL.

LeumitDB does not add per-object permissions in current scope.

LeumitDB does not create user-owned schemas, user-owned virtual databases, user-scoped published schemas, or per-user authoring areas.

## Connections

LeumitDB does not start a sidecar process for IBM i access.

LeumitDB does not expose a custom IBM i port field. TLS choice decides 8471 or 9471.

LeumitDB does not fetch metadata during connect.

## Metadata Catalog

LeumitDB does not treat input SQL names as explorer nodes.

LeumitDB does not create copies of imported objects inside named metadata sets.

LeumitDB does not display IX/index objects as explorer nodes.

LeumitDB does not manually edit refreshed IBM i metadata facts such as columns, key tuples, source object type, or object identity.

Manual authoring on L0 is limited to relationships.

## Virtual Database Runtime

LeumitDB does not publish authoring drafts through Avatica.

LeumitDB does not embed IBM i username/password in compiled models.

LeumitDB does not bind individual SQL objects to IBM i connection profiles.

LeumitDB does not use the frontend active runtime connection for Avatica query routing. Avatica uses the profile name in the JDBC URL.

## UI

LeumitDB does not put settings, status, blocking issues, or connection lists inside the virtual database authoring tree.

Status appears in editor or panel surfaces.

Settings use shell overlay.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-001`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-06 — Validation model and SHACL applicability | satisfied | See `IR-06` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-06 validation model and SHACL applicability

| Validation layer | Applicability and evidence requirement |
|---|---|
| Client-side validation | applies for forms and filters; required fields and local consistency checks block submit. |
| Backend DTO/schema validation | applies for every REST/command payload before service execution. |
| Product-rule validation | applies for permissions, ownership, lifecycle, and state-transition rules. |
| Security/permission validation | applies for session identity and admin/owner visibility rules. |
| Persistence/database constraints | applies when saved records are created, updated, or deleted. |
| SHACL/Jena validation | N/A: no SHACL because this slice is not semantic graph or VDB validation. |
| Contract-pack validation | applies when this note consumes JSON schema, OpenAPI, command YAML, target-file declarations, or examples. |
| Generated-client validation | applies when generated DTO/API clients are used; otherwise N/A with handwritten adapter review. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-001-001: Non-Goals has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-001-002: Missing items `IR-06, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-001-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-001-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/01-product/non-goals.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/01-product/non-goals.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/01-product/non-goals.md` plus row `IRT-001` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-001`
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
| GF-IRT-001-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
