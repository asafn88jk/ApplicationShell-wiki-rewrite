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
id: boundary.leumitdb.permissions.dto-boundaries
aliases:
- boundary.leumitdb.permissions.dto-boundaries
links:
- '[[dto.CurrentUserView]]'
- '[[dto.UserView]]'
guardrails:
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.generated-contracts-fresh]]'
---

# DTO Boundaries

## Purpose

DTOs crossing generated frontend API, backend API, and command result boundaries.

## Feature

- [[feature.leumitdb.permissions]]

## Linked graph nodes

- [[dto.CurrentUserView]]
- [[dto.UserView]]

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
