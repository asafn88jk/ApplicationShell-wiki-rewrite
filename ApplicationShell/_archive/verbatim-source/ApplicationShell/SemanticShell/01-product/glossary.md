---
id: semantic-shell-glossary
status: draft
kind: glossary
owner: SemanticShell
implementationDeps: []
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/pre-split/01-product/glossary]]"
---

# Glossary

- Activity: top-level work area contributed by a product, shown in the ActivityBar.
- ActivityBar: icon-only shell component used to switch activities; also contains the bottom settings entry.
- AppShell: root shell component that owns layout, providers, and shell state.
- Command: declared action shown by the shell and executed through command runtime when it changes backend state.
- CommandBar: shell component that shows commands for the current activity, primary selection, surface, or secondary selection.
- ContextMenuHost: shell component that renders right-click or overflow menus from declared commands.
- EditorArea: shell region that hosts the active editor surface variant for the selected explorer node.
- Editor surface host: reusable editor infrastructure such as code, graph, table, or form/details.
- Editor surface set: declared set of editor variants for one explorer node class.
- Editor surface variant: one active editor choice inside a surface set, such as Graph, Objects table, Relationships table, Fields table, or SQL code.
- Explorer node: item in the primary hierarchy.
- ExplorerPane: shell component that shows the active activity hierarchy.
- Inspector: secondary content kind for user-facing details/actions for a secondary selection. It is one possible content kind inside SecondarySideBar.
- OverlayHost: shell component that hosts settings, dialogs, confirmations, command payload forms, operation dialogs, and modal flows.
- OperationDialog: blocking overlay for a running command or surface operation that must prevent conflicting UI interaction until it finishes.
- Panel: bottom shell component for explicit activity-contributed tabs such as validation, output, logs, progress, diagnostics, and command results.
- Primary selection: selected explorer node.
- Proposed change group: returned change set that user previews, applies, or discards.
- Saved state: manual recovery point created by user.
- Secondary content: contribution-rendered content in SecondarySideBar for the active editor variant and secondary selection.
- Secondary selection: selected item inside the active editor surface variant.
- SecondarySideBar: shell region that hosts contributed secondary content for the active editor variant; Inspector is one possible content kind.
- Shell component: reusable layout or interaction component owned by SemanticShell, not by a product contribution.
- Surface model: product data projection consumed by a surface host.
- TopBar: shell component for app identity, current activity context, global commands, compact status, and contribution tray.
- Backend validation: backend check that decides whether a command or surface change is allowed.
