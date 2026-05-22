# Runtime Registries

## Purpose

Define shell runtime registries.

## Registries

| Registry | Holds | Key |
|---|---|---|
| ActivityRegistry | activities | activity id |
| ExplorerRegistry | explorer renderers | explorer id |
| ContentRegistry | content renderers | content id |
| CommandRegistry | commands | command id |

## Runtime Services

| Service | Role |
|---|---|
| CommandService | checks command visibility/enabled state and executes commands |
| ContentService | resolves content renderer by id |
| SelectionService | stores current selection and notifies listeners |
| EventBus | sends typed shell events |

## Provider Flow

```mermaid
flowchart TD
  Provider[WorkbenchRuntimeProvider]
  Contributions[Contributions]
  Registries[Registries]
  Services[Services]
  Context[WorkbenchContext]
  Shell[Shell UI]

  Provider --> Registries
  Provider --> Services
  Contributions --> Registries
  Registries --> Context
  Services --> Context
  Context --> Shell
```

## Rules

- Registries reject duplicate ids.
- Services read registries, not feature modules.
- Shell UI reads runtime context.
- Product code registers into runtime; runtime does not import product code.
