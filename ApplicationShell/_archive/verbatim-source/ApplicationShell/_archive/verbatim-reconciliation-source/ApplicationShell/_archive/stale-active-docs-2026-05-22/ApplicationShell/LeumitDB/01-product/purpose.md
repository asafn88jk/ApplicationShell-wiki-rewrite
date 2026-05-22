---
id: leumitdb-purpose
status: draft
kind: product
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Purpose

LeumitDB is an authoring and serving application for virtual databases over IBM i.

It lets a user:

1. define IBM i connection profiles;
2. connect one profile for metadata work;
3. import SQL-visible IBM i metadata into a global metadata pool;
4. organize imported objects into named metadata sets;
5. author virtual databases from imported metadata;
6. validate, compile, and publish virtual databases;
7. expose published virtual databases through Avatica JDBC.

LeumitDB has two surfaces:

```text
authoring and management frontend
Avatica JDBC endpoint
```

The frontend is for building and managing virtual databases.

The Avatica endpoint is for SQL clients that query published virtual databases.

## Runtime Shape

LeumitDB separates authoring data from served runtime data.

```text
saved authoring data
  -> compile immutable virtual database artifact
  -> publish active artifact pointer
  -> build or reuse Calcite runtime
  -> expose through Avatica
```

Drafts are never exposed through Avatica.

Publishing a new artifact does not mutate active JDBC sessions. New sessions use the newly published artifact. Existing sessions keep the artifact they opened with until they close or time out.

Compiled artifacts never store IBM i passwords. Avatica login uses LeumitDB username/password. IBM i access uses the selected per-user connection profile.

## Product Shape

LeumitDB is a product built on SemanticShell.

SemanticShell supplies:

- shell frame;
- activity layout;
- editor hosts;
- command runtime;
- backend validation pattern;
- handoff review pattern;
- manual save/restore pattern.

LeumitDB supplies:

- product activities;
- product node classes;
- IBM i connection profile model;
- metadata catalog model;
- virtual database model;
- Calcite schema generation;
- function pack model and backend compiler integration;
- embedded Avatica server;
- Jena-backed product validation.

## Main Activities

```text
Connections
Metadata Catalog
Virtual Databases
Function Packs
Management
```

Connections manages IBM i profiles and the current user's active runtime connection.

Metadata Catalog imports and refreshes IBM i metadata using the active runtime connection.

Virtual Databases authors, validates, compiles, and publishes database surfaces.

Function Packs lets admins author, compile, and publish Java functions usable by VDB SQL.

Management handles Avatica server status, JDBC URL examples, and manual saved states.

## Product Boundary

LeumitDB is not the generic shell.

LeumitDB is not the future independent VirtualDB product.

LeumitDB is a concrete product that uses SemanticShell and exposes published virtual databases through Calcite/Avatica.

Implementation-pack reconciliation: [[ApplicationShell/LeumitDB/09-decisions/jetv3-vdb-calcite-pack-reconciliation-2026-05-19]].

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-003`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-003-001: Purpose has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-003-002: Missing items `IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-003-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-003-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/01-product/purpose.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/01-product/purpose.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/01-product/purpose.md` plus row `IRT-003` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-003`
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
| GF-IRT-003-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
