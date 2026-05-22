---
id: module.ibmi-calcite-workbench.diagram.metadata-import-progress-flow
kind: diagram
status: draft
diagramType: mermaid
parent: leumitdb.ibmi-calcite-workbench
---

# Metadata Import Progress Flow

```mermaid
flowchart TD
  Start[Start metadata import command] --> Scope[Resolve import scope]
  Scope --> OperationKind{Foreground operation or async job}
  OperationKind --> Foreground[operation.started]
  OperationKind --> Job[job.started]

  Foreground --> Connect[connect]
  Job --> Connect
  Connect --> ResolveTarget[resolveSqlVisibleTarget]
  ResolveTarget --> Classify[classifyRelationTarget]
  Classify --> ImportRelations[importL0Relations]
  ImportRelations --> ImportColumns[importL0Columns]
  ImportColumns --> ImportAccessPaths[importL0AccessPaths]
  ImportAccessPaths --> ImportDependencies[importL0Dependencies]
  ImportDependencies --> ImportConstraints[importL0Constraints]
  ImportConstraints --> BuildResult[buildL0ImportResult]
  BuildResult --> Validate[validateL0ImportResult]

  ResolveTarget --> Progress[Progress phase and counts]
  Classify --> Progress
  ImportRelations --> Progress
  ImportColumns --> Progress
  ImportAccessPaths --> Progress
  ImportDependencies --> Progress
  ImportConstraints --> Progress
  BuildResult --> Progress
  Validate --> Progress

  Progress --> EventBus[Platform event bus]
  EventBus --> OperationStore[Operation/job store]
  EventBus --> DiagnosticsStore[Diagnostics store]
  EventBus --> QueryInvalidation[Query invalidation]

  Validate --> Result{Result}
  Result --> Success[L0 import result created]
  Result --> Partial[partial import with warnings]
  Result --> Failure[failed import]

  Success --> Finished[operation.finished or job.finished]
  Partial --> Finished
  Failure --> Diagnostic[diagnostic.recorded]
  Diagnostic --> EventBus
  Finished --> EventBus

  OperationStore --> ProgressDialog[Progress dialog]
  OperationStore --> JobsPanel[Jobs panel]
  DiagnosticsStore --> DiagnosticsPanel[Diagnostics panel]
  QueryInvalidation --> Projections[L0 projections refresh]
```
