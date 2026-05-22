---
id: platform.frontend-shell.diagram.shell-regions
kind: diagram
status: draft
diagramType: mermaid
parent: platform.frontend-shell
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/pre-split/05-frontend/shell-regions]]"
---

# Shell Regions Diagram

```mermaid
flowchart TB
  Top[Top Bar]
  Body[Workbench Body]
  Top --> Body
  Body --> Activity[Activity Bar]
  Body --> Primary[Primary Side Bar]
  Body --> Editor[Editor Area]
  Body --> Secondary[Secondary Side Bar]
  Editor --> Panel[Panel]
  Body --> Overlay[Overlay Host]
```
