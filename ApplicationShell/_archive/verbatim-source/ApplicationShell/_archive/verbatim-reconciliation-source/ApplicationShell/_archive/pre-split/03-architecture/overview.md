# Architecture Overview

ApplicationShell is split into shell frontend, semantic backend, contracts, and optional adapters.

```text
Frontend shell
↔ contracts
↔ backend semantic services
↔ product-specific saved data

Backend semantic services
↔ adapter interfaces
↔ external providers/tools
```

Adapters extend the backend but do not directly change saved application data.

## Shell Architecture Specs

- [[ApplicationShell/03-architecture/current-jetv3-baseline.md]]
- [[ApplicationShell/03-architecture/contribution-model.md]]
- [[ApplicationShell/03-architecture/runtime-registries.md]]
- [[ApplicationShell/03-architecture/state-management.md]]
- [[ApplicationShell/03-architecture/event-bus.md]]
- [[ApplicationShell/03-architecture/dependencies.md]]
- [[ApplicationShell/06-backend/command-runtime.md]]
- [[ApplicationShell/06-backend/backend-validation.md]]
- [[ApplicationShell/03-architecture/spa-navigation.md]]
