---
id: platform.contract-kernel
kind: platform-spec
status: draft
dependsOn:
  - platform.app-shell
compatibleWith:
  - platform.app-shell@0.1
owns:
  - backend/contract-kernel/**
  - contracts/**
  - tools/contract-cli/**
  - ApplicationShell/SemanticShell/04-contracts/contract-kernel/**
doesNotOwn:
  - backend/modules/**
  - frontend/shell/**
  - contributions/**
reviewedAt: 2026-05-14
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# Contract Kernel

## Purpose

Define authored contract formats, normalized runtime artifacts, generated bindings/docs, read-model/draft/preview/apply contract families, and startup validation.

## Non-Goals

- It does not contain React components.
- It does not contain Java command behavior beyond registry/runtime plumbing.
- It does not replace backend command validation as the final verdict.
- It does not use Obsidian docs as source contracts.

## Owned Paths

```text
backend/contract-kernel/**
contracts/**
tools/contract-cli/**
ApplicationShell/SemanticShell/04-contracts/contract-kernel/**
```

## Dependencies

The kernel may depend on platform app-shell concepts and semantic validation types. It must not import module implementations.

## Contract Format

Authored contracts use JSONC. Build/runtime artifacts use normalized strict JSON. SHACL remains Turtle.

Model contracts use the dialect defined in [[ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect|Model Contract Dialect]]. Package contracts must not use validation keywords outside that dialect.

```text
contracts/**/*.jsonc        # authored input
build/contracts/**/*.json   # normalized runtime/build output
semantic/shapes/*.ttl       # SHACL
frontend/generated/**/*.ts  # generated frontend bindings
docs/vault/Generated/*.md   # generated Obsidian docs
```

Contract types:

- Object type
- Tree model
- Read model
- Draft model
- Command
- Command argument model
- Command result model
- Surface
- Graph type
- Graph renderer adapter
- Code editor language module
- Table editor
- Completion provider
- Async job provider
- Modal/dialog
- Theme/settings
- Event
- Snapshot policy

Rules:

- Contracts do not contain React components or Java behavior.
- Java handlers implement behavior behind declared handler keys.
- Simple TypeScript hints are generated from shared contract facts.
- Backend validation remains the final verdict.
- Draft contracts can be previewed before apply.
- Apply writes a backup snapshot first.
- Contracts declare handler keys, model ids, validation target types, changed-resource types, event ids, and snapshot policy. They do not declare implementation classes.

## Contract Families

The backend contract model is organized around flow families rather than endpoint names.

### Read Model Contract

Read model contracts define backend-owned state that frontend surfaces may query and display. They declare:

- `modelId`
- object shape
- stable identity fields
- query/projection id
- changed-resource type
- generated docs target

Read models are immutable from the frontend point of view. A frontend surface cannot mutate a read model except by dispatching a command.

### Draft Contract

Draft contracts define editable payloads before apply. They declare:

- `draftModelId`
- `sourceReadModelId`
- editable fields
- local hint facts that can be generated safely
- preview command id
- apply command id
- save-as-draft command id when backend persistence is supported

Drafts may be ephemeral UI payloads or saved backend drafts. Both forms must use the same draft model shape.

### Command Contract

Command contracts define backend-changing or backend-verdict actions. They declare:

- `commandId`
- `handlerKey`
- argument model id
- result model id
- allowed sources, such as surface toolbar, context menu, modal, or job action
- required draft/read-model targets
- validation issue target types
- changed-resource types
- emitted event ids
- snapshot policy
- operation/job behavior

Command contracts do not contain Java behavior, SQL, React components, or direct fetch details.

### Preview Contract

Preview contracts are commands that evaluate a draft without changing durable state. They declare:

- accepted draft model id
- preview result model id
- diagnostics target mapping
- optional generated artifact target

Preview must not write snapshots, mutate canonical read models, or emit applied events.

### Apply Contract

Apply contracts are commands that may change durable backend state. They declare:

- accepted draft payload or saved draft id
- read model targets changed by success
- snapshot policy
- validation chain
- emitted events

Apply must validate args before mutation, write a backup snapshot before mutation, run configured semantic validation, and either apply all durable changes or reject without partial canonical writes.

## Canonical Backend Flow

```text
read model
  -> draft
  -> preview
  -> validate
  -> snapshot
  -> apply
  -> event
  -> projection/query invalidation
```

Read:

```text
contract registry
  -> read model query/projection
  -> generated provider
  -> generated or approved surface
```

Draft:

```text
read model selection
  -> draft payload
  -> generated local hints
  -> unsaved warning or save-as-draft command
```

Preview:

```text
draft payload or saved draft id
  -> preview command
  -> backend validation
  -> preview result + validation issues
  -> no canonical mutation
```

Apply:

```text
draft payload or saved draft id
  -> apply command
  -> validate command args
  -> create backup snapshot
  -> run handler
  -> run SHACL/Jena validation if configured
  -> commit all changes or reject
  -> emit declared events
  -> return changed read models or validation issues
```

## Draft Storage

- Ephemeral drafts are small unsaved UI edits held inside a generated surface.
- Saved backend drafts exist in v1 for authored models and contracts that may take more than one short editing session.
- Preview may use either an ephemeral draft payload or a saved backend draft id.
- Apply always targets an explicit draft payload or saved backend draft id.
- Closing a surface with unsaved ephemeral edits must warn or offer save-as-draft.

## Startup Flow

Startup:

```text
load JSONC contracts
  -> normalize to strict JSON
  -> validate contracts
  -> register models, commands, surfaces, graphs, editors, jobs, events
  -> generated frontend renders shell
```

Live update:

```text
command applied
  -> backend emits declared event
  -> frontend invalidates affected query/projection
  -> explorer/tree/surface/graph refreshes without page reload
```

## Backend Contribution

The kernel provides contract loading, normalization, validation, registry construction, diagnostics, generation inputs, draft model registration, saved-draft persistence primitives, and snapshot policy support.

## Frontend Contribution

Generated TypeScript bindings, generated data providers, local interaction hints, and generated surface scaffolds come from normalized contract facts.

## Validation And Testing

Required tests:

- JSONC normalizes to strict JSON
- invalid contract ids and duplicate ids fail validation
- unsupported surface/region declarations fail validation
- generated TypeScript and docs are stale-checkable in CI
- draft preview/apply requires an explicit payload or saved draft id
- preview contracts cannot declare snapshot writes or applied events
- apply contracts must declare snapshot policy and changed-resource types

## Generated Docs

Generate docs for commands, object types, surfaces, graph types, editor modules, async jobs, modal/settings docs, selector catalog, module contribution map, and diagrams.

## Compatibility

Targets `platform.app-shell@0.1`.
## Greenfield JETv3 Integration Notes

- See [[ApplicationShell/SemanticShell/03-architecture/client-integration-support]] for the current ApplicationShell greenfield integration boundary.
