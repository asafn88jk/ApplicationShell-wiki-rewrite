---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Command Contracts Tests

## Traceability checks

- TEST-command-contracts-valid-example: Covers REQ-command-contracts-declaration-shape and AC-command-contracts-valid-example by validating `examples/valid-command-contract.json` against `schemas/command-contract.schema.json`.
- TEST-command-contracts-required-result-targets: Covers REQ-command-contracts-declaration-shape and AC-command-contracts-missing-result-targets-fails by expecting `examples/invalid-command-contract-missing-result-targets.json` to fail validation.
- TEST-command-contracts-registry: Covers REQ-command-contracts-id-source, REQ-command-contracts-runtime-boundaries, and AC-command-contracts-registry-validates by validating `commands/command-contracts.yaml` after YAML-to-JSON conversion.
- TEST-command-contracts-overlay-alignment: Covers REQ-command-contracts-overlay-and-runtime-flags and AC-command-contracts-overlay-alignment by comparing overlay declarations with the operation-overlays command YAML.
- TEST-command-contracts-compile-publish-validation: Covers REQ-command-contracts-compile-publish-validation by asserting compile/publish declarations mention Jena validation.

- Validate `examples/valid-command-contract.json` against `schemas/command-contract.schema.json` and expect success.
- Validate `examples/invalid-command-contract-missing-result-targets.json` against `schemas/command-contract.schema.json` and expect failure.
- Validate `commands/command-contracts.yaml` against `schemas/command-contract-registry.schema.json` after YAML-to-JSON conversion.
- Assert every command id in [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] has exactly one declaration.
- Assert compile/publish declarations mention Jena validation in `validationSummary`.
- Assert overlay-required declarations match [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/commands/operation-overlay-commands.yaml]].
