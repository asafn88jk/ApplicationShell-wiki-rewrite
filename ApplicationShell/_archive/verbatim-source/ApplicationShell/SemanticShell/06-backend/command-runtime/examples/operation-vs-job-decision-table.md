# Operation Vs Async Job Decision Table

Use an operation when the work is foreground, command-local, tied to the current user context, and does not need durable history.

Use an async job when the work must survive navigation, wait for an external tool, produce multiple review artifacts, run as a batch, or appear in queue/history.

| Work | Runtime Form | Reason |
|---|---|---|
| Validate current draft | Operation | Foreground command-local work |
| Generate preview for one draft | Operation | Foreground command-local work |
| Connect to IBM i with blocking progress | Operation | Foreground command-local work with progress |
| Fetch metadata for one selected object | Operation | Foreground command-local work |
| Import a large catalog batch | Async job | Durable batch work |
| Relay handoff to VS Code or AI tool | Async job | Waits for external app |
| Document normalization batch | Async job | Durable batch with artifacts |
| Playwright/Gauge automation run | Async job | Durable execution history |
