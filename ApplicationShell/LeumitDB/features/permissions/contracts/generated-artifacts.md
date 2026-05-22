---
owner: LeumitDB
kind: domain
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.permissions]]'
sourceMaterial:
- '[[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/object-permissions/requirements]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
id: boundary.leumitdb.permissions.generated-artifacts
aliases:
- boundary.leumitdb.permissions.generated-artifacts
links:
- '[[codegen.leumitdb.frontend-api]]'
- '[[generated.leumitdb.frontend-contracts]]'
guardrails:
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.generated-contracts-fresh]]'
---

# Generated Artifacts

## Purpose

Generated chains and artifacts consumed by this feature.

## Feature

- [[feature.leumitdb.permissions]]

## Linked graph nodes

- [[codegen.leumitdb.frontend-api]]
- [[generated.leumitdb.frontend-contracts]]

## Implementation links

- `backend/src/main/java/com/leumitdb/access/CurrentUserResolver.java`
- `backend/src/main/java/com/leumitdb/access/SecurityConfig.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
- [[guardrail.generated-contracts-fresh]]

## Source material

- [[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/object-permissions/requirements]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]
