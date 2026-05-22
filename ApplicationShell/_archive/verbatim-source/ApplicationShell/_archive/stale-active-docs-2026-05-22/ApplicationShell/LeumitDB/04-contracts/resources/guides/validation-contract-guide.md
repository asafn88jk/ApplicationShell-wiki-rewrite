---
id: resource-leumitdb-validation-contract-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourceKind: generated
sourceResources:
  - ApplicationShell/LeumitDB/03-architecture/resources/validation/ibmi-validation-rules.md
  - ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/relationships-to-calcite-jdbc.md
relatedSpecs:
  - ApplicationShell/LeumitDB/04-contracts/validation-issues.md
  - ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena.md
  - ApplicationShell/LeumitDB/03-architecture/semantic-jena-service.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/validation/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/validation/**
implementationDeps: []
testingDeps: []
---

# Validation Contract Guide

## Purpose

Compile validation issue shape and rule routing for LeumitDB checks.

## Inputs

- [[ApplicationShell/LeumitDB/03-architecture/resources/validation/ibmi-validation-rules]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/relationships-to-calcite-jdbc]]

## Combined rule/model

```text
validate target
  -> run product rules
  -> run SHACL/Jena checks when graph projection helps
  -> emit ValidationIssue[] with stable targets
  -> proposal flows use preview/apply/discard
```

## Implementation notes

- Blocking issues must target metadata sets, imported objects, virtual database objects, graph edges, table cells, code ranges, or form fields.
- Manual relationships stay separate from refreshed IBM i metadata facts.
- Generated proposals are optional; validation may return issues without a proposal.

## Testing notes

- Include blocking and warning severities.
- Include missing object, missing column, incompatible column pair, and stale imported metadata cases.
- Verify preview/apply/discard does not change saved data until apply.

## Use in specs

- [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]
- [[ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena]]
- [[ApplicationShell/LeumitDB/03-architecture/semantic-jena-service]]

## Open gaps

- Exact rule ids and SHACL files are finalized in backend validation resources.
