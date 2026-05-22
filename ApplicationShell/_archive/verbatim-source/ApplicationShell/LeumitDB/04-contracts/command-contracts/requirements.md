---
id: leumitdb-command-contracts-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/command-contracts/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Command Contracts Requirements

These requirements trace the declaration schemas, command YAML, examples, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]]. Exact per-command payload schemas and complete preview/apply behavior remain governed by [[ApplicationShell/LeumitDB/04-contracts/command-contracts/open-gaps]].

## Requirements

- REQ-command-contracts-declaration-shape: Each command declaration requires `id`, `purpose`, `inputSummary`, `validationSummary`, `changedFrontendResources`, `resultTargets`, `dispatchBoundary`, and `persistenceBoundary` as defined by `schemas/command-contract.schema.json`.
- REQ-command-contracts-id-source: Command contract ids must resolve to [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] and must not create command ids outside the commands pack.
- REQ-command-contracts-runtime-boundaries: Declarations use `dispatchBoundary: SemanticShell command runtime` and `persistenceBoundary: command-runtime-or-explicit-api-where-specified`.
- REQ-command-contracts-overlay-and-runtime-flags: Declarations capture operation overlay and active runtime connection requirements, including metadata import/refresh through the active runtime connection and overlay-required blocking commands.
- REQ-command-contracts-compile-publish-validation: `compileVirtualDatabase` and `publishVirtualDatabase` declarations mention Jena validation in `validationSummary` before compile or publish execution.
- REQ-command-contracts-resource-results: Declarations name changed frontend resources and result targets without finalizing the unresolved resource-name reconciliation gap.

## Acceptance Criteria

- AC-command-contracts-valid-example: `examples/valid-command-contract.json` validates against `schemas/command-contract.schema.json`.
- AC-command-contracts-missing-result-targets-fails: `examples/invalid-command-contract-missing-result-targets.json` fails validation because `resultTargets` is required.
- AC-command-contracts-registry-validates: `commands/command-contracts.yaml` validates against `schemas/command-contract-registry.schema.json` after YAML-to-JSON conversion.
- AC-command-contracts-one-declaration-per-command: Every command id declared by the commands pack has exactly one command-contract declaration.
- AC-command-contracts-overlay-alignment: Overlay-required command declarations match [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/commands/operation-overlay-commands.yaml]].
