---
id: module.ibmi-calcite-workbench.diagram.workbench-flow
kind: diagram
status: draft
diagramType: mermaid
parent: module.ibmi-calcite-workbench
---

# Workbench Flow Diagram

```mermaid
flowchart TD
  Connect[Connect to IBM i] --> Fetch[Fetch metadata]
  Fetch --> L0[L0 SQL-visible import result]
  L0 --> Author[Author semantic mappings]
  Author --> Preview[Preview virtual DB snapshot]
  Preview --> Validate[Validate snapshot]
  Validate --> Compile[Compile explicit snapshot]
  Compile --> Activate[Activate snapshot]
  Activate --> Package[Virtual DB package]
  Package --> Avatica[Avatica JDBC]
```
