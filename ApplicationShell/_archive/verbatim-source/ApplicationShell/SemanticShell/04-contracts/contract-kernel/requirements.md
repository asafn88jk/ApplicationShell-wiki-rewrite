---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Contract Kernel Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec|Contract Kernel Spec]].

## Requirements

- REQ-contract-jsonc-normalization: Authored JSONC contracts compile to strict JSON runtime artifacts.
- REQ-contract-typed-registry: Models, commands, surfaces, graphs, editors, jobs, settings, and events register from normalized contracts.
- REQ-contract-draft-explicit-apply: Preview and apply always target an explicit payload or saved draft id.
- REQ-contract-generated-artifacts-current: Generated TS, Java, JSON, and docs must be stale-checkable.
- REQ-contract-flow-families: Contracts distinguish read model, draft model, preview command, apply command, event, and snapshot policy families.
- REQ-contract-preview-non-mutating: Preview contracts cannot mutate canonical read models, write snapshots, or emit applied events.
- REQ-contract-apply-snapshot-policy: Apply contracts declare snapshot policy, changed-resource types, validation target types, and emitted event ids.
- REQ-contract-handler-keys-only: Contracts declare handler keys but never implementation classes or behavior.

## Acceptance Criteria

- AC-contract-invalid-jsonc-fails: Invalid JSONC produces diagnostics and no normalized artifact.
- AC-contract-duplicate-id-fails: Duplicate ids fail validation.
- AC-contract-preview-apply-target-required: Preview/apply without payload or draft id is rejected.
- AC-contract-generation-stale-fails-ci: CI can detect stale generated artifacts.
- AC-contract-preview-mutating-declaration-fails: A preview contract that declares snapshots, canonical writes, or applied events fails validation.
- AC-contract-apply-missing-snapshot-fails: An apply contract without snapshot policy fails validation.
- AC-contract-command-handler-key-required: A command contract without `handlerKey` fails validation.
