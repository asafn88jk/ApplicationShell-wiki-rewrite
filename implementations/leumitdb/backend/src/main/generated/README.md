# Backend generated root

This tree is reserved for generated backend sources only.

Current state for packet C01 (2026-05-21): no backend Java DTOs or server
interfaces have been generated in this repository. The Maven build does not add
`backend/src/main/generated/java` as a source root, so README-only placeholders
are excluded from compilation.

When real generation is implemented, the packet that adds it must also add the
Maven/source-root wiring and a stale-output check, then verify the generated
Java sources with `mvn -f backend/pom.xml test -q`.
