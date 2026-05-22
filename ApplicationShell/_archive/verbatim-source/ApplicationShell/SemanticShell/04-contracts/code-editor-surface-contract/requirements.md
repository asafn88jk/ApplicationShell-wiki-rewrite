---
id: semantic-shell-code-editor-surface-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Code Editor Surface Requirements

## Requirements

- REQ-code-editor-shell-host: Code editor bindings require `hostOwner: shell`.
- REQ-code-editor-language-id: Code editor bindings declare a non-empty `languageId`.
- REQ-code-editor-provider-boundary: Completion and issue provider ids are strings supplied by contributions; shell does not define product symbols.
- REQ-code-editor-command-routing: Toolbar/context commands are command ids, not callback functions.
- REQ-code-editor-readonly: Read-only mode is part of the binding/model and must disable text edits while still allowing selection/copy.
- REQ-code-editor-secondary-selection: Code range selection is emitted as secondary selection.

## Acceptance Criteria

- AC-code-editor-valid-sql-binding: `examples/valid-sql-code-editor-binding.json` validates against `schemas/code-editor-binding.schema.json`.
- AC-code-editor-invalid-product-host: `examples/invalid-product-owned-host.json` fails because product-owned code hosts are not allowed.
- AC-code-editor-provider-boundary: A LeumitDB SQL binding can name a SQL completion provider without importing SQL model code into SemanticShell.
