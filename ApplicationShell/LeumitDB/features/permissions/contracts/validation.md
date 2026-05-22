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
id: boundary.leumitdb.permissions.validation
aliases:
- boundary.leumitdb.permissions.validation
links:
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.generated-contracts-fresh]]'
- '[[slot.semantic-shell.semantic-validation]]'
guardrails:
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.generated-contracts-fresh]]'
---

# Validation and Security

## Purpose

Validation, semantic checks, permissions, and failure boundaries for this feature.

## Feature

- [[feature.leumitdb.permissions]]

## Linked graph nodes

- [[guardrail.backend-maven-tests]]
- [[guardrail.generated-contracts-fresh]]
- [[slot.semantic-shell.semantic-validation]]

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
