# Backend Semantic Guard Evidence

Generated: 2026-05-22

Wave 1 guard extensions added to `tools/semantic-shell-guard/run.mjs`:

- Public SQL-visible L0 schemas and valid examples are scanned for forbidden native/DDS/sample fields.
- Public backend DTO surfaces are scanned for forbidden native/DDS/sample fields outside diagnostics/probe contexts.
- Contract schemas are scanned for user-facing connection profile runtime/policy fields, excluding the Avatica runtime schema that forbids those fields via `not`.
- Avatica Java files are scanned for DDL text and imports of authoring repositories/services/compilers.

Current status: the semantic guard already fails on pre-existing backend architecture violations, including H2/JPA/Flyway, relational repositories, and command inventory semantic-validation gaps. These new checks add coverage without masking existing failures.
