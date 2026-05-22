---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/tests]]"
---

# Frontend Shell Tests

Required test scenarios for [[ApplicationShell/SemanticShell/05-frontend/frontend-shell/spec|Frontend Shell Spec]].

- TEST-shell-region-render: Shell renders registered regions without module-specific layout.
- TEST-shell-direct-fetch-lint: Direct fetches from generated/custom surfaces are lint failures.
- TEST-shell-undeclared-command-lint: Undeclared command buttons are lint failures.
- TEST-shell-graph-gesture-command: Graph gestures require declared command mappings.
- TEST-shell-editor-validate-save: Editor surfaces require validate/save behavior.
- TEST-shell-table-value-paths: Table editor columns require value paths.
- TEST-shell-custom-renderer-forbidden-imports: Custom renderers cannot import forbidden modules.
- TEST-shell-explorer-single-hierarchy: A mixed explorer hierarchy declaration fails validation.
- TEST-shell-no-unearned-lifecycle: A surface declaring lifecycle buckets not present in the domain contract fails validation.
- TEST-shell-object-command-contracts: Object commands require target type, invocation source, selection shape, disabled state, and result target declarations.
- TEST-shell-context-menu-visible-path: Routine context-menu commands require matching visible toolbar or icon entry points.
- TEST-shell-editor-selection-following: Changing active selection replaces the editor content or shows an empty/unsupported-selection state.
- TEST-shell-inspector-selection-scoped: Inspector content follows the active selection and cannot own independent navigation state.
- TEST-shell-inspector-object-child-context: Inspector switches between object context and declared child context from selection path.
- TEST-shell-inspector-stale-child: Changing parent selection clears child inspector context.
- TEST-shell-panel-boundary: Panel contributions cannot declare primary navigation trees or object editors.
- TEST-shell-no-card-workbench-layout: Workbench layout contributions using card grids or nested cards fail validation.
