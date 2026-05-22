---
id: non-strict-artifact-disposition-2026-05-19
status: completed
kind: verification
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/tools/validate-contract-artifacts.py
  - ApplicationShell/plans/verification/readiness-non-strict-artifact-findings.md
testingDeps:
  - ApplicationShell/tools/test_validate_contract_artifacts.py
---

# Non-Strict Artifact Disposition — 2026-05-19

## Summary

Current non-strict artifact findings are reduced from 15 to 2.

Resolved categories:

- example filenames now point the validator to the intended schema;
- recursive local `$ref` validation now checks nested child objects by instance path;
- LeumitDB surface secondary-selection examples now have their own schema;
- known cross-field invalid UI/surface examples are handled by explicit semantic checks in the artifact validator.

## Remaining Findings

The remaining findings are accepted scan notes, not contract failures:

- `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/connection-profiles.sql`: DDL scan extracted 1 table and 10 column-like lines.
- `ApplicationShell/LeumitDB/04-contracts/users/persistence/users.sql`: DDL scan extracted 1 table and 8 column-like lines.

These remain visible because the current validator reports persistence DDL extraction as non-strict summary output. A later parser can convert this into exact DDL assertions.
