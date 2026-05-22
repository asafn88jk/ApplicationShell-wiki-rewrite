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
id: boundary.leumitdb.permissions.backend-boundaries
aliases:
- boundary.leumitdb.permissions.backend-boundaries
links:
- '[[backend.leumitdb.security-config]]'
guardrails:
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.generated-contracts-fresh]]'
---

# Backend Boundaries

## Purpose

Backend handlers, controllers, services, or runtime seams linked to this feature.

## Feature

- [[feature.leumitdb.permissions]]

## Linked graph nodes

- [[backend.leumitdb.security-config]]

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
