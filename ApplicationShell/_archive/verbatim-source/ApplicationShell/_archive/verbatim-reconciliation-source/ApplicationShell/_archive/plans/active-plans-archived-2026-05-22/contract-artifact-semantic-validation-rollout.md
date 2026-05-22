---
id: applicationshell-contract-artifact-semantic-validation-rollout-plan
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/tools/validate-contract-packs.py
  - ApplicationShell/tools/validate-contract-methodology.py
  - ApplicationShell/plans/contract-kernel-methodology-rollout.md
testingDeps: []
---

# Contract Artifact Semantic Validation Rollout Plan

Goal: add the first enforceable checks that contract artifacts agree with each other, beyond folder shape and `REQ/AC/TEST` traceability.

This pass does not choose final codegen and does not scaffold runtime packages. It adds checks that make later codegen/backend work safer.

## Scope

In scope:

- JSON Schema keyword and `$ref` checks;
- JSON example validation against pack schemas where a target schema can be inferred;
- OpenAPI `$ref` path checks;
- command artifact id/path checks;
- persistence DDL coarse field extraction checks where usable;
- quality-spec command registration;
- a machine-readable or Markdown report for checks that cannot be made strict yet.

Out of scope:

- choosing final TypeScript/Java codegen;
- compiling generated bindings;
- validating YAML with a full YAML parser;
- enforcing every example-to-schema pair when no mapping exists;
- changing product behavior or closing `open-gaps.md` without concrete artifacts.

## Operating rules

- [x] Keep this plan updated during execution.
  - [x] Main thread owns this plan file.
- [x] Use subagents by lane with disjoint write scopes.
  - [x] Workers must not edit outside their lane.
- [x] Prefer strict checks only when the validator can prove the condition.
  - [x] Otherwise write a clear non-strict finding in the report.
- [x] Do not import stale `ApplicationShell/docs/specs` DTO assumptions.
  - [x] Current LeumitDB profile credential direction stays unchanged.

## Lane A — Orchestrator / integration

- [x] Create this rollout plan.
  - [x] Persisted at [[ApplicationShell/plans/contract-artifact-semantic-validation-rollout]].
- [x] Dispatch Wave 1 workers.
  - [x] Lane B: validator implementation.
  - [x] Lane C: spec/quality integration.
- [x] Integrate Wave 1 outputs.
  - [x] Review changed paths.
  - [x] Fix validator issues.
  - [x] Update this plan.
- [x] Run global checks.
  - [x] `python3 ApplicationShell/tools/validate-resource-standard.py --max-errors 300`
  - [x] `python3 ApplicationShell/tools/validate-contract-packs.py --max-errors 300`
  - [x] `python3 ApplicationShell/tools/validate-contract-methodology.py --max-errors 300`
  - [x] `python3 ApplicationShell/tools/validate-contract-artifacts.py --max-errors 300`
  - [x] JSON parse check.
- [ ] Commit results.
  - [x] Stage ApplicationShell only.
  - [x] Leave `.obsidian/community-plugins.json` out.

## Lane B — Validator implementation

Write scope:

```text
ApplicationShell/tools/validate-contract-artifacts.py
```

Tasks:

- [x] Add a no-third-party Python validator.
  - [x] Discover packs under SemanticShell and LeumitDB `04-contracts`.
  - [x] Load all `schemas/*.json`.
  - [x] Check JSON Schema `$ref` targets inside schema files.
  - [x] Check unsupported top-level schema keyword typos by allow-list.
  - [x] Validate JSON examples against schemas when schema can be inferred.
  - [x] For `valid` examples, fail when inferred schema rejects them.
  - [x] For `invalid` examples, fail when inferred schema accepts them.
  - [x] For unmapped examples, report non-strict findings but do not fail.
- [x] Check OpenAPI refs.
  - [x] Extract `$ref` values from `api/*.yaml` text.
  - [x] Confirm relative file refs exist.
  - [x] Confirm local `#/components/...` refs resolve by simple section/key scan.
- [x] Check command artifact refs.
  - [x] Extract `schema`, `manifestSchema`, and `.schema.json` path values from `commands/*.yaml`.
  - [x] Confirm referenced files exist relative to the command file.
  - [x] Confirm command id fields are non-empty.
- [x] Check persistence DDL coarsely.
  - [x] Extract table and column names from `.sql` files.
  - [x] Report missing extraction as non-strict, not failure.
- [x] CLI behavior.
  - [x] Support `--root` and `--max-errors` like the other validators.
  - [x] Print PASS with checked pack count and non-strict finding count.

## Lane C — Spec and quality integration

Write scope:

```text
ApplicationShell/spec-system.md
ApplicationShell/SemanticShell/08-quality/required-checks.md
ApplicationShell/LeumitDB/08-quality/required-checks.md
ApplicationShell/plans/spec-readiness-audit-2026-05-18.md
```

Tasks:

- [x] Add the artifact validator to [[ApplicationShell/spec-system]].
  - [x] Place it after methodology validation and before generated binding checks.
- [x] Add the command to SemanticShell and LeumitDB quality specs.
  - [x] Include exact command with `--root` for each bundle.
- [x] Update [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] Record that first-pass artifact semantic validation exists.
  - [x] Keep remaining deeper checks visible: full JSON Schema dialect, full OpenAPI parser, codegen compile, backend DTO/handler agreement.

## Lane D — Integration review

- [x] Run the new validator globally.
  - [x] If strict failures are real artifact issues, fix the smallest safe issue.
  - [x] If the validator is too strict, adjust it to report non-strict findings.
- [x] Verify no current-direction regressions.
  - [x] No old connection-profile exclusions.
  - [x] No sidecar lifecycle current-state wording.
- [x] Update plan to completed when checks pass.

## Execution log

- 2026-05-18 Plan created.
- 2026-05-18 Wave 1 workers dispatched for Lane B and Lane C.

- 2026-05-18 Wave 1 integrated. Added [[ApplicationShell/tools/validate-contract-artifacts.py]], fixed one handoff schema reference, and all structural/resource/methodology/artifact checks pass. Artifact validator reports 16 non-strict findings for unmapped or subset-limited checks.
