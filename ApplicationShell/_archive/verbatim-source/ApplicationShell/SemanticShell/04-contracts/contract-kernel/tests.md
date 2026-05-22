---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/tests]]"
---

# Contract Kernel Tests

Required test scenarios for [[ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec|Contract Kernel Spec]].

- TEST-contract-jsonc-normalizes: JSONC normalizes to strict JSON.
- TEST-contract-invalid-id-diagnostics: Invalid ids return actionable diagnostics.
- TEST-contract-duplicate-id-validation: Duplicate ids fail validation.
- TEST-contract-unsupported-surface-region: Unsupported surface or region declarations fail validation.
- TEST-contract-draft-apply-target: Draft preview/apply requires payload or saved draft id.
- TEST-contract-flow-family-registration: Read model, draft model, preview command, apply command, event, and snapshot policy contracts register as distinct families.
- TEST-contract-preview-non-mutating: Preview contract declaring snapshot or applied event fails validation.
- TEST-contract-apply-snapshot-policy: Apply contract without snapshot policy fails validation.
- TEST-contract-handler-key-required: Command contract without handler key fails validation.
- TEST-contract-model-dialect-allowed-keywords: Model contracts using only the declared dialect keywords normalize successfully.
- TEST-contract-model-dialect-unknown-keyword: Model contracts using undeclared validation keywords fail with a diagnostic naming the unknown keyword.
- TEST-contract-forbidden-properties-extension: `forbiddenProperties` rejects forbidden instance fields unless the containing shape explicitly declares the field.
- TEST-contract-namespace-collision-extension: `noNameCollisionWithin` rejects duplicate SQL-visible names in the same declared namespace.
