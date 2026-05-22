# Backend Persistence Decision Checkpoint

> **For agentic workers:** This checkpoint was locked before Wave 2B implementation. Do not delete H2/JPA/Flyway outside the decisions below.

**Goal:** Replace relational canonical state with Semantic Shell persistence: Jena/Turtle/JSON where appropriate, with durable restart behavior and no silent data purge.

## Locked decisions — 2026-05-22 03:44 IDT

- [x] **Jena dataset location**
  - Dev default: `data/semantic-shell/jena-dataset/` relative to the `implementations/leumitdb` runtime working directory.
  - Spring property/env override: `leumitdb.semantic.store.dataset-path` / `LEUMITDB_SEMANTIC_STORE_DATASET_PATH`.
  - Tests must use temp dirs and never use this default path.

- [x] **Turtle graph layout**
  - Named graphs:
    - `urn:leumitdb:graph:users`
    - `urn:leumitdb:graph:connection-profiles`
    - `urn:leumitdb:graph:metadata-imports`
    - `urn:leumitdb:graph:vdb-working-state`
    - `urn:leumitdb:graph:vdb-snapshots`
    - `urn:leumitdb:graph:operations`
    - `urn:leumitdb:graph:secrets-index`
  - Every persisted domain object must map to one named graph and one RDF class. Cross-graph references use stable URNs, not duplicated denormalized payloads.

- [x] **JSON persistence role**
  - JSON is allowed only for bootstrap/config/cache/evidence where semantic graph modeling is not useful.
  - Canonical product state must not live in ad-hoc JSON files.
  - Any JSON persistence file must have a contract pack and evidence file before implementation.

- [x] **Admin user persistence**
  - Users are canonical semantic state in `urn:leumitdb:graph:users`.
  - Password hashes are stored as secret references, not raw hash literals in public API DTOs. If the hash must be materialized in the graph for v1, it is treated as a secret literal and never emitted in responses/logs/Turtle export.
  - Restart must preserve admin users.

- [x] **IBM i secret storage**
  - IBM i passwords/secrets are encrypted at rest using the existing encryptor boundary or successor secret store.
  - Graph stores only secret ids/references plus encrypted blobs in a private secret graph or dedicated secret file.
  - RDF/Turtle/log/API exports must never contain plaintext IBM i credentials.

- [x] **Transaction/write lock model**
  - V1 uses a single JVM write lock around semantic store write transactions.
  - Read transactions may be concurrent if Jena dataset backend supports it safely.
  - Multi-process writes are unsupported in v1 and must fail fast if detected by a lock file.

- [x] **Migration/purge policy**
  - Dev data purge is never silent.
  - If old relational state or incompatible semantic store state is detected, startup fails with explicit remediation instructions and a backup/export command path.
  - No automatic destructive migration in Wave 2.

- [x] **Test fixture persistence root**
  - Tests use JUnit temp directories / generated temp roots only.
  - Tests must assert restart persistence by closing and reopening the semantic store.

## Wave 2B implementation requirements copied from decisions

- [ ] Add configuration properties for semantic store dataset path and lock path.
- [ ] Add named graph constants for all graph URNs above.
- [ ] Add tests for restart persistence of users, connection profiles, metadata imports, VDB working state, snapshots, and operations.
- [ ] Add startup guard for old relational state/incompatible semantic store state.
- [ ] Add secret-reference model before moving IBM i profile passwords.
- [ ] Remove H2/JPA/Flyway only after semantic replacements and restart tests exist.

## Acceptance

- [x] Decision outcomes are copied into Wave 2B implementation tasks.
- [x] Contracts/evidence identify which persistence formats are semantic canonical state.
- [x] Restart-persistence tests are specified before implementation.
