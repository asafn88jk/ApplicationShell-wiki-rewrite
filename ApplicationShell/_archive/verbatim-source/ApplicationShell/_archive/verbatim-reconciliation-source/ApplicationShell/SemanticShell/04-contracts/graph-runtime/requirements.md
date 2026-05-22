# Graph Runtime Requirements

- REQ-graph-runtime-command-candidate: Every graph gesture that can change durable state emits a declared command candidate.
- REQ-graph-runtime-backend-verdict: The backend command result is the final verdict for semantic graph changes.
- REQ-graph-runtime-shacl-issues: SHACL validation issues map to graph node, edge, handle, or model-object targets.
- REQ-graph-runtime-renderer-boundary: Renderer libraries are isolated behind shell-owned graph adapter files.
- REQ-graph-runtime-session-state: Viewport, positions, expansion, and selected objects may be session state and are not semantic facts.
