# Risks, Unknowns, and Blockers

## High risks

| Risk | Impact | Mitigation |
|---|---|---|
| Calcite/Avatica API drift | code sketches need signature changes | lock dependency versions before implementation |
| assuming planner metadata equals JDBC metadata | DBeaver/client relationship view broken | implement custom/decorated Avatica `Meta` |
| treating LF as simple index | incorrect query semantics | classify LF shapes; expose simple keys only as index metadata |
| CCSID/Hebrew mishandling | corrupt display/search/sort semantics | preserve CCSID metadata; defer rendering normalization to UI/client policy |
| QSYS2-only import | missing DDS-native nuance | keep DDS/QDBRTVFD-style facts canonical where available |
| field transforms embedded ad hoc in code | untestable semantic drift | use explicit transform expression DTOs |
| Avatica metadata pattern bugs | clients cannot browse schemas | build JDBC metadata pattern tests |
| physical access path optimization too early | wrong results or wasted time | Phase 1 metadata-only; physical path spike later |

## Unknowns to resolve before implementation

1. Exact Calcite version.
2. Exact Avatica version.
3. Whether `RelReferentialConstraintImpl` is public/stable in selected version.
4. Exact Avatica `Meta` signatures in selected version.
5. Whether sidecar already uses Calcite JDBC directly or needs bootstrap dependency work.
6. IBM i source of truth available at runtime: QDBRTVFD API, QSYS2 views, JT400 metadata, or mixed.
7. Policy for multi-member PFs.
8. Policy for quoted identifiers.
9. Policy for hidden source-reference columns.
10. Whether DBeaver target version needs special metadata quirks.
11. Whether AFSQL is only future design or has a known client requirement.

## Blockers

| Blocker | Required resolution |
|---|---|
| no native field metadata source | cannot safely compile row types |
| no stable context id | cannot define JDBC catalog identity |
| no overlay persistence shape | cannot expose relationships consistently |
| no row access provider | Calcite can validate but not execute |
| no metadata versioning | Avatica clients may see inconsistent schemas |
| no invalid-value policy | field transforms will behave inconsistently |

## Verification questions

- Can every visible SQL column trace to native source lineage or explicit derived expression?
- Can every PK/FK/index row shown to a JDBC client trace to an overlay/imported source?
- Can every LF/IX access path be classified without overclaiming table equivalence?
- Can Calcite query execution be tested without a live IBM i by fixture row provider?
- Can DBeaver browse metadata before real IBM i execution is complete?
- Can the same metadata DTOs render to Avatica and Flight SQL shapes?
