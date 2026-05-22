---
id: module.ibmi-calcite-workbench.diagram.health-and-diagnostics-state-map
kind: diagram
status: draft
diagramType: mermaid
parent: leumitdb.ibmi-calcite-workbench
---

# Health And Diagnostics State Map

```mermaid
flowchart TD
  Unknown[unknown] --> Checking[checking]
  Disconnected[disconnected] --> Checking
  Checking --> Signon[sign-on check]
  Checking --> Jdbc[JDBC metadata query]
  Checking --> Qsys2[QSYS2 SQL-visible catalog query]
  Checking --> RemoteCommand[remote command check]
  Checking --> ImportProbe[L0 import probe]
  Checking --> NativeDiag[optional native diagnostic probe]
  Checking --> Sidecar[sidecar health]
  Checking --> Avatica[Avatica health]
  Checking --> Calcite[Calcite schema load]

  Signon --> Normalize[Normalize diagnostic or health fact]
  Jdbc --> Normalize
  Qsys2 --> Normalize
  RemoteCommand --> Normalize
  ImportProbe --> Normalize
  NativeDiag --> Normalize
  Sidecar --> Normalize
  Avatica --> Normalize
  Calcite --> Normalize

  Normalize --> EventBus[Platform event bus]
  EventBus --> ConnectionStore[Connection status store]
  EventBus --> HealthStore[Health store]
  EventBus --> DiagnosticsStore[Diagnostics store]

  ConnectionStore --> Connected[connected]
  HealthStore --> Healthy[healthy]
  HealthStore --> Degraded[degraded]
  DiagnosticsStore --> Failed[failed]

  Connected --> TopBar[Top Bar status slot]
  Healthy --> HealthPanel[Health panel]
  Degraded --> HealthPanel
  Failed --> DiagnosticsPanel[Diagnostics panel]
  DiagnosticsStore --> DiagnosticsPanel
  HealthStore --> HealthPanel
```
