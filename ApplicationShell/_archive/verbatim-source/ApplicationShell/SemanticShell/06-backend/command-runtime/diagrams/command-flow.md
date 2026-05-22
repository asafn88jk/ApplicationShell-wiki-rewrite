---
id: platform.command-runtime.diagram.command-flow
kind: diagram
status: draft
diagramType: mermaid
parent: platform.command-runtime
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/pre-split/02-flows/command-flow]]"
---

# Command Flow Diagram

```mermaid
flowchart TD
  UI[Generated surface] --> Candidate[Command candidate]
  Candidate --> Hints[Generated local hints]
  Hints --> Dispatch[Command dispatch]
  Dispatch --> Contract[Resolve command contract]
  Contract --> Args[Validate argument shape]
  Args --> Kind{Command kind}
  Kind --> Preview[Preview handler]
  Preview --> PreviewValidation[Configured validation]
  PreviewValidation --> Previewed[previewed result]
  PreviewValidation --> Rejected[rejected result with ValidationIssue]
  Kind --> Snapshot[Create backup snapshot]
  Snapshot --> Apply[Apply handler]
  Apply --> Semantic[SHACL/Jena validation if configured]
  Semantic --> Applied[applied result with changed resources]
  Semantic --> Rejected
  Applied --> Events[Emit declared events]
  Events --> Refresh[Invalidate read models/projections]
  Kind --> Operation[operationStarted]
  Operation --> Panel[Panel progress]
```
