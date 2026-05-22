# IBM i Connection Process and Ports

## Host servers relevant to JETv3

| Capability | Typical server/port | Why it matters |
|---|---:|---|
| Server mapper | 449 | Discovers service ports |
| DRDA/DDM database | 446 / 448 | JDBC and record-level access dependencies |
| Central | 8470 / 9470 | Toolbox central services |
| Database | 8471 / 9471 | Database host server |
| Data queue | 8472 / 9472 | Data queue operations |
| File | 8473 / 9473 | IFS/file server functions |
| Remote command | 8475 / 9475 | `CommandCall` diagnostics and commands |
| Sign-on | 8476 / 9476 | Authentication |

Secure ports are generally 947x. Treat these as diagnostics defaults, not hard-coded assumptions.

## Required JETv3 connection settings

- host
- user
- password/profile token/Kerberos mode
- secure TLS on/off
- JDBC naming: `sql` or `system`
- library list / current library
- metadata library filters
- CCSID/bidi profile
- connection pool settings
- timeout settings

## UX requirement

Add a **Connection Diagnostics** panel. It must show per-capability status, not a single green/red ping.
