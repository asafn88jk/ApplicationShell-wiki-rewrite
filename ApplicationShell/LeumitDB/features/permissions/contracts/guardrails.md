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
id: boundary.leumitdb.permissions.guardrails
aliases:
- boundary.leumitdb.permissions.guardrails
links: &id001
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.generated-contracts-fresh]]'
guardrails: *id001
---

# Guardrails

## Purpose

Deterministic proof commands and static checks relevant to this feature.

## Feature

- [[feature.leumitdb.permissions]]

## Linked graph nodes

- [[guardrail.backend-maven-tests]]
- [[guardrail.generated-contracts-fresh]]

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
