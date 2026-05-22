# Command Runtime

## Purpose

Run declared commands from shell UI and return clear results.

Backend validation is the semantic layer here: it checks whether a requested command makes sense for the selected node, current editor data, and saved application data.

## Model

```mermaid
flowchart TD
  UI[Explorer menu or editor toolbar]
  Request[Command request]
  Resolve[Resolve command]
  Shape[Validate request shape]
  Semantic[Backend validation]
  Kind{Command kind}
  Preview[Preview handler]
  Apply[Apply handler]
  Reject[Rejected result]
  Result[Command result]
  Refresh[Refresh affected data]

  UI --> Request
  Request --> Resolve
  Resolve --> Shape
  Shape --> Semantic
  Semantic -->|invalid| Reject
  Semantic -->|valid| Kind
  Kind -->|preview| Preview
  Kind -->|apply| Apply
  Preview --> Result
  Apply --> Result
  Reject --> Result
  Result --> Refresh
```

## Command Kinds

Keep v1 small.

| Kind | Writes saved data? | Use for |
|---|---:|---|
| `preview` | no | validate, compute preview, explain impact |
| `apply` | yes | create, update, delete, rename, move |

## Command Request

A request includes:

- command id;
- primary selection;
- optional secondary selection;
- form/editor payload when needed;
- request source: explorer menu or editor toolbar.

## Command Result

A result includes:

- status: `previewed`, `applied`, or `rejected`;
- message;
- validation issues when rejected or warning;
- changed resources when applied;
- optional focus target;
- optional panel target;
- optional toast.

No DTOs here until flows stabilize.

## Runtime Rules

- Backend-changing action goes through command runtime.
- Command must be declared before UI can show it.
- Explorer context menu and editor toolbar use same command ids.
- Runtime validates command id, request shape, and semantic rules before handler writes data.
- Preview does not write saved data.
- Apply writes saved data only after validation passes.
- Apply returns changed resources so frontend can refresh.
- Rejected result returns targeted validation issues.
- UI hints may help user, but backend validation decides final result.
- Handler errors become rejected results or diagnostics.
