---
id: platform.contract-kernel.diagram.contract-family-map
kind: diagram
status: draft
diagramType: mermaid
parent: platform.contract-kernel
---

# Contract Family Map

```mermaid
flowchart TD
  ContractRegistry[Contract Registry]
  ObjectType[Object Type]
  ReadModel[Read Model Contract]
  DraftModel[Draft Contract]
  Command[Command Contract]
  Preview[Preview Contract]
  Apply[Apply Contract]
  ValidationIssue[ValidationIssue]
  SnapshotPolicy[Snapshot Policy]
  SnapshotRef[SnapshotRef]
  Event[Event Contract]
  ChangedResource[ChangedResource]
  HandlerKey[Handler Key]
  OperationJob[Operation or Async Job Policy]
  GeneratedDocs[Generated Docs]
  GeneratedBindings[Generated Bindings]

  ContractRegistry --> ObjectType
  ContractRegistry --> ReadModel
  ContractRegistry --> DraftModel
  ContractRegistry --> Command
  ContractRegistry --> Event
  ContractRegistry --> SnapshotPolicy

  ObjectType --> ReadModel
  ObjectType --> DraftModel
  ObjectType --> Command

  ReadModel --> DraftModel
  ReadModel --> ChangedResource
  DraftModel --> Preview
  DraftModel --> Apply

  Command --> Preview
  Command --> Apply
  Command --> HandlerKey
  Command --> ValidationIssue
  Command --> OperationJob

  Preview --> ValidationIssue
  Preview --> GeneratedDocs
  Preview -. no snapshot .-> SnapshotRef
  Preview -. no applied event .-> Event

  Apply --> SnapshotPolicy
  SnapshotPolicy --> SnapshotRef
  Apply --> ValidationIssue
  Apply --> ChangedResource
  Apply --> Event

  ReadModel --> GeneratedBindings
  DraftModel --> GeneratedBindings
  Command --> GeneratedBindings
  ContractRegistry --> GeneratedDocs
```
