---
id: resource-leumitdb-ibmi-validation-rules
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: test-fixture
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3-ibmi-qsys-qsys2-quirks-pack/docs/11_validation_rules.md
sourceVersion: ""
accessedDate: 2026-05-18
relatedSpecs:
  - ApplicationShell/LeumitDB/03-architecture/semantic-jena-service.md
  - ApplicationShell/LeumitDB/04-contracts/validation-issues.md
  - ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/validation/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/validation/**
implementationDeps: []
testingDeps: []
---

# IBM i Validation Rules

## Purpose

Curate validation rule families for LeumitDB metadata and virtual database checks.

## Source scope

Uses the validation rules material from the IBM i quirks pack.

## What to keep

- L0 acceptance must require stable system library, file, field, and ordinal identity.
- SQL-visible type facts must not overwrite raw DDS/import facts.
- SQL long names and system names remain separate.
- LF, JLF, MFLF, PF, table, and view classifications must stay distinct.
- Relationship checks must distinguish declared FK facts from proposed overlays.
- Calcite output should retain reverse links to imported metadata objects.
- Validation reports should map findings to stable rule ids and targets.

## What to drop

- Any rule that assumes imported metadata is manually edited after refresh.
- Any rule that turns LF/access-path keys into relationships without user action.

## Adapted spec shape

```text
validate model
  -> run product checks
  -> run SHACL/Jena checks where useful
  -> map findings to ValidationIssue targets
  -> preview/apply/discard when a proposal exists
```

## Use in specs

- [[ApplicationShell/LeumitDB/03-architecture/semantic-jena-service]]
- [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]
- [[ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena]]

## Open gaps

- Exact SHACL shapes and fixture files are written during backend validation implementation.
