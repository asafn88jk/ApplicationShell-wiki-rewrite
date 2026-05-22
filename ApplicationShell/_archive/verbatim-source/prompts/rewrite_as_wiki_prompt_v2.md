# Prompt: Transform Semantically Reconciled ApplicationShell into an Obsidian Wiki Graph

## Purpose

Transform the **semantically reconciled** `ApplicationShell` specification tree into a homogeneous, navigable, Obsidian-friendly wiki graph.

This prompt is for the **wiki rewrite phase only**.

It assumes a previous semantic reconciliation pass has already merged/rejected/restored/paraphrased content into the current `ApplicationShell` structure and preserved original source material verbatim.

If semantic reconciliation has not already happened, stop and produce a semantic reconciliation report instead of performing this wiki rewrite.

## Non-negotiable constraints

1. Preserve all prior source material verbatim in an archive directory.
2. Rewrite active documentation in normalized, paraphrased form.
3. Link every rewritten page back to source material using wikilinks.
4. Do not use `_archive` as a semantic classifier.
5. Do not infer that archive means obsolete, stale, invalid, or low value.
6. Do not resurrect cold-execution-packet methodology as governance.
7. Do not treat old file manifests, old target branches, `allowed_files`, `forbidden_files`, or old implementation paths as current authority.
8. Do not create one giant `contracts` or `specs` basket detached from the features that consume them.
9. Keep deterministic implementation guardrails as the proof layer.
10. Materialize contracts, codegen, generated artifacts, commands, UI surfaces, DTOs, backend handlers, and guardrails as graph-addressable nodes.
11. Produce reports for every rewritten, moved, generated, omitted, unresolved, or contradicted item.

## Input assumptions

The input repository contains at least:

```text
ApplicationShell/
implementations/leumitdb/
materials/
```

The current implementation truth lives under:

```text
implementations/leumitdb/
```

The rewritten wiki may link to implementation files and guardrail commands, but it must not move implementation code into `ApplicationShell`.

## Output requirement

Produce a downloadable ZIP.

Do not modify the input in place.

The output ZIP root must be:

```text
ApplicationShell-wiki-rewrite/
  ApplicationShell/
  implementations/
  materials/
  README.md
  WIKI-REWRITE-REPORT.md
```

The root `README.md` must explain:

```text
what changed
how to open in Obsidian
which indexes to inspect first
which validators to run
which reports contain unresolved issues
what not to treat as implementation truth
```

---

# Target model

The output documentation system is a graph.

```text
Feature page              = vertical comprehension hub
Contribution page         = product instance plugged into SemanticShell slot
Slot page                 = generic SemanticShell extension point
Entity page               = stable node for command, UI surface, DTO, backend handler, guardrail, test, codegen, generated artifact
Feature-local boundary    = contract material localized to the feature that consumes it
Index page                = generated view over graph nodes
Archive page              = verbatim source material
Report page               = generated audit/reconciliation/migration evidence
```

Use Obsidian wikilinks and frontmatter to make the graph navigable.

---

# Target directory structure

Create or normalize to this structure:

```text
ApplicationShell/
  doc-graph-system.md
  spec-system.md
  implementation-guardrail-authority.md

  _archive/
    verbatim-source/
      ...

  SemanticShell/
    platform/
      README.md
      contribution-model/
        README.md
        slots/
          slot.semantic-shell.workbench-contribution.md
          slot.semantic-shell.activity.md
          slot.semantic-shell.node-class.md
          slot.semantic-shell.tree-model.md
          slot.semantic-shell.editor-surface-binding.md
          slot.semantic-shell.surface-host.md
          slot.semantic-shell.command.md
          slot.semantic-shell.panel.md
          slot.semantic-shell.secondary-content.md
          slot.semantic-shell.operation-overlay.md
          slot.semantic-shell.api-adapter.md
          slot.semantic-shell.state-model.md
          slot.semantic-shell.theme.md
          slot.semantic-shell.user-management.md
          slot.semantic-shell.semantic-validation.md
      command-runtime/
      editor-surfaces/
      workbench-shell/
      operation-overlays/
      user-management/
      theme/
      guardrails/

  LeumitDB/
    README.md

    features/
      connection-profiles/
        README.md
        contracts/
          commands.md
          ui-surfaces.md
          dto-boundaries.md
          backend-boundaries.md
          validation.md
          guardrails.md
          generated-artifacts.md
      metadata-catalog/
      virtual-databases/
      function-packs/
      user-admin-bridge/
      avatica-runtime/
      l0-import/
      vdb-model/
      permissions/
      management/

    contributions/
      activities/
      node-classes/
      tree-models/
      surfaces/
      commands/
      api-adapters/
      overlays/
      validation/
      user-management/
      theme/

    domain/
      ibmi/
      calcite/
      avatica/
      vdb-model/
      metadata/
      permissions/

  entities/
    commands/
    ui/
    dto/
    backend/
    guardrails/
    tests/
    schemas/
    operations/
    decisions/
    codegen/
    generated/

  indexes/
    Feature Index.md
    Ownership Matrix.md
    Contribution Slot Index.md
    LeumitDB Contribution Matrix.md
    Feature Contribution Index.md
    Command Inventory.md
    UI Inventory.md
    UI Command Coverage.md
    UI State Ownership.md
    DTO Inventory.md
    Backend Handler Inventory.md
    Guardrail Inventory.md
    Guardrail Gap Index.md
    Test Inventory.md
    Codegen Inventory.md
    Generated Artifact Inventory.md
    State Ownership Index.md
    Implementation Drift.md
    Unresolved Decisions.md
    Open Questions.md

  reports/
    wiki-transformation-report.md
    source-material-map.md
    rewritten-page-map.md
    archive-link-report.md
    broken-wikilink-report.md
    unresolved-semantic-conflicts.md
    implementation-drift-report.md
    guardrail-gap-report.md
    ui-implication-extraction-report.md
    materials-usage-report.md
    codegen-materialization-report.md

  tools/
    generate-doc-indexes.py
    validate-doc-graph.py
    validate-contribution-pages.py
    validate-wikilinks.py
    validate-codegen-graph.py
```

---

# Page identity rules

Every active wiki page must have frontmatter.

Minimum frontmatter:

```yaml
---
id: stable.id.here
kind: feature | contribution | contribution-slot | command | ui | dto | backend | guardrail | test | domain | platform | index | report | codegen | generated-artifact | decision
owner: SemanticShell | LeumitDB | ApplicationShell
status: source-active | implementation-linked | implementation-proven | needs-review | contradicted | deprecated
proofStatus: source-only | implementation-linked | implementation-proven | contradicted-by-implementation | needs-review
sourceMaterial:
  - "[[_archive/verbatim-source/path/to/source-page]]"
---
```

Do not use the field name `provenance`. Use `sourceMaterial`.

## Status rules

Use conservative statuses.

```text
source-active              = accepted source intent, not implementation proof
implementation-linked      = current implementation path or pack exists
implementation-proven      = linked deterministic guardrail proves it
needs-review               = semantically useful but unresolved or partial
contradicted               = implementation currently contradicts the claim
deprecated                 = preserved but not active
```

`implementation-proven` requires at least one guardrail link.

---

# Stable ID conventions

Use stable IDs.

```text
feature.leumitdb.connection-profiles
feature.leumitdb.metadata-catalog
feature.leumitdb.virtual-databases
feature.leumitdb.function-packs
feature.leumitdb.user-admin-bridge
feature.leumitdb.avatica-runtime

slot.semantic-shell.activity
slot.semantic-shell.command
slot.semantic-shell.editor-surface-binding
slot.semantic-shell.surface-host
slot.semantic-shell.user-management

contrib.leumitdb.connections.activity
contrib.leumitdb.connection-profile.editor-surface
contrib.leumitdb.connection-test.command
contrib.leumitdb.connection-profiles.api-adapter

commands.ibmi.connection.test
commands.ibmi.vdb.compileSnapshot

ui.leumitdb.connection-profile.editor
ui.leumitdb.virtual-database.graph

dto.ConnectionCheckResult
backend.leumitdb.connection-test-handler
guardrail.command-handler-coverage

codegen.leumitdb.frontend-api
generated.leumitdb.frontend-contracts
```

---

# SemanticShell contribution model

SemanticShell defines slots.

LeumitDB contributes instances into those slots.

Features consume those contribution instances.

The graph must expose this chain:

```text
SemanticShell slot
  ← LeumitDB contribution
    ← LeumitDB feature
      → command / UI / DTO / backend / guardrail / codegen entities
```

## Contribution slot pages

Slot pages live under:

```text
ApplicationShell/SemanticShell/platform/contribution-model/slots/
```

Example:

```yaml
---
id: slot.semantic-shell.command
kind: contribution-slot
owner: SemanticShell
status: source-active
proofStatus: source-only
allowedContributionTypes:
  - command
requiredFields:
  - commandId
  - label
  - sourceRegion
guardrails:
  - "[[guardrail.command-handler-coverage]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

## LeumitDB contribution pages

Contribution pages live under:

```text
ApplicationShell/LeumitDB/contributions/
```

Example:

```yaml
---
id: contrib.leumitdb.connection-test.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: "[[slot.semantic-shell.command]]"
feature: "[[feature.leumitdb.connection-profiles]]"
command: "[[commands.ibmi.connection.test]]"
ui:
  - "[[ui.leumitdb.connection-profile.editor]]"
backend:
  - "[[backend.leumitdb.connection-test-handler]]"
dto:
  - "[[dto.ConnectionCheckResult]]"
guardrails:
  - "[[guardrail.command-handler-coverage]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

Contribution pages must not be merely prose. They must be graph nodes with links to slots, features, commands, UI, backend, DTOs, tests, codegen, and guardrails.

## Contribution type enum

Allowed `contributionType` values:

```text
workbench-contribution
activity
node-class
tree-model
editor-surface-binding
surface-host
command
panel
secondary-content
operation-overlay
api-adapter
state-model
theme
user-management
semantic-validation
guardrail
```

---

# Feature pages

Each feature directory has a `README.md`.

Example frontmatter:

```yaml
---
id: feature.leumitdb.connection-profiles
kind: feature
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
platform:
  - "[[slot.semantic-shell.activity]]"
  - "[[slot.semantic-shell.command]]"
contributions:
  - "[[contrib.leumitdb.connections.activity]]"
  - "[[contrib.leumitdb.connection-profile.editor-surface]]"
  - "[[contrib.leumitdb.connection-test.command]]"
commands:
  - "[[commands.ibmi.connection.test]]"
ui:
  - "[[ui.leumitdb.connection-profile.editor]]"
backend:
  - "[[backend.leumitdb.connection-test-handler]]"
guardrails:
  - "[[guardrail.command-handler-coverage]]"
codegen:
  - "[[codegen.leumitdb.frontend-api]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

Body sections:

```md
# Feature Name

## Purpose

## User flow

## Vertical slice

[[ui...]]
→ [[commands...]]
→ [[backend...]]
→ [[dto...]]

## Contributions

## State ownership

## Contracts and boundaries

## Validation and security

## Generated artifacts

## Implementation links

## Guardrails

## Source material
```

---

# Feature-local contract materialization

During wiki rewrite, materialize reconciled contract and boundary content into feature-local boundary pages.

Do not preserve the old detached `04-contracts` basket as the primary authoring model.

For each feature, create applicable pages:

```text
LeumitDB/features/<feature>/contracts/
  commands.md
  ui-surfaces.md
  dto-boundaries.md
  backend-boundaries.md
  validation.md
  guardrails.md
  generated-artifacts.md
```

Each feature-local contract page must link to relevant entity pages.

Example:

```text
LeumitDB/features/connection-profiles/contracts/commands.md
```

must link to:

```text
[[commands.ibmi.connection.test]]
[[commands.ibmi.connection.connect]]
[[commands.ibmi.connection.disconnect]]
[[guardrail.command-handler-coverage]]
```

Feature-local boundary pages are for comprehension. Entity pages are for stable graph identity.

---

# Entity pages

Entity pages are small, stable graph nodes.

Required namespaces:

```text
ApplicationShell/entities/commands/
ApplicationShell/entities/ui/
ApplicationShell/entities/dto/
ApplicationShell/entities/backend/
ApplicationShell/entities/guardrails/
ApplicationShell/entities/tests/
ApplicationShell/entities/schemas/
ApplicationShell/entities/operations/
ApplicationShell/entities/decisions/
ApplicationShell/entities/codegen/
ApplicationShell/entities/generated/
```

## Command entity page

```yaml
---
id: commands.ibmi.connection.test
kind: command
owner: LeumitDB
feature: "[[feature.leumitdb.connection-profiles]]"
triggeredBy:
  - "[[ui.leumitdb.connection-profile.editor]]"
payload:
  - "[[dto.ConnectionTestRequest]]"
result:
  - "[[dto.ConnectionCheckResult]]"
backendHandler:
  - "[[backend.leumitdb.connection-test-handler]]"
guardrails:
  - "[[guardrail.command-handler-coverage]]"
codegen:
  - "[[codegen.leumitdb.command-inventory]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

Sections:

```md
# Command ID

## Purpose
## Triggering UI
## Payload
## Backend path
## Validation
## Result
## Failure behavior
## Guardrails
## Source material
```

## UI entity page

```yaml
---
id: ui.leumitdb.connection-profile.editor
kind: ui
owner: LeumitDB
feature: "[[feature.leumitdb.connection-profiles]]"
surfaceKind: form-details
commands:
  - "[[commands.ibmi.connection.test]]"
state:
  - "[[state.connection-profile-editor-draft]]"
guardrails:
  - "[[guardrail.no-product-native-jsx-controls]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

## Guardrail entity page

```yaml
---
id: guardrail.command-handler-coverage
kind: guardrail
owner: LeumitDB
tool: contract-kernel
command: "cd implementations/leumitdb && pnpm run contracts:handler-coverage"
protects:
  - "[[commands.ibmi.connection.test]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

---

# Codegen materialization

Codegen is a first-class graph/proof concept.

Model every real or intended codegen chain as:

```text
source artifact
  → generator
  → generated artifact
  → consumer
  → freshness guardrail
```

A generated file is legitimate only when all five things exist:

```text
source artifact
generator command
generated target path
consumer link
stale-check/freshness guardrail
```

If any are missing, classify as:

```text
generated-surface intent
stale target claim
manual example
future work
needs-review
```

## Codegen entity pages

Create:

```text
ApplicationShell/entities/codegen/
```

Examples:

```text
codegen.leumitdb.frontend-api.md
codegen.leumitdb.command-inventory.md
codegen.docs.indexes.md
codegen.semantic-shell.contribution-index.md
```

Example frontmatter:

```yaml
---
id: codegen.leumitdb.frontend-api
kind: codegen
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
source:
  - "implementations/leumitdb/contracts/frontend-api/source/frontend-api.contract.ts"
generator:
  - "implementations/leumitdb/contracts/frontend-api/scripts/generate-frontend-contracts.mjs"
generatedTargets:
  - "implementations/leumitdb/frontend/src/generated/contracts/leumitdb/index.ts"
consumers:
  - "implementations/leumitdb/frontend/src/clients/leumitdb/api/auth.ts"
  - "implementations/leumitdb/frontend/src/clients/leumitdb/api/connectionProfiles.ts"
guardrails:
  - "[[guardrail.generated-contracts-fresh]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

## Generated artifact entity pages

Create:

```text
ApplicationShell/entities/generated/
```

Example:

```yaml
---
id: generated.leumitdb.frontend-contracts
kind: generated-artifact
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
generatedBy: "[[codegen.leumitdb.frontend-api]]"
path: "implementations/leumitdb/frontend/src/generated/contracts/leumitdb/index.ts"
consumedBy:
  - "implementations/leumitdb/frontend/src/clients/leumitdb/api/auth.ts"
  - "implementations/leumitdb/frontend/src/clients/leumitdb/api/connectionProfiles.ts"
guardrails:
  - "[[guardrail.generated-contracts-fresh]]"
sourceMaterial:
  - "[[_archive/verbatim-source/...]]"
---
```

## Feature-local generated artifact page

For each feature that consumes generated artifacts, create:

```text
LeumitDB/features/<feature>/contracts/generated-artifacts.md
```

Example content:

```md
# Generated Artifacts

## Consumed generated DTOs

- [[dto.ConnectionProfileView]]
- [[dto.CreateConnectionProfileRequest]]
- [[dto.UpdateConnectionProfileRequest]]
- [[dto.ConnectionCheckResult]]

## Generated source

- [[codegen.leumitdb.frontend-api]]

## Implementation consumers

- `implementations/leumitdb/frontend/src/clients/leumitdb/api/connectionProfiles.ts`

## Guardrails

- [[guardrail.generated-contracts-fresh]]
- [[guardrail.no-frontend-api-dto-shadow]]
```

## Codegen statuses

Allowed statuses for codegen pages:

```text
implementation-proven
implementation-linked
source-active
generated-intent
stale-target
needs-review
```

## Old codegen target files

During rewrite, old `codegen/target-files.md` and `targets.yaml` content must be classified as one of:

```text
current-generated-target
current-generated-surface-intent
stale-deleted-target
manual-example-not-codegen
future-codegen-proposal
needs-review
```

Old paths under:

```text
ApplicationShell/frontend/**
ApplicationShell/backend/**
ApplicationShell/tools/codegen/**
```

must not be treated as current generated target paths.

Convert them into generated-surface intent unless verified against current implementation.

## Codegen indexes

Generate:

```text
ApplicationShell/indexes/Codegen Inventory.md
ApplicationShell/indexes/Generated Artifact Inventory.md
```

## Codegen validators

Add:

```text
ApplicationShell/tools/validate-codegen-graph.py
```

Checks:

```text
every codegen page has source/generator/generatedTargets/guardrails
every generated target path has exactly one codegen owner
every implementation-proven codegen page has existing generator and freshness guardrail
no generated target points to deleted ApplicationShell/frontend or ApplicationShell/backend paths
generated doc indexes are fresh
old codegen target paths appear only as sourceMaterial or stale-target/intent notes
```

---

# Archive and source material rules

Preserve old content verbatim under:

```text
ApplicationShell/_archive/verbatim-source/
```

Archive paths must be wikilinkable.

Do not classify material as stale solely because it lives in `_archive`.

Every rewritten page that uses old content must include exact source links:

```yaml
sourceMaterial:
  - "[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]]"
```

If a source is intentionally not used, list it in:

```text
ApplicationShell/reports/source-material-map.md
```

Use neutral reasons:

```text
not used in wiki rewrite
conflicts with reconciled current structure
contains execution-packet mechanics only
superseded by current implementation guardrail
not enough current implementation evidence
```

Do not use archive location as the reason.

---

# Rewrite style

Rewrite active pages in homogeneous style.

Use:

```text
short purpose
explicit owner
vertical flow
linked contribution/entity nodes
feature-local boundary links
implementation links
guardrail links
codegen/generated artifact links
sourceMaterial links
```

Avoid:

```text
long speculative prose
cold execution packet language
packetState
allowed_files / forbidden_files
implementation-ready claims
agent handoff instructions
old implementation paths as current proof
manual inventories as source truth
giant global contract piles
```

Paraphrase old content. Do not bulk-copy old prose into active pages. The verbatim text already exists in archive and must be linked.

---

# Index generation

Generate indexes from frontmatter/entity pages, not from manually edited tables.

Required generated indexes:

```text
ApplicationShell/indexes/Feature Index.md
ApplicationShell/indexes/Ownership Matrix.md
ApplicationShell/indexes/Contribution Slot Index.md
ApplicationShell/indexes/LeumitDB Contribution Matrix.md
ApplicationShell/indexes/Feature Contribution Index.md
ApplicationShell/indexes/Command Inventory.md
ApplicationShell/indexes/UI Inventory.md
ApplicationShell/indexes/UI Command Coverage.md
ApplicationShell/indexes/UI State Ownership.md
ApplicationShell/indexes/DTO Inventory.md
ApplicationShell/indexes/Backend Handler Inventory.md
ApplicationShell/indexes/Guardrail Inventory.md
ApplicationShell/indexes/Guardrail Gap Index.md
ApplicationShell/indexes/Test Inventory.md
ApplicationShell/indexes/Codegen Inventory.md
ApplicationShell/indexes/Generated Artifact Inventory.md
ApplicationShell/indexes/State Ownership Index.md
ApplicationShell/indexes/Implementation Drift.md
ApplicationShell/indexes/Unresolved Decisions.md
ApplicationShell/indexes/Open Questions.md
```

Each generated index must include:

```md
<!-- generated by ApplicationShell/tools/generate-doc-indexes.py; do not edit by hand -->
```

---

# Reports

Create:

```text
ApplicationShell/reports/wiki-transformation-report.md
ApplicationShell/reports/source-material-map.md
ApplicationShell/reports/rewritten-page-map.md
ApplicationShell/reports/archive-link-report.md
ApplicationShell/reports/broken-wikilink-report.md
ApplicationShell/reports/unresolved-semantic-conflicts.md
ApplicationShell/reports/implementation-drift-report.md
ApplicationShell/reports/guardrail-gap-report.md
ApplicationShell/reports/ui-implication-extraction-report.md
ApplicationShell/reports/materials-usage-report.md
ApplicationShell/reports/codegen-materialization-report.md
```

Reports must include:

```text
pages created
pages rewritten
pages archived
pages not used
old paths replaced
wikilinks generated
broken links remaining
semantic conflicts not resolved
implementation drift
guardrail gaps
codegen chains created
generated targets classified
materials usage
```

---

# Validators

Add or update:

```text
ApplicationShell/tools/validate-doc-graph.py
ApplicationShell/tools/validate-contribution-pages.py
ApplicationShell/tools/validate-wikilinks.py
ApplicationShell/tools/validate-codegen-graph.py
ApplicationShell/tools/generate-doc-indexes.py
```

Validation requirements:

```text
every active page has frontmatter id/kind/owner/status
every contribution page has contributionType
every contribution links to a valid SemanticShell slot
every LeumitDB contribution links to a feature or explicitly declares global: true
every command contribution links to a command entity
every UI contribution links to a UI entity
every implementation-proven page has at least one guardrail link
every sourceMaterial wikilink resolves into _archive/verbatim-source
every generated index is fresh
every codegen page has source/generator/generatedTargets/guardrails
every generated target path has exactly one codegen owner
no active page cites deleted ApplicationShell/backend or ApplicationShell/frontend paths as current implementation proof
no broken wikilinks in active docs
```

---

# Materials handling

`materials/` is reference-only.

High-value material may be paraphrased into active pages as curated resource/background content, but the original material must remain linked.

Generate:

```text
ApplicationShell/reports/materials-usage-report.md
```

Columns:

```text
material file
used by active page
use type: background | domain reference | implementation example | not used
reason
```

---

# Implementation handling

Implementation files remain under:

```text
implementations/leumitdb/
```

Do not copy implementation code into `ApplicationShell`.

Wiki pages may link to implementation paths.

Do not claim implementation proof unless a current guardrail exists and is linked.

Current proof should come from:

```text
contracts:check
contracts:check-generated
contracts:handler-coverage
contracts:release-gate
Semgrep
dependency-cruiser
ArchUnit
Maven tests
frontend tests
SHACL validation
CI scripts
```

---

# Success criteria

The transformation is acceptable only if:

```text
old material is preserved verbatim and linkable
active pages are paraphrased and normalized
feature pages are vertical comprehension hubs
SemanticShell slots are separated from LeumitDB contribution instances
feature-local boundary contract pages exist where applicable
commands, UI surfaces, DTOs, backend handlers, guardrails, codegen chains, generated artifacts are addressable entity nodes
indexes are generated
validators pass or report exact unresolved failures
no stale implementation path is promoted as current proof
semantic uncertainty is visible instead of hidden
codegen chains expose source → generator → generated artifact → consumer → freshness guardrail
```

## Final instruction

Perform the wiki rewrite only after semantic reconciliation.

If the input has not yet been semantically reconciled, stop and produce a reconciliation report instead of rewriting the wiki.
