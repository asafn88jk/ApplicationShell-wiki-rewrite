---
id: platform.frontend-shell.diagram.shell-regions-ui-mock
kind: diagram
status: draft
diagramType: excalidraw
parent: platform.frontend-shell
sourceDiagram: platform.frontend-shell.diagram.shell-regions
---

# Shell Regions UI Mock

Excalidraw UI mock derived from [[ApplicationShell/SemanticShell/05-frontend/frontend-shell/diagrams/shell-regions|Shell Regions Diagram]].

Canvas file: [[ApplicationShell/SemanticShell/05-frontend/frontend-shell/diagrams/shell-regions-ui-mock.excalidraw]]

Checkpoint: `229256b662344da281`

## Notes

- Top Bar owns global context, command center, and compact status indicators.
- Activity Bar, Primary Side Bar, Editor Area, Secondary Side Bar, Panel, and Overlay Host are shown as concrete shell regions.
- There is no dedicated status bar in v1; compact status belongs in the Top Bar.
- The shell owns layout and resizing; modules fill assigned regions only.
