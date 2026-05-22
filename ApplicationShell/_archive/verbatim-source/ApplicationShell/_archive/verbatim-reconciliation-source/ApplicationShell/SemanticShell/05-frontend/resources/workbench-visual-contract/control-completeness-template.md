---
id: semantic-shell-control-completeness-template
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: implementation-guide
curationMode: authored
resourceScope: frontend UI control specification
sourcePath: ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md
testingDeps: []
---

# Control Completeness Template

## What to keep

Keep the required control table columns, state values, and selector rules. Adapt the example row to the current slice instead of copying it as final product behavior.

Use this table in frontend specs and execution packets for every behavior-bearing visible control.

| Region | Control | Shell primitive | Icon | Label | Tooltip | Command/event id | States | State owner | Selector | Acceptance check |
|---|---|---|---|---|---|---|---|---|---|---|
| Example: EditorArea command bar | Save | Button | `Save` | Save | Save current draft | `saveCurrentSurface` | enabled, disabled when no dirty draft, loading while save runs, error via issue banner | shell store dirty flag and command runtime | `data-testid="shell.command.button" data-command-id="saveCurrentSurface"` | Dirty marker clears after successful save; disabled reason visible when no dirty draft |

Required state values:

- enabled;
- disabled/read-only with reason;
- loading/running;
- empty;
- validation error;
- backend error;
- unavailable dependency;
- permission denied when relevant.

Required selector rules:

- command identity uses `data-command-id`;
- surface identity uses `data-surface-id`;
- records use `data-node-id`, `data-row-id`, or another declared stable attribute;
- tests do not select by label, icon, class name, or visual position.
