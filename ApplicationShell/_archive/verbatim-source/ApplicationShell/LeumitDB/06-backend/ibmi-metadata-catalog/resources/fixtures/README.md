---
id: resource-leumitdb-ibmi-metadata-fixtures-index
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README]]"
---

# Metadata Catalog Fixtures

Fixture resources for [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]].

## Files

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-fixture-expected-results.json|l0-fixture-expected-results.json]]

## No-mock readiness

This folder contains the IBM i L0 runtime fixture pack. It is ready for documentation review, but executable no-mock import is blocked until a real IBM i profile and fixture library setup permission are supplied. See [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]].

| File | Fixture class | Runtime role | Readiness |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack|l0-import-fixture-pack]] | Runtime fixture pack | Creates/imports `LDBFIX` PF/LF/JLF/IX/SQL table/view/FK objects. | Blocked by external IBM i fixture. |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-fixture-expected-results.json|l0-fixture-expected-results.json]] | Runtime expected-results artifact | Asserts object identity, columns, access paths, constraints, relationships, and named/global set rules. | Ready for docs. |
