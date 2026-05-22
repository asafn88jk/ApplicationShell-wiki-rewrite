# IBM i DTO Contract Pass Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Define implementation-ready IBM i Calcite virtual database DTO contracts without leaving contract-kernel, metadata, type, naming, text, snapshot, diagnostics, or validation decisions to implementation time.

**Architecture:** This pass is correction-first. It creates the minimal contract dialect used by the first real contracts, records the IBM i DTO decisions as binding spec resources, then creates package DTO contracts. Package contracts must not invent schema keywords or runtime semantics that the contract kernel has not defined. Domain contracts must separate connection profiles, import scopes, SQL-visible L0 import results, authored working state, compiled snapshots, active snapshot refs, diagnostics, health, operations, and validation issues.

**Tech Stack:** JSONC authored contracts, contract-kernel dialect specs, JSON Schema-compatible validation subset where explicitly declared, QSYS2/JDBC SQL-visible metadata, Calcite/Avatica virtual database model.

---

## Correction Summary

The previous plan is not executable as written. It assumed `contracts/schemas/*.schema.json` existed, used an undeclared `forbiddenProperties` keyword, collapsed source scope into connection profile, used native IBM i record metadata as public L0, and made bidi conversion templates depend on CCSID casts without resolving the record-level cast rule.

This replacement plan fixes those problems before any package DTO file is written.

## File Structure

- Create: `ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect.md`
  - Binding dialect for authored model contracts. Defines allowed JSONC structure and project-specific validation terms.
- Modify: `ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec.md`
  - Link the model contract dialect resource.
- Modify: `ApplicationShell/SemanticShell/04-contracts/contract-kernel/tests.md`
  - Add tests for dialect keywords used by package DTOs.
- Create: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md`
  - Binding DTO family split and ownership boundaries.
- Create: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract.md`
  - Exact required fields for SQL-visible L0 column type facts and Calcite row-type construction.
- Create: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/text-expression-contract.md`
  - Exact text expression DTO rules, including trim, record-level CCSID cast, and per-field bidi conversion.
- Modify: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec.md`
  - Link new DTO resources and remove future-tense DTO wording.
- Modify: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/tests.md`
  - Add tests covering the corrected DTO boundaries.
- Create after the above resources exist: `contracts/packages/ibmi-calcite-virtual-db/package.contract.jsonc`
- Create after the above resources exist: `contracts/packages/ibmi-calcite-virtual-db/models/*.model.jsonc`
- Create after the above resources exist: `contracts/packages/ibmi-calcite-virtual-db/examples/*.jsonc`

## Task 1: Define Model Contract Dialect

**Files:**
- Create: `ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect.md`
- Modify: `ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec.md`
- Modify: `ApplicationShell/SemanticShell/04-contracts/contract-kernel/tests.md`

- [x] **Step 1: Create the dialect resource**

Create `ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect.md` with this content:

```markdown
---
id: platform.contract-kernel.resource.model-contract-dialect
kind: spec-resource
status: draft
parent: platform.contract-kernel
---

# Model Contract Dialect

Authored model contracts are JSONC files under `contracts/**`. They use a constrained JSON Schema-compatible `shape` object plus AppShell contract metadata.

## Required Top-Level Fields

Every model contract requires:

- `id`: stable contract id
- `kind`: `modelContract`
- `status`: `draft`, `active`, or `retired`
- `modelKind`: `object`, `enum`, or `union`
- `identity`: object containing the stable identity field when `modelKind` is `object`
- `shape`: validation shape
- `sourceSpecs`: spec resource paths that authorize the DTO

## Allowed Shape Keywords

The v1 dialect allows these JSON Schema-compatible keywords:

- `type`
- `additionalProperties`
- `required`
- `properties`
- `$defs`
- `$ref`
- `items`
- `enum`
- `const`
- `pattern`
- `format`
- `minLength`
- `minimum`
- `minItems`

## AppShell Validation Extensions

The v1 dialect adds these project-specific keywords:

- `forbiddenProperties`: list of property names rejected anywhere they appear in an object instance unless the containing shape explicitly declares them in `properties`
- `requiresWhen`: conditional requirement list expressed as `{ "field": "...", "equals": ..., "required": [...] }`
- `uniqueBy`: array item uniqueness rule expressed as a list of field paths
- `noNameCollisionWithin`: array-level uniqueness rule for schema/object namespaces

These extensions must be implemented by the contract validator before a contract using them is considered executable.

## Non-Goals

Model contracts do not declare Java classes, React components, SQL execution behavior, or command handlers.
```

- [x] **Step 2: Link the dialect from the contract kernel spec**

Add this paragraph under `## Contract Format` in `ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec.md`:

```markdown
Model contracts use the dialect defined in [[ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect|Model Contract Dialect]]. Package contracts must not use validation keywords outside that dialect.
```

- [x] **Step 3: Add dialect tests**

Append these lines to `ApplicationShell/SemanticShell/04-contracts/contract-kernel/tests.md`:

```markdown
- TEST-contract-model-dialect-allowed-keywords: Model contracts using only the declared dialect keywords normalize successfully.
- TEST-contract-model-dialect-unknown-keyword: Model contracts using undeclared validation keywords fail with a diagnostic naming the unknown keyword.
- TEST-contract-forbidden-properties-extension: `forbiddenProperties` rejects forbidden instance fields unless the containing shape explicitly declares the field.
- TEST-contract-namespace-collision-extension: `noNameCollisionWithin` rejects duplicate SQL-visible names in the same declared namespace.
```

- [x] **Step 4: Verify**

Run:

```bash
rg -n "Model Contract Dialect|forbiddenProperties|noNameCollisionWithin|TEST-contract-model-dialect" ApplicationShell/SemanticShell/04-contracts/contract-kernel
git diff --check
```

Expected: dialect references appear in spec/tests/resource; whitespace check has no output.

- [x] **Step 5: Commit**

```bash
git add ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect.md ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec.md ApplicationShell/SemanticShell/04-contracts/contract-kernel/tests.md
git commit -m "docs(specs): define model contract dialect"
```

## Task 2: Define IBM i DTO Boundaries

**Files:**
- Create: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md`
- Modify: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec.md`

- [x] **Step 1: Create the DTO boundaries resource**

Create `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md` with this content:

```markdown
---
id: package.ibmi-calcite-virtual-db.resource.dto-boundaries
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
dependsOn:
  - platform.contract-kernel.resource.model-contract-dialect
  - package.ibmi-calcite-virtual-db.resource.jtopen-source-context
  - package.ibmi-calcite-virtual-db.resource.calcite-virtual-db-model
---

# DTO Boundaries

The IBM i Calcite virtual database package uses separate DTO families. Implementers must not merge these families to reduce file count.

## DTO Families

| Family | Owns | Does not own |
|---|---|---|
| `ConnectionProfile` | user-facing host, identity reference, credential mode, TLS flag, default schema used in the JDBC URL path | username/password values, JDBC naming mode, library list, prompt, access, translate binary, pool settings, timeout settings, CCSID, bidi settings |
| `ImportScope` | explicit metadata import whitelist | credentials, default schema, runtime JDBC policy, virtual database schema namespace |
| `JdbcRuntimePolicy` | backend-owned prompt/access/translate-binary/secure URL assembly facts using the profile default schema | user-editable connection profile fields |
| `L0ImportResult` | immutable SQL-visible L0 import result from QSYS2/JDBC metadata | raw samples, decoded samples, sample-derived conclusions, authored semantic names, PF/LF/IX public object DTOs |
| `AuthoredVirtualDatabase` | editable semantic schemas, generated object mappings, saved SQL views, relationship overlays, active snapshot ref | runtime health, connection profile tree, jobs, diagnostics |
| `VirtualDatabaseSnapshot` | immutable compiled Calcite/Avatica SQL surface | working-state mutations, import jobs, diagnostics tree |
| `ActiveSnapshotRef` | explicit pointer from virtual database id to active compiled snapshot id | lifecycle workflow |
| `DiagnosticFact` | exact bounded diagnostic identity for panels and exports | primary UI stack traces |
| `OperationProgress` | metadata import, validation, compile, and preview progress | object navigation hierarchy |
| `HealthFact` | sidecar, Avatica, Calcite schema load, connection check health | virtual database tree nodes |
| `ValidationIssue` | deterministic contract/domain validation failures | implementation exceptions as UI content |

## Source Scope Rule

Connection profile and import scope are separate DTOs. The profile stores how to reach an IBM i host, including the default schema used in `jdbc:as400://system-name/default-schema`. The import scope stores what to import from that host.

`ImportScope` requires:

- `importScopeId`
- `connectionProfileId`
- `includeLibraries`
- `includeFiles`

`includeLibraries` and `includeFiles` are whitelists. Broad catalog import is forbidden in v1.

## Snapshot Rule

There are no multi-stage lifecycle states.

Working state changes through explicit commands. A compiled `VirtualDatabaseSnapshot` is created only by an explicit compile command. `ActiveSnapshotRef` changes only by an explicit activate snapshot command.

## Runtime State Rule

Runtime state does not appear under the `Virtual Databases` tree. Diagnostics, operations, jobs, sidecar health, Avatica health, and connection profile status are panel/status data.
```

- [x] **Step 2: Link DTO boundaries from package spec**

Add this paragraph under `## Contract Shape` or the nearest existing contract section in `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec.md`:

```markdown
DTO family boundaries are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries|DTO Boundaries]]. Implementation-ready contracts must preserve those boundaries and must not merge connection, import scope, working state, compiled snapshot, runtime health, diagnostics, operations, or validation issue DTOs.
```

- [x] **Step 3: Verify**

Run:

```bash
rg -n "DTO Boundaries|ImportScope|ActiveSnapshotRef|Runtime State Rule" ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db
git diff --check
```

Expected: DTO boundaries are linked and there is no whitespace output.

- [x] **Step 4: Commit**

```bash
git add ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec.md
git commit -m "docs(specs): define ibmi dto boundaries"
```

## Task 3: Define L0 SQL-Visible Type Contract

**Files:**
- Create: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract.md`
- Modify: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec.md`

- [x] **Step 1: Create the SQL-visible type contract resource**

Create `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract.md` with this content:

```markdown
---
id: package.ibmi-calcite-virtual-db.resource.l0-sql-visible-type-contract
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
dependsOn:
  - package.ibmi-calcite-virtual-db.resource.dto-boundaries
  - package.ibmi-calcite-virtual-db.resource.calcite-virtual-db-model
---

# L0 SQL-Visible Type Contract

Public L0 column DTOs use SQL-visible type metadata as the Calcite-facing import model. They do not expose DDS type codes, JT400 native type descriptors, PF/LF/IX object labels, or QDBRTVFD receiver-format fields as public schema fields.

## L0 Column Facts

Every `L0Column` requires:

- `name`
- `ordinal`
- `nullable`
- `sourceSqlTypeName`
- `jdbcType`
- `calciteTypeName`

Optional `L0Column` facts:

- `length`
- `precision`
- `scale`
- `largeObject`
- `generated`
- `identity`

## Type Mapping Rule

`sourceSqlTypeName` preserves the Db2 for i SQL-visible type. `jdbcType` preserves the JDBC metadata type code. `calciteTypeName` is the selected Calcite row-type name used to build `RelDataType`.

If Calcite needs a practical type for a DB2-native type such as `CLOB`, `BLOB`, `DBCLOB`, `XML`, `DECFLOAT`, `BOOLEAN`, or `ROWID`, the DTO still preserves the original `sourceSqlTypeName`.

## Derivation Rule

Type derivation starts from QSYS2/JDBC SQL-visible column metadata. DDS-to-SQL mappings are importer-internal context only. If type derivation fails, validation emits `ValidationIssue`; implementation must not guess.
```

- [x] **Step 2: Link SQL-visible type contract from package spec**

Add this paragraph in the package spec contract section:

```markdown
L0 column type DTO requirements are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract|L0 SQL-Visible Type Contract]]. Public L0 columns must preserve SQL-visible type facts before Calcite row-type construction.
```

- [x] **Step 3: Verify**

Run:

```bash
rg -n "L0 SQL-Visible Type Contract|sourceSqlTypeName|jdbcType|calciteTypeName|ValidationIssue" ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db
git diff --check
```

Expected: SQL-visible type contract is linked and no whitespace output appears.

- [x] **Step 4: Commit**

```bash
git add ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract.md ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec.md
git commit -m "docs(specs): define l0 sql-visible type rules"
```

## Task 4: Define Text Expression Contract

**Files:**
- Create: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/text-expression-contract.md`
- Modify: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/calcite-virtual-db-model.md`

- [x] **Step 1: Create the text expression contract resource**

Create `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/text-expression-contract.md` with this content:

```markdown
---
id: package.ibmi-calcite-virtual-db.resource.text-expression-contract
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
dependsOn:
  - module.ibmi-calcite-workbench.resource.encoding-and-naming-policy
---

# Text Expression Contract

Text expression DTOs encode authored L1 expression policy. They do not describe metadata fetch behavior.

## Record Mapping Policy

`RecordMapping.textPolicy` requires:

- `trim: true`
- `ccsidCastEnabled: boolean`

When `ccsidCastEnabled` is `false`, generated text mappings use:

```sql
TRIM(source_field)
```

When `ccsidCastEnabled` is `true`, generated text mappings use:

```sql
TRIM(CAST(source_field AS VARCHAR(n) CCSID 424))
```

`n` is the source text column size from `L0Column.length`.

## Field Bidi Policy

`FieldMapping.bidiPolicy` is optional. Absence means no bidi conversion.

When present, it requires:

- `enabled: true`
- `sourceBidiStringType`
- `targetBidiStringType`

When a field bidi policy is created, the command applies these defaults before persistence:

- `sourceBidiStringType: ST6`
- `targetBidiStringType: ST6`

The source default reflects the practical driver assumption for source string type. The target default is only applied when the user explicitly enables bidi conversion for that field. Persisted field bidi policies always store concrete source and target string types.

## Bidi And CCSID Cast Interaction

Bidi conversion and CCSID casts are independent expression concerns. Per-field bidi conversion does not require `RecordMapping.textPolicy.ccsidCastEnabled: true`.

When `ccsidCastEnabled` is `false`, generated bidi mapping uses:

```sql
IBMI_BIDI_CONVERT(
  TRIM(source_field),
  sourceBidiStringType,
  targetBidiStringType
)
```

When `ccsidCastEnabled` is `true`, generated bidi mapping uses:

```sql
IBMI_BIDI_CONVERT(
  TRIM(CAST(source_field AS VARCHAR(n) CCSID 424)),
  sourceBidiStringType,
  targetBidiStringType
)
```

## Persistence Rule

Text expression DTOs must not store:

- raw sampled values
- decoded sampled values
- sample-derived conclusions
- metadata-fetch bidi settings
```

- [x] **Step 2: Replace inline text rule with link**

In `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/calcite-virtual-db-model.md`, keep the short text expression overview, then link to the new resource:

```markdown
Detailed DTO requirements for trim, record-level CCSID cast, and per-field bidi conversion are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/text-expression-contract|Text Expression Contract]].
```

- [x] **Step 3: Verify**

Run:

```bash
rg -n "ccsidCastEnabled|Text Expression Contract|TRIM\\(source_field\\)|IBMI_BIDI_CONVERT" ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db
git diff --check
```

Expected: the cast/bidi interaction is explicit and no whitespace output appears.

- [x] **Step 4: Commit**

```bash
git add ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/text-expression-contract.md ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/calcite-virtual-db-model.md
git commit -m "docs(specs): define ibmi text expression dto rules"
```

## Task 5: Create Package Contract Manifest After Dialect Exists

**Files:**
- Create: `contracts/packages/ibmi-calcite-virtual-db/package.contract.jsonc`

- [x] **Step 1: Create the package contract manifest**

Use only dialect-backed fields:

```jsonc
{
  "id": "package.ibmi-calcite-virtual-db",
  "kind": "packageContract",
  "status": "draft",
  "version": "0.1.0",
  "owns": [
    "contracts/packages/ibmi-calcite-virtual-db/**"
  ],
  "models": [
    "models/connection-profile.model.jsonc",
    "models/import-scope.model.jsonc",
    "models/jdbc-runtime-policy.model.jsonc",
    "models/l0-import-result.model.jsonc",
    "models/authored-virtual-database.model.jsonc",
    "models/virtual-database-snapshot.model.jsonc",
    "models/active-snapshot-ref.model.jsonc",
    "models/diagnostic-fact.model.jsonc",
    "models/operation-progress.model.jsonc",
    "models/health-fact.model.jsonc",
    "models/validation-issue.model.jsonc"
  ],
  "sourceSpecs": [
    "ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect.md",
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md",
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract.md",
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/text-expression-contract.md"
  ]
}
```

- [x] **Step 2: Verify the manifest has no undeclared `$schema` path**

Run:

```bash
rg -n "\\$schema|models/import-scope|models/operation-progress|models/validation-issue" contracts/packages/ibmi-calcite-virtual-db/package.contract.jsonc
```

Expected: no `$schema` match; model path matches exist.

- [x] **Step 3: Commit**

```bash
git add contracts/packages/ibmi-calcite-virtual-db/package.contract.jsonc
git commit -m "docs(contracts): add ibmi vdb contract manifest"
```

## Task 6: Create Boundary DTO Contracts

**Files:**
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/connection-profile.model.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/import-scope.model.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/jdbc-runtime-policy.model.jsonc`

- [x] **Step 1: Define `ConnectionProfile`**

The contract must include only user-facing profile fields:

```jsonc
{
  "id": "model.ibmi.connection-profile",
  "kind": "modelContract",
  "status": "draft",
  "modelKind": "object",
  "identity": { "field": "connectionProfileId" },
  "sourceSpecs": [
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md",
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/jtopen-source-context.md"
  ],
  "shape": {
    "type": "object",
    "additionalProperties": false,
    "required": ["connectionProfileId", "displayName", "host", "identityRef", "credentialMode", "tlsEnabled", "defaultSchema"],
    "properties": {
      "connectionProfileId": { "type": "string", "pattern": "^conn_[a-z0-9_]+$" },
      "displayName": { "type": "string", "minLength": 1 },
      "host": { "type": "string", "minLength": 1 },
      "identityRef": { "type": "string", "minLength": 1 },
      "credentialMode": { "type": "string", "enum": ["password", "profileToken", "kerberos"] },
      "tlsEnabled": { "type": "boolean" },
      "defaultSchema": { "type": "string", "pattern": "^[A-Z0-9_#$@]+$" }
    },
    "forbiddenProperties": ["username", "password", "jdbcNamingMode", "libraryList", "currentLibrary", "prompt", "access", "readOnly", "translateBinary", "poolSettings", "timeoutSettings", "ccsid", "bidiStringType", "sourceBidiStringType", "targetBidiStringType"]
  }
}
```

- [x] **Step 2: Define `ImportScope`**

The contract must keep whitelist import outside the connection profile:

```jsonc
{
  "id": "model.ibmi.import-scope",
  "kind": "modelContract",
  "status": "draft",
  "modelKind": "object",
  "identity": { "field": "importScopeId" },
  "sourceSpecs": [
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md"
  ],
  "shape": {
    "type": "object",
    "additionalProperties": false,
    "required": ["importScopeId", "connectionProfileId", "includeLibraries", "includeFiles"],
    "properties": {
      "importScopeId": { "type": "string", "pattern": "^scope_[a-z0-9_]+$" },
      "connectionProfileId": { "type": "string", "pattern": "^conn_[a-z0-9_]+$" },
      "includeLibraries": {
        "type": "array",
        "minItems": 1,
        "items": { "type": "string", "pattern": "^[A-Z0-9_#$@]+$" }
      },
      "includeFiles": {
        "type": "array",
        "minItems": 1,
        "items": {
          "type": "object",
          "additionalProperties": false,
          "required": ["libraryName", "fileName"],
          "properties": {
            "libraryName": { "type": "string", "pattern": "^[A-Z0-9_#$@]+$" },
            "fileName": { "type": "string", "pattern": "^[A-Z0-9_#$@]+$" }
          }
        }
      }
    }
  }
}
```

- [x] **Step 3: Define `JdbcRuntimePolicy`**

The contract must be backend-owned and not user-facing:

```jsonc
{
  "id": "model.ibmi.jdbc-runtime-policy",
  "kind": "modelContract",
  "status": "draft",
  "modelKind": "object",
  "identity": { "field": "jdbcRuntimePolicyId" },
  "sourceSpecs": [
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries.md",
    "ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/jtopen-source-context.md"
  ],
  "assembly": {
    "defaultSchemaSource": "ConnectionProfile.defaultSchema",
    "jdbcUrlTemplate": "jdbc:as400://{host}/{defaultSchema}"
  },
  "shape": {
    "type": "object",
    "additionalProperties": false,
    "required": ["jdbcRuntimePolicyId", "connectionProfileId", "prompt", "access", "translateBinary", "secure"],
    "properties": {
      "jdbcRuntimePolicyId": { "type": "string", "pattern": "^jdbc_[a-z0-9_]+$" },
      "connectionProfileId": { "type": "string", "pattern": "^conn_[a-z0-9_]+$" },
      "prompt": { "type": "boolean", "const": false },
      "access": { "type": "string", "const": "read only" },
      "translateBinary": { "type": "boolean", "const": false },
      "secure": { "type": "boolean" },
      "databaseName": { "type": "string" }
    }
  }
}
```

- [x] **Step 4: Verify boundary separation**

Run:

```bash
rg -n "defaultSchema|prompt|translateBinary|libraryList|jdbcNamingMode" contracts/packages/ibmi-calcite-virtual-db/models/connection-profile.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/import-scope.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/jdbc-runtime-policy.model.jsonc
git diff --check
```

Expected: `defaultSchema` appears in connection profile properties and runtime policy assembly, not in import scope. `prompt` and `translateBinary` appear in runtime policy and connection forbidden list, not in user profile properties.

- [x] **Step 5: Commit**

```bash
git add contracts/packages/ibmi-calcite-virtual-db/models/connection-profile.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/import-scope.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/jdbc-runtime-policy.model.jsonc
git commit -m "docs(contracts): define ibmi connection boundary dtos"
```

## Task 7: Create SQL-Visible L0 DTO Contract

**Files:**
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/l0-import-result.model.jsonc`

- [x] **Step 1: Define `L0ImportResult`**

The contract must include `L0ImportRequest`, `L0QualifiedName`, `L0ImportResult`, `L0Relation`, `L0Column`, `L0AccessPath`, `L0AccessPathKey`, `L0RelationDependency`, `L0Constraint`, and `L0Diagnostic` in `$defs`.

Required rules:

- `L0Relation.kind` enum is `BASE`, `DERIVED`.
- `L0Column` uses `sourceSqlTypeName`, `jdbcType`, `calciteTypeName`, `length`, `precision`, `scale`, `nullable`, and `largeObject`.
- `L0AccessPath` is attached to `baseRelationId`; it is not selectable.
- `L0AccessPath.keyTuple` is ordered and `usablePrefixes` preserves tuple prefix semantics.
- `L0Constraint.kind` enum is `PRIMARY_KEY`, `UNIQUE`, `FOREIGN_KEY`, `CHECK`.
- `L0Constraint` represents formal SQL/Db2 constraints only.
- PF/LF/IX labels, DDS type codes, JT400 native type descriptors, and QDBRTVFD receiver-format fields are not public DTO fields.
- `shape.forbiddenProperties` includes `rawSamples`, `sampleValues`, `decodedSampleValues`, `sampleDerivedConclusions`.

- [x] **Step 2: Verify L0 DTO rules**

Run:

```bash
rg -n "L0Relation|L0Column|L0AccessPath|L0Constraint|sourceSqlTypeName|jdbcType|calciteTypeName|usablePrefixes|decodedSampleValues|sampleDerivedConclusions" contracts/packages/ibmi-calcite-virtual-db/models/l0-import-result.model.jsonc
git diff --check
```

Expected: SQL-visible relation/column/access-path/constraint fields and sample forbiddance are present.

- [x] **Step 3: Commit**

```bash
git add contracts/packages/ibmi-calcite-virtual-db/models/l0-import-result.model.jsonc
git commit -m "docs(contracts): define sql-visible l0 dto"
```

## Task 8: Create Working State And Snapshot DTO Contracts

**Files:**
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/authored-virtual-database.model.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/virtual-database-snapshot.model.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/active-snapshot-ref.model.jsonc`

- [x] **Step 1: Define authored working state**

`AuthoredVirtualDatabase` must include:

- virtual database id and display name
- semantic schemas
- generated semantic object mappings
- saved SQL views as SQL-visible objects
- relationship overlays
- record mappings with `textPolicy.trim: true` and `ccsidCastEnabled`
- field mappings with optional `bidiPolicy`
- `activeSnapshotRefId` as an optional pointer, not lifecycle state

Use `noNameCollisionWithin` to reject duplicate object names within a semantic schema.

- [x] **Step 2: Define compiled snapshot**

`VirtualDatabaseSnapshot` must include:

- snapshot id
- virtual database id
- compiled timestamp
- metadata snapshot ids
- semantic schemas
- SQL-visible objects
- columns with SQL and Calcite types
- source refs back to metadata snapshot facts
- generated SQL definitions

It must not contain working-state command queues, diagnostics, operations, or health state.

- [x] **Step 3: Define active snapshot ref**

`ActiveSnapshotRef` must include:

- active snapshot ref id
- virtual database id
- virtual database snapshot id
- activated at timestamp

It must include only the active snapshot pointer fields listed above.

- [x] **Step 4: Verify working/snapshot separation**

Run:

```bash
rg -n "AuthoredVirtualDatabase|VirtualDatabaseSnapshot|ActiveSnapshotRef|noNameCollisionWithin|ccsidCastEnabled|bidiPolicy" contracts/packages/ibmi-calcite-virtual-db/models
git diff --check
```

Expected: authored and compiled DTOs are separate; lifecycle terms are absent except in forbidden/negative wording if used by tests.

- [x] **Step 5: Commit**

```bash
git add contracts/packages/ibmi-calcite-virtual-db/models/authored-virtual-database.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/virtual-database-snapshot.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/active-snapshot-ref.model.jsonc
git commit -m "docs(contracts): define ibmi virtual database dtos"
```

## Task 9: Create Runtime State DTO Contracts

**Files:**
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/diagnostic-fact.model.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/operation-progress.model.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/health-fact.model.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/models/validation-issue.model.jsonc`

- [x] **Step 1: Define diagnostics**

`DiagnosticFact` must preserve:

- source: `jt400`, `jdbc`, `qsys2`, `calcite`, `avatica`, `sidecar`
- severity
- stable code
- exception class
- SQL state
- vendor code
- IBM i object target
- retryable flag
- concise message
- bounded technical detail

`stackTrace` is forbidden in primary UI DTOs.

- [x] **Step 2: Define operation progress**

`OperationProgress` must cover metadata import, validation, compile, preview, and health check operations. Metadata import phases are:

```text
connect
queryCatalog
fetchMembers
fetchRecordFormats
fetchFields
importSqlVisibleColumns
buildSnapshot
validateSnapshot
```

- [x] **Step 3: Define health facts**

`HealthFact` must cover sidecar state, Avatica endpoint availability, Calcite schema load state, last metadata snapshot id, active package id, and last validation result.

- [x] **Step 4: Define validation issues**

`ValidationIssue` must support deterministic issue codes including:

- `ibmi.connection.forbidden_profile_field`
- `ibmi.import_scope.empty_whitelist`
- `ibmi.metadata.persisted_sample_forbidden`
- `ibmi.schema.name_collision`
- `ibmi.schema.invalid_identifier`
- `ibmi.type.derivation_failed`

- [x] **Step 5: Verify runtime DTOs**

Run:

```bash
rg -n "importSqlVisibleColumns|stackTrace|sidecar|avatica|calcite|ValidationIssue" contracts/packages/ibmi-calcite-virtual-db/models
git diff --check
```

Expected: runtime state DTOs cover progress/health/diagnostics/validation without adding these nodes to the virtual database tree.

- [x] **Step 6: Commit**

```bash
git add contracts/packages/ibmi-calcite-virtual-db/models/diagnostic-fact.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/operation-progress.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/health-fact.model.jsonc contracts/packages/ibmi-calcite-virtual-db/models/validation-issue.model.jsonc
git commit -m "docs(contracts): define ibmi runtime state dtos"
```

## Task 10: Create Examples And Spec Tests

**Files:**
- Create: `contracts/packages/ibmi-calcite-virtual-db/examples/minimal-l0-import-result.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/examples/minimal-authored-virtual-database.jsonc`
- Create: `contracts/packages/ibmi-calcite-virtual-db/examples/minimal-virtual-database-snapshot.jsonc`
- Modify: `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/tests.md`

- [x] **Step 1: Add examples**

Examples must demonstrate:

- SQL-visible names with IBM i-legal special characters such as `#` and `@`
- L0 relations, columns, access paths, dependencies, constraints, and diagnostics
- access-path tuple prefixes
- no persisted samples
- connection profile separate from import scope
- saved SQL view in the same semantic schema namespace as generated objects
- explicit snapshot compile result
- active snapshot ref separate from compiled snapshot
- text mapping with `TRIM(source_field)`
- record-level cast example with `TRIM(CAST(source_field AS VARCHAR(n) CCSID 424))`
- per-field bidi example without record-level CCSID cast
- combined example with per-field bidi conversion and record-level `ccsidCastEnabled: true`

- [x] **Step 2: Add package tests**

Append these tests to `ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/tests.md`:

```markdown
- TEST-ibmi-contract-dialect-backed: IBM i package contracts use only validation keywords declared by the model contract dialect.
- TEST-ibmi-connection-import-scope-separated: Connection profile DTO owns the JDBC URL default schema; import scope DTO owns only import whitelists.
- TEST-ibmi-runtime-policy-not-user-profile: Prompt, read-only access, translate binary, secure flag, and database name live in runtime policy, not user-facing profile fields.
- TEST-ibmi-sql-visible-l0-dto: L0 import result DTO represents relations, columns, access paths, dependencies, formal SQL/Db2 constraints, and diagnostics.
- TEST-ibmi-l0-no-samples: L0 import result DTO rejects raw samples, decoded samples, sampled values, and sample-derived conclusions.
- TEST-ibmi-l0-column-type-facts: L0 column DTO validation requires source SQL type name, JDBC type code, Calcite type name, ordinal, and nullability.
- TEST-ibmi-text-bidi-independent-from-cast: Bidi field mapping is valid with or without owning record-level `ccsidCastEnabled: true`.
- TEST-ibmi-working-vs-compiled-snapshot: Authored working state, compiled snapshot, and active snapshot ref are separate DTOs.
- TEST-ibmi-visible-schema-namespace: Generated semantic views and saved SQL views share one schema namespace and duplicate names are rejected.
- TEST-ibmi-runtime-state-outside-vdb-tree: Diagnostics, operation progress, health facts, and validation issues do not appear as `Virtual Databases` tree nodes.
```

- [x] **Step 3: Verify examples and tests**

Run:

```bash
rg -n "CUST#|CUST@|L0Relation|L0AccessPath|sourceSqlTypeName|ccsidCastEnabled|IBMI_BIDI_CONVERT|TEST-ibmi-contract-dialect-backed|TEST-ibmi-runtime-state-outside-vdb-tree" contracts/packages/ibmi-calcite-virtual-db ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/tests.md
rg -n "rawSample|decodedSample|sampleDerivedConclusions" contracts/packages/ibmi-calcite-virtual-db/examples
git diff --check
```

Expected: examples cover SQL-visible L0/name/text cases; no sample or lifecycle terms appear in examples; whitespace check has no output.

- [x] **Step 4: Commit**

```bash
git add contracts/packages/ibmi-calcite-virtual-db/examples ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/tests.md
git commit -m "docs(contracts): add ibmi dto examples and tests"
```

## Final Verification

- [ ] **Step 1: Check worktree**

Run:

```bash
git status --short
```

Expected: no output.

- [ ] **Step 2: Check plan and contracts for policy evidence**

Run:

```bash
rg -n "ActiveSnapshotRef|forbiddenProperties|ccsidCastEnabled|Text Expression Contract|L0Relation|L0AccessPath|sourceSqlTypeName" ApplicationShell/docs/superpowers/plans/2026-05-15-ibmi-dto-contract-pass.md ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db contracts/packages/ibmi-calcite-virtual-db
```

Expected: matches show active snapshot pointer separation, forbidden field validation, text cast policy, independent bidi/cast handling, and SQL-visible L0 coverage.

- [ ] **Step 3: Check whitespace**

Run:

```bash
git diff --check HEAD~10..HEAD
```

Expected: no output.

- [ ] **Step 4: Review commit sequence**

Run:

```bash
git log --oneline -12
```

Expected: one commit per pass, with dialect/spec resources preceding package contract files.

## Self-Review

- Spec coverage: The corrected plan covers contract dialect, package DTO boundaries, source/import separation, SQL-visible L0 relation/column/access-path metadata, text expression policy, authored working state, compiled snapshots, active snapshot refs, runtime diagnostics, operation progress, health, validation issues, examples, and tests.
- Scope control: Command payloads and compiler implementation remain outside this pass. They depend on these DTOs and should be planned after these contracts exist.
- Ambiguity check: The plan explicitly resolves the bidi/cast interaction by treating CCSID cast and bidi conversion as independent expression concerns.
- Kernel consistency: Package contracts cannot use validation keywords before the dialect resource declares them.
