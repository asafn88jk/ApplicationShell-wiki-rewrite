---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Frontend Shell Requirements

This file lists implementation-relevant requirements for [[ApplicationShell/SemanticShell/05-frontend/frontend-shell/spec|Frontend Shell Spec]].

## Requirements

- REQ-shell-owned-layout: The shell owns outer layout and resizing.
- REQ-shell-no-direct-fetch: Generated and custom surfaces do not directly fetch backend data.
- REQ-shell-command-dispatch-only: Backend writes go through command dispatch.
- REQ-shell-approved-surfaces: Contributions use approved surface types unless a custom renderer is justified.
- REQ-shell-settings-owned: Appearance and layout settings are shell-owned.
- REQ-shell-explorer-single-hierarchy: Explorer panes present one domain hierarchy and do not mix unrelated navigation, runtime, diagnostics, and health trees.
- REQ-shell-no-unearned-lifecycle: Shell surfaces do not introduce extra lifecycle ceremonies unless those states are required by a domain contract.
- REQ-shell-object-commands-declared: Every object action is a declared command with target types, allowed invocation sources, selection shape, disabled-state reason, and result target.
- REQ-shell-context-menu-visible-path: Routine context-menu commands also have visible icon or toolbar entry points in the relevant pane or editor.
- REQ-shell-editor-selection-following: The Editor Area matches the active selection or shows a declared empty or unsupported-selection state.
- REQ-shell-inspector-selection-scoped: Inspectors show details for the current editor and active selection only.
- REQ-shell-inspector-object-child-context: Inspectors resolve object context when no child focus exists and child context when a declared child target is focused.
- REQ-shell-panel-task-output: Panels are task/output surfaces and are not primary navigation or object editors.
- REQ-shell-no-card-workbench-layout: Operational workbenches use panes, trees, tables, editors, graphs, inspectors, and panels rather than card-based page layout.

## Acceptance Criteria

- AC-shell-no-feature-layout: Contributions cannot create outer split layouts.
- AC-shell-no-undeclared-command-button: Buttons that dispatch commands must be declared.
- AC-shell-custom-renderer-imports: Custom renderers cannot import forbidden modules.
- AC-shell-table-value-paths: Table editor columns declare value paths.
- AC-shell-graph-command-mapping: Graph gestures declare command mappings.
- AC-shell-explorer-mixed-hierarchy-fails: A contribution that places connection profiles, sidecars, jobs, diagnostics, or health nodes inside a SQL/object hierarchy fails validation.
- AC-shell-hidden-only-routine-command-fails: A routine command exposed only through right click fails validation.
- AC-shell-stale-editor-fails: A surface that keeps showing a previous object after selection changes fails validation.
- AC-shell-inspector-independent-tree-fails: An inspector contribution with independent navigation state fails validation.
- AC-shell-inspector-stale-child-fails: An inspector that keeps a child context after parent selection changes fails validation.
