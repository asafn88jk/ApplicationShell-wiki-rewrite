# JETv3 Backend Remap Migration Plan for LeumitDB

Created: 2026-05-22 01:36 IDT
Scope: **backend only**
Reference repo: `materials/repos/JETv3` → `/home/anahum/git/JETv3`
Target repo: `[[implementations/leumitdb]]`
Constraint: JETv3 uses a JT400 sidecar; LeumitDB uses **direct JT400 + Calcite + Avatica**. Do not port sidecar runtime semantics as product architecture.

> Goal: reuse/copy/adapt as much proven JETv3 backend logic as possible into LeumitDB, replacing the current hollow/procedural backend pieces with real L0/L1/VDB/semantic behavior while keeping LeumitDB's direct JT400 runtime, SQL/Flyway persistence, and Avatica exposure.

---

## 1. Processed material log

### 1.1 Subagents used

- [x] Backend inventory agent: full JETv3 backend module scan and LeumitDB comparison.
- [x] Semantic/persistence agent: Jena, SHACL, Turtle, JSON stores, L0/L1 semantic model.
- [x] JT400 sidecar remap agent: sidecar-to-direct-JT400 boundary analysis.
- [x] Calcite/Avatica agent: VDB, Calcite, L1/L2, SQL emission, Avatica runtime comparison.
- [x] QA/test-contract agent: test inventory, acceptance gates, missing LeumitDB coverage.
- [x] Main orchestrator local scan: backend directories, poms, test lists, key LeumitDB files.

### 1.2 JETv3 backend material processed

- [x] `/home/anahum/git/JETv3/backend/app/**`
  - Spring app/controllers/config/runtime wiring/contracts/migrations.
  - Key files:
    - `backend/app/src/main/java/com/jet/v3/app/api/IbmiCalciteController.java`
    - `backend/app/src/main/java/com/jet/v3/app/api/IbmiL1ProjectionController.java`
    - `backend/app/src/main/java/com/jet/v3/app/api/IbmiController.java`
    - `backend/app/src/main/java/com/jet/v3/app/config/JetV3RuntimeConfiguration.java`
    - `backend/app/src/main/java/com/jet/v3/app/graph/IbmiSemanticDependencyProjectionCoordinator.java`
    - `backend/app/src/main/java/com/jet/v3/app/graph/JsonSemanticProjectionStatusStore.java`
    - `backend/app/src/main/resources/contracts/ibmi/*.schema.json`
    - `backend/app/src/main/resources/migrations/ibmi/*.json`
- [x] `/home/anahum/git/JETv3/backend/ibmi/**`
  - IBM i domain, sidecar seams, JSON stores, L0 catalog, L1/L2 Calcite, validation, SQL emission.
  - 361+ main Java files sampled/inventoried.
  - 17 Calcite test files, broader IBM i tests inventoried.
- [x] `/home/anahum/git/JETv3/backend/semantic-jena/**`
  - Jena/TDB2, SHACL, Turtle/TriG resources, semantic store/update/query/impact/staging.
  - 94+ main Java files and resources inventoried.
- [x] `/home/anahum/git/JETv3/backend/projection/**`
  - Database graph/projection models and semantic projection compiler.
- [x] `/home/anahum/git/JETv3/backend/shared-contracts/**`
  - JSON schema registry/validation/migration seam.
- [x] `/home/anahum/git/JETv3/backend/ingestion/**`, `/evidence/**`, `/retrieval-lucene/**`, `/review/**`
  - Inventoried as backend domain edges; deferred from first migration wave unless LeumitDB scope expands.
- [x] `/home/anahum/git/JETv3/packages/ibmi-sidecar/java/sidecar/**`
  - Processed because JETv3 backend calls it and it contains direct JT400 logic hidden behind sidecar HTTP.
  - High-value direct-JT400 material found in sidecar package.
- [x] `/home/anahum/git/JETv3/docs/agent-runs/*l1*`, `*calcite*`, `*ibmi*`
- [x] `/home/anahum/git/JETv3/.hermes/plans/*l1*`

### 1.3 LeumitDB backend material compared

- [x] `[[implementations/leumitdb/backend/pom.xml]]`
- [x] `[[implementations/leumitdb/backend/src/main/resources/application.yml]]`
- [x] `[[implementations/leumitdb/backend/src/main/resources/db/migration/V003__metadata_catalog.sql]]`
- [x] `[[implementations/leumitdb/backend/src/main/resources/db/migration/V004__vdb_model.sql]]`
- [x] `[[implementations/leumitdb/backend/src/main/resources/db/migration/V005__l0_relationships.sql]]`
- [x] `[[implementations/leumitdb/backend/src/main/resources/db/migration/V006__compiled_vdb_artifacts.sql]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfile.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/runtime/RuntimeConnectionService.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/runtime/Jt400RuntimeConnectionTester.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/Jt400MetadataConnectionFactory.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/JdbcQsys2MetadataClient.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/L0MetadataImportService.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/L0MetadataCatalogStore.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/VirtualDatabaseService.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/compile/VirtualDatabaseCompiler.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/compile/CompiledVdbArtifactRepository.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/model/CompiledVirtualDatabase.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/runtime/LeumitDbCalciteRuntimeFactory.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/runtime/PublishedVdbTable.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaServer.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/avatica/LeumitDbAuthenticatingAvaticaHandler.java]]`
- [x] `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/avatica/PublishedVdbConnectionResolver.java]]`

---

## 2. Strategic decision record

### 2.1 Keep from LeumitDB

- [x] Direct JT400 connection/profile/encrypted password model.
- [x] SQL/Flyway/JPA/JdbcTemplate persistence as authoritative state.
- [x] Existing Avatica server/auth/path/published VDB resolver.
- [x] Current `CompiledVirtualDatabase` artifact shape unless JET logic proves a required missing field.
- [x] Current `/api/leumitdb/**` identity; do not copy JET app endpoint paths directly.

### 2.2 Copy/adapt from JETv3

- [ ] Semantic Jena bounded context: dataset providers, SHACL validators, Turtle resources, dependency/impact services.
- [ ] L1 model records, validators, SQL emitters, proposal services.
- [ ] Calcite SQL safety policy and diagnostics.
- [ ] IBM i DDS/QSYS2 metadata fidelity logic.
- [ ] Direct JT400 sidecar-internal DDS/query utilities, without sidecar runtime.
- [ ] Contract/schema validation if useful for API DTO and no-secret gates.

### 2.3 Do not port

- [ ] JET sidecar runtime lifecycle, leases, sidecar status, registry, sidecar health endpoints.
- [ ] JET JSON stores as production durable persistence.
- [ ] JET app bootstrap/controllers as-is.
- [ ] JET `target/**` outputs except as converted test fixtures.
- [ ] In-memory services as production paths.
- [ ] Frontend material.

---

## 3. Current LeumitDB backend failures to replace

- [ ] `application.yml` defaults to `jdbc:h2:mem:leumitdb`, causing restart data loss.
- [ ] No Jena dependencies in implementation backend.
- [ ] No SHACL/Turtle semantic validation in implementation backend.
- [ ] No semantic dependency projection for L0→L1→L2/VDB.
- [ ] `VirtualDatabaseCompiler` is procedural and shallow compared to JET L1/L2 authoring model.
- [ ] `PublishedVdbTable.scan()` returns `Linq4j.emptyEnumerable()`; Avatica can expose metadata but not real data.
- [ ] L1 projection proposal/add flow is missing.
- [ ] L1 validation depth is missing: duplicate publication names/columns, inactive L0, source-outside-area, unsupported DDS fail-fast.
- [ ] Calcite SQL safety gate is missing.
- [ ] Current L0 `calciteType()` mapping is too simple; DDS/QSYS2 typing must be lifted from JET.
- [ ] No contract-pack executable validation comparable to JETv3.

---

## 4. Copy/adapt/drop map

### 4.1 Copy near-verbatim with package/import rewrite

Use package rewrite:

```text
com.jet.v3 -> com.leumitdb
```

Also replace Jackson 3 imports:

```text
tools.jackson.* -> com.fasterxml.jackson.*
```

#### Semantic Jena core

- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/model/**` → `backend/src/main/java/com/leumitdb/semantic/jena/model/**`
- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/domain/model/**` → `.../semantic/jena/domain/model/**`
- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/store/**` → `.../semantic/jena/store/**`
- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/update/**` → `.../semantic/jena/update/**`
- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/query/**` → `.../semantic/jena/query/**`
- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/validation/**` → `.../semantic/jena/validation/**`
- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/staging/**` → `.../semantic/jena/staging/**`
- [ ] Copy `backend/semantic-jena/src/main/java/com/jet/v3/semantic/jena/impact/**` → `.../semantic/jena/impact/**`

Key copied classes:

- [ ] `DatasetProvider`
- [ ] `InMemoryDatasetProvider`
- [ ] `Tdb2DatasetProvider`
- [ ] `DatasetTransactionTemplate`
- [ ] `DatasetBootstrapService`
- [ ] `DatasetHealthService`
- [ ] `ShaclShapeLoader`
- [ ] `ShaclValidationService`
- [ ] `CandidateShaclValidator`
- [ ] `PromotionShaclValidator`
- [ ] `SemanticValidationReportMapper`
- [ ] `SemanticDependencyProjectionService`
- [ ] `SemanticImpactQueryService`
- [ ] `CandidateGraphStagingService`
- [ ] `SemanticQueryService`
- [ ] `SemanticObjectWriter`
- [ ] `CandidateClaimWriter`
- [ ] `ProvenanceWriter`
- [ ] `ContradictionWriter`

#### L1 model and validation

Preferred target package: `com.leumitdb.vdb.l1.*` for product fit. If mechanical copy needs lower risk, use `com.leumitdb.ibmi.calcite.l1.*` first, then refactor.

- [ ] Copy `backend/ibmi/src/main/java/com/jet/v3/ibmi/calcite/l1/model/**` → `com/leumitdb/vdb/l1/model/**`
- [ ] Copy `backend/ibmi/src/main/java/com/jet/v3/ibmi/calcite/l1/validate/**` → `com/leumitdb/vdb/l1/validate/**`
- [ ] Copy `backend/ibmi/src/main/java/com/jet/v3/ibmi/calcite/l1/api/**` → `com/leumitdb/vdb/l1/api/**`
- [ ] Copy `L1ExpressionSqlEmitter` → `com.leumitdb.vdb.l1.sql`
- [ ] Copy/adapt `L1ProjectionSqlEmitter` → `com.leumitdb.vdb.l1.sql`

#### Pure utilities

- [ ] Copy `QuerySafetyPolicy` → `com.leumitdb.calcite.validate` or `com.leumitdb.vdb.query`
- [ ] Copy `QuerySafetyException` → same package.
- [ ] Copy/adapt `CalciteDiagnosticMapper` → `com.leumitdb.calcite.validate`
- [ ] Copy/adapt `CalciteResolvedObjectCollector` → temporary `com.leumitdb.calcite.validate`, replacing later with real Calcite validator.
- [ ] Copy/adapt `IbmiIdentifierNormalizer` → `com.leumitdb.calcite.naming`
- [ ] Copy/adapt `IbmiSqlTypeMapper` → `com.leumitdb.ibmi.metadata`
- [ ] Copy/adapt `IbmiDdsSqlTypeMapper` → `com.leumitdb.ibmi.metadata`

#### Direct JT400 logic hidden in JET sidecar

From `/home/anahum/git/JETv3/packages/ibmi-sidecar/java/sidecar/**`:

- [ ] Copy/adapt `metadata/DescribeDdsFieldsCommand.java` → `com.leumitdb.ibmi.metadata.dds.DirectDdsFieldDescriptionService`
- [ ] Copy/adapt `metadata/DdsFieldDescriptionDto.java` → `com.leumitdb.ibmi.metadata.dds.DdsFieldDescription`
- [ ] Copy/adapt `metadata/RecordMetadataService.java` selected methods:
  - [ ] QDBRTVFD invocation/parsing
  - [ ] related file discovery SQL
  - [ ] based-on file parsing
  - [ ] catalog text repair
  - [ ] record metadata assembly logic, mapped to Leumit L0 rows
- [ ] Copy `query/SelectStatementValidator.java` → `com.leumitdb.ibmi.query`
- [ ] Copy/adapt `query/QueryParamBinder.java` → `com.leumitdb.ibmi.query`
- [ ] Adapt `query/SelectQueryService.java` → direct JDBC execution through Leumit runtime profile.
- [ ] Optional: copy/adapt `text/ResponseStringSanitizer.java`
- [ ] Optional: copy/adapt `bidi/BidiStringTransformer.java` if Hebrew/bidi row output is in scope.

### 4.2 Adapt, not verbatim

- [ ] `L1ProjectionProposalServiceImpl`
  - JET source: `IbmiL0CatalogService`, `L0MetadataSnapshot`, `L0CatalogObject`, `IbmiField`, `IbmiIndex`.
  - Leumit target: read `l0_relation`, `l0_column`, `l0_access_path`, `l0_access_path_key_part`, `l0_relationship`.
- [ ] `L1RecordFileResolver`
  - Adapt to Leumit normalized L0 identities and SQL schema/name.
- [ ] `L1SourceIdentityMapper`
  - Preserve IBM i name normalization, adapt UUID row identity.
- [ ] `L1AreaServiceImpl`
  - Map `L1Area` to `vdb_schema` or explicit new tables.
- [ ] `DefaultL1ProjectionDefinitionService`
  - Merge into `VirtualDatabaseService` / new `L1AuthoringService`.
- [ ] `L1CalciteEmissionServiceImpl`
  - Use `compiled_vdb_artifact` instead of filesystem emission registry.
- [ ] `IbmiCalciteModelGenerator`, `IbmiL1ProjectionGenerator`, `IbmiL2ProjectionGenerator`, `IbmiL2ViewModelGenerator`, `IbmiRelationshipModelMapper`
  - Adapt output into `CompiledVirtualDatabase`.
- [ ] `DefaultIbmiCalciteAuthoringService`
  - Use behavior only; persistence/API maps to Leumit VDB model.
- [ ] `IbmiCalciteController`, `IbmiL1ProjectionController`
  - Port behavior to Leumit `/api/leumitdb/vdb/**`; do not copy endpoint paths.
- [ ] JSON stores (`JsonCalcite*Store`, `JsonL1*Store`, `JsonIbmi*Store`)
  - Use as behavior/test reference; convert to SQL repositories.

### 4.3 Drop/do not port

- [ ] `IbmiSidecarRuntimeService`
- [ ] `ManagedIbmiSidecarGateway`
- [ ] `InMemoryIbmiSidecarGateway`
- [ ] `InMemoryIbmiSidecarRuntimeService`
- [ ] `IbmiSidecarGateway`
- [ ] `IbmiSidecarLease`
- [ ] `IbmiSidecarStatus`
- [ ] `SidecarConnectionProfile`
- [ ] `CanonicalSidecarProfileMapper`
- [ ] `JetV3Application`
- [ ] Spring Modulith config/tests unless intentionally introduced to LeumitDB.

---

## 5. Concept remapping table

| JETv3 | LeumitDB |
|---|---|
| `CalciteAuthoringContext` | `virtual_database` |
| `contextId` string slug | `virtual_database.id` UUID + `name` slug/display |
| `defaultSchema` | first/default `vdb_schema.schema_name` or explicit default schema column |
| `L0CatalogContext` | current/global L0 metadata tables |
| `L0CatalogObject` | `l0_relation` |
| `L0MetadataSnapshot` | snapshot/import generation across `l0_*` tables |
| `IbmiField` | `l0_column` |
| `IbmiIndex`/access path | `l0_access_path`, `l0_access_path_key_part` |
| `L1Area` | `vdb_schema` or new `vdb_l1_area` |
| `L1Area.publicationSchemaName` | `vdb_schema.schema_name` |
| `L1ProjectionDefinition` | `vdb_sql_object` where `model_layer='L1'` |
| `L1ProjectionDefinition.publicationName` | `vdb_sql_object.object_name` |
| `L1ProjectionSourceRef` | `vdb_sql_object.source_relation_id` for single source; `vdb_object_source_ref` for multi-source |
| `L1ProjectionFieldDefinition` | `vdb_field_mapping` |
| `L1FieldSourceRef` | `vdb_field_mapping.source_column_id` + source ref if multi-source |
| `selectedAccessPaths` | `vdb_object_access_path_ref` to `l0_access_path` |
| `CalciteViewDefinition` | `vdb_sql_object` where `model_layer in ('L2','L3')` and `calcite_sql` set |
| `CalciteSavedQuery` | new `vdb_saved_query` table if in scope |
| `CalciteQueryRun` | new `vdb_query_run` table if in scope |
| `generated-model.json` | `compiled_vdb_artifact.artifact_json` |
| JET emission registry | compiled artifact metadata + optional diagnostic/artifact detail tables |
| JET `previewSql()` | Leumit VDB endpoint/service for generated L1 SQL preview |
| JET `validateQuery()` | Leumit Calcite SQL validation service |
| JET sidecar `/select` | Leumit direct JDBC select via active runtime profile |
| JET sidecar `/dds-fields` | Leumit direct QDBRTVFD/JT400 DDS service |
| JET sidecar status/lease | No product equivalent; active runtime state and diagnostics only |

---

## 6. Dependency/resource migration tasks

### 6.1 Maven dependencies

- [ ] Add Jena dependencies to `[[implementations/leumitdb/backend/pom.xml]]`:
  - [ ] `org.apache.jena:jena-arq:6.0.0`
  - [ ] `org.apache.jena:jena-tdb2:6.0.0`
  - [ ] `org.apache.jena:jena-rdfconnection:6.0.0`
  - [ ] `org.apache.jena:jena-shacl:6.0.0`
- [ ] Add `com.networknt:json-schema-validator:3.0.1` only if contract-pack runtime validation is adopted.
- [ ] Do not blindly upgrade Calcite from Leumit `1.37.0` to JET `1.41.0`; first port safety/parser logic against existing version.
- [ ] Keep existing JT400/Avatica dependencies.

### 6.2 Resources

- [ ] Copy/adapt SHACL/Turtle resources:
  - [ ] `semantic-jena/src/main/resources/shacl/semantic-shapes.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/candidate-shapes.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/canonical-shapes.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/dependency-impact.shacl.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/domain-entity.shacl.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/domain-oracle-answer.shacl.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/domain-process.shacl.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/domain-rule.shacl.ttl`
  - [ ] `semantic-jena/src/main/resources/shapes/domain-state-transition.shacl.ttl`
- [ ] Decide ontology IRI policy before creating data:
  - [ ] Option A: preserve `https://jet.local/...` for compatibility.
  - [ ] Option B: rewrite to `https://leumitdb.local/...` before production data. **Recommended.**
- [ ] Copy test fixtures:
  - [ ] `semantic-jena/src/test/resources/semantic/samples/*.ttl`
  - [ ] `semantic-jena/src/test/resources/semantic/samples/*.trig`
  - [ ] `projection/src/test/resources/semantic-projection/database-graph.semantic.trig`
  - [ ] `ibmi/src/test/resources/l1/pf-150-fields-50-lfs-50-ixs.json`
- [ ] Optionally copy contract schemas:
  - [ ] `app/src/main/resources/contracts/ibmi/ibmi-calcite-*.schema.json`
  - [ ] `app/src/main/resources/contracts/ibmi/ibmi-l1-projection-definition.schema.json`

---

## 7. Database/Flyway plan

LeumitDB currently lacks first-class L1 source/access-path/query-run authoring tables.

### Option A — extend current VDB tables (**recommended first**)

- [ ] Add `vdb_object_source_ref`:
  - [ ] `id uuid primary key`
  - [ ] `object_id uuid not null references vdb_sql_object(id) on delete cascade`
  - [ ] `source_relation_id uuid not null references l0_relation(id)`
  - [ ] `alias varchar(128)`
  - [ ] `ordinal_position integer not null`
  - [ ] unique `(object_id, source_relation_id)`
- [ ] Add `vdb_object_access_path_ref`:
  - [ ] `id uuid primary key`
  - [ ] `object_id uuid not null references vdb_sql_object(id) on delete cascade`
  - [ ] `access_path_id uuid not null references l0_access_path(id)`
  - [ ] unique `(object_id, access_path_id)`
- [ ] Add optional `vdb_validation_diagnostic`:
  - [ ] `id uuid primary key`
  - [ ] `virtual_database_id uuid not null`
  - [ ] `object_id uuid null`
  - [ ] `severity varchar(16)`
  - [ ] `code varchar(128)`
  - [ ] `message varchar(2000)`
  - [ ] `path varchar(512)`
- [ ] Add optional `vdb_saved_query` and `vdb_query_run` if Calcite saved query UI/API remains in scope.
- [ ] Keep existing `vdb_schema`, `vdb_sql_object`, `vdb_field_mapping`, `compiled_vdb_artifact`, `published_vdb_artifact`.

### Option B — separate authoring tables

- [ ] Add `vdb_l1_area`
- [ ] Add `vdb_l1_projection`
- [ ] Add `vdb_l1_projection_source`
- [ ] Add `vdb_l1_projection_field`
- [ ] Add `vdb_l1_projection_access_path`

Use only if current VDB schema cannot express JET L1 semantics cleanly.

---

## 8. Implementation waves

### Wave 0 — Hard backend truth gates

- [ ] Add a failing test proving `PublishedVdbTable.scan()` must not return empty for a fixture-backed published VDB.
- [ ] Add a failing test proving restart persistence for users/profiles/L0/VDB in normal dev mode.
- [ ] Add architecture/policy test forbidding `jdbc:h2:mem:leumitdb` as default non-test datasource.
- [ ] Add test ensuring no `sidecar` package/class is introduced under Leumit production runtime except explicit negative/reference tests.
- [ ] Add test proving no frontend/mock endpoint can claim VDB publish without compiled artifact.

### Wave 1 — Direct JT400 metadata fidelity from JET sidecar internals

- [ ] Port `SelectStatementValidator` and tests.
- [ ] Port `QueryParamBinder` and tests.
- [ ] Port/adapt `DescribeDdsFieldsCommand` into direct Leumit DDS service.
- [ ] Port/adapt `DdsFieldDescriptionDto` as `DdsFieldDescription`.
- [ ] Port based-on parsing/catalog text repair from `RecordMetadataService`.
- [ ] Extend `JdbcQsys2MetadataClient` with JET missing fields where Leumit schema needs them.
- [ ] Extend `L0MetadataCatalogStore` to persist DDS/QSYS2 facts with correct types.
- [ ] Port `Qsys2CatalogRowMapperTest` behavior.
- [ ] Port `IbmiDdsSqlTypeMapperTest` behavior.
- [ ] Port `IbmiFieldFactMergerTest` behavior.
- [ ] Add direct JT400 redaction tests: no decrypted password/JDBC props in logs/errors.

### Wave 2 — Calcite SQL safety and diagnostics

- [ ] Copy/adapt `QuerySafetyPolicy` and `QuerySafetyException`.
- [ ] Port `QuerySafetyPolicyTest`:
  - [ ] reject DML
  - [ ] reject DDL
  - [ ] reject multiple statements
  - [ ] reject DML inside CTE
  - [ ] allow read-only CTE
  - [ ] clamp/enforce limits
- [ ] Copy/adapt `CalciteDiagnosticMapper`.
- [ ] Add Leumit service for validating saved/derived SQL before persistence and compile.
- [ ] Wire validation into `VirtualDatabaseService` and compile path.

### Wave 3 — L1 model, validation, and SQL emission

- [ ] Copy L1 model records.
- [ ] Copy/adapt L1 validators.
- [ ] Copy/adapt `L1ExpressionSqlEmitter`.
- [ ] Copy/adapt `L1ProjectionSqlEmitter`.
- [ ] Port `L1ProjectionDefinitionJsonTest`.
- [ ] Port `L1AreaValidatorTest`, reconciling JET recordFiles mismatch.
- [ ] Port `L1ProjectionValidatorTest`.
- [ ] Port `L1ExpressionSqlEmitterTest`.
- [ ] Port `L1ProjectionSqlEmitterTest`.
- [ ] Add Leumit-native tests using current relational L0 fixture rows.
- [ ] Ensure L1 empty authoring model is valid.
- [ ] Ensure no synthetic/default L1 appears automatically.

### Wave 4 — L1 proposal/add flow over Leumit L0 tables

- [ ] Implement Leumit `L1ProjectionProposalService` backed by `l0_relation`, `l0_column`, `l0_access_path`.
- [ ] Adapt `L1RecordFileResolver` to Leumit L0 identifiers.
- [ ] Adapt `L1SourceIdentityMapper` to UUID row identities.
- [ ] Add API endpoint under `/api/leumitdb/vdb/{id}/l1/proposals` or equivalent.
- [ ] Add API endpoint to apply/add projection from proposal.
- [ ] Port `L1ProjectionProposalServiceImplTest`.
- [ ] Port `L1RecordFileResolverTest`.
- [ ] Port `L1SourceIdentityMapperTest`.
- [ ] Add regression for IBM i object names with `#` and special publication normalization.
- [ ] Ensure proposal does not persist until explicitly applied.

### Wave 5 — Replace VDB compiler internals with JET-style authoring/emission

- [ ] Keep `CompiledVirtualDatabase` artifact envelope.
- [ ] Replace shallow row assembly in `VirtualDatabaseCompiler` with:
  - [ ] L1 projection validation
  - [ ] L1 SQL emission
  - [ ] L2/L3 read-only SQL validation
  - [ ] duplicate publication validation
  - [ ] source/access path membership validation
  - [ ] deterministic artifact generation
- [ ] Adapt `L1CalciteEmissionServiceImpl` behavior to `compiled_vdb_artifact`.
- [ ] Port `L1CalciteEmissionServiceTest` behavior:
  - [ ] per-area artifacts
  - [ ] duplicate publication detection
  - [ ] rollback on emission failure
  - [ ] fingerprint/registry semantics where applicable
- [ ] Port `CalciteBackendParadigmAlignmentTest` behavior:
  - [ ] no default L0 authoring context
  - [ ] empty L1 valid
  - [ ] generated model contains only selected L0 objects
  - [ ] contexts/VDBs isolate selected L0 objects
  - [ ] reject inactive/missing L0 source

### Wave 6 — Real Calcite/Avatica runtime data

- [ ] Replace `PublishedVdbTable.scan()` empty enumerable with real row source.
- [ ] For L1/source-backed tables, scan direct JT400 via active/published connection profile.
- [ ] For L2/L3 views, register Calcite views over L1 tables.
- [ ] Keep Avatica auth/path resolver.
- [ ] Add Avatica test that returns fixture rows, not only metadata.
- [ ] Ensure no hidden source/L0 tables are exposed unless explicitly published.
- [ ] Add query safety before Avatica/Calcite execution where applicable.

### Wave 7 — Semantic Jena/SHACL backend substrate

- [ ] Add Jena dependencies.
- [ ] Copy semantic Jena core packages.
- [ ] Copy/adapt SHACL/Turtle resources with chosen IRI policy.
- [ ] Port `DatasetBootstrapServiceTest`.
- [ ] Port `ShaclValidationServiceTest`.
- [ ] Port `PromotionShaclValidatorTest`.
- [ ] Port `DependencyImpactShaclTest`.
- [ ] Port `CandidateGraphStagingServiceTest`.
- [ ] Port `SemanticDependencyProjectionServiceTest`.
- [ ] Port `SemanticImpactQueryServiceTest`.
- [ ] Add Leumit projection service from L0/VDB rows into Jena named graphs.
- [ ] Project L0 relations, L1 objects, L2 views, saved queries, dependencies.
- [ ] Add delete-impact/blocker checks before destructive operations.

### Wave 8 — Contract and CI hardening

- [ ] Port/adapt `shared-contracts` schema validation if useful.
- [ ] Port `IbmiCoreJsonContractTest` behavior to Leumit API DTOs.
- [ ] Validate no password/ciphertext leakage in responses.
- [ ] Add generated DTO/schema examples as CI gate.
- [ ] Add backend acceptance flow:
  - [ ] import L0 fixture
  - [ ] create VDB
  - [ ] add L1 projection
  - [ ] save edit
  - [ ] compile
  - [ ] publish
  - [ ] Avatica query returns rows
  - [ ] dependency/delete-impact check works
- [ ] Add optional real JT400 smoke profile guarded by env vars.

---

## 9. Test port matrix

### P0 tests

- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/CalciteBackendParadigmAlignmentTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/impl/L1ProjectionProposalServiceImplTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/impl/L1RecordFileResolverTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/impl/L1SourceIdentityMapperTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/validate/L1ProjectionValidatorTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/validate/L1AreaValidatorTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/model/L1ProjectionDefinitionJsonTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/sql/L1ProjectionSqlEmitterTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/sql/L1ExpressionSqlEmitterTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/l1/sql/L1CalciteEmissionServiceTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/execute/QuerySafetyPolicyTest.java`
- [ ] `backend/app/src/test/java/com/jet/v3/app/graph/IbmiSemanticDependencyProjectionCoordinatorTest.java`
- [ ] `backend/semantic-jena/src/test/java/com/jet/v3/semantic/jena/impact/SemanticImpactQueryServiceTest.java`
- [ ] `backend/semantic-jena/src/test/java/com/jet/v3/semantic/jena/validation/DependencyImpactShaclTest.java`

### P1 tests

- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/catalog/Qsys2CatalogRowMapperTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/catalog/IbmiCatalogImporterTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/dds/IbmiDdsSqlTypeMapperTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/impl/IbmiFieldFactMergerTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/jt400/DefaultJt400RecordFormatServiceTest.java`
- [ ] `backend/ibmi/src/test/java/com/jet/v3/ibmi/text/DefaultIbmiTextCodecServiceTest.java`
- [ ] `backend/semantic-jena/src/test/java/com/jet/v3/semantic/jena/store/DatasetBootstrapServiceTest.java`
- [ ] `backend/semantic-jena/src/test/java/com/jet/v3/semantic/jena/validation/ShaclValidationServiceTest.java`
- [ ] `backend/semantic-jena/src/test/java/com/jet/v3/semantic/jena/validation/PromotionShaclValidatorTest.java`
- [ ] `backend/semantic-jena/src/test/java/com/jet/v3/semantic/jena/staging/CandidateGraphStagingServiceTest.java`
- [ ] `backend/semantic-jena/src/test/java/com/jet/v3/semantic/jena/impact/SemanticDependencyProjectionServiceTest.java`

### P2 tests

- [ ] `backend/app/src/test/java/com/jet/v3/app/IbmiCalciteControllerTest.java`
- [ ] `backend/app/src/test/java/com/jet/v3/app/IbmiL1ProjectionControllerTest.java`
- [ ] `backend/app/src/test/java/com/jet/v3/app/IbmiCoreJsonContractTest.java`
- [ ] `backend/shared-contracts/src/test/java/com/jet/v3/contracts/schema/*.java`
- [ ] `backend/projection/src/test/java/com/jet/v3/projection/SemanticProjectionCompilerTest.java`

---

## 10. Risks and mitigations

- [ ] **Risk: sidecar leakage.** Mitigation: forbid sidecar runtime classes in production Leumit packages; only copy sidecar-internal pure JT400 logic.
- [ ] **Risk: JSON-store leakage.** Mitigation: all production durable state remains SQL/Flyway; JSON stores become fixture/import/reference only.
- [ ] **Risk: ontology IRI drift.** Mitigation: choose LeumitDB IRI policy before first semantic data.
- [ ] **Risk: Jackson version mismatch.** Mitigation: mechanical import rewrite and tests.
- [ ] **Risk: Calcite version mismatch.** Mitigation: port tests before optional version upgrade.
- [ ] **Risk: Avatica metadata-only fake persists.** Mitigation: fixture-row Avatica test must fail until `PublishedVdbTable.scan()` returns real rows.
- [ ] **Risk: bad DDS/QSYS2 type mapping.** Mitigation: port DDS mapper/field merger tests before compiler changes.
- [ ] **Risk: direct JT400 credential leakage.** Mitigation: redaction tests and operation diagnostics review.
- [ ] **Risk: large import blocking server threads.** Mitigation: operation service/progress/cancellation before full-library import.
- [ ] **Risk: L1Area recordFiles inconsistency in JET.** Mitigation: treat current JET test intent as legacy; reconcile before porting validator behavior.

---

## 11. Definition of done

- [ ] Normal local dev data survives backend restart.
- [ ] Jena/SHACL/Turtle substrate exists in `[[implementations/leumitdb]]` and has passing tests.
- [ ] L0 import has DDS/QSYS2 fidelity from JET sidecar internals.
- [ ] L1 proposal/add flow exists and is backend-tested.
- [ ] VDB compile uses JET-style L1 validation/emission, not shallow procedural assembly.
- [ ] Publish is atomic and rollback-safe.
- [ ] Avatica query returns real fixture rows from a published VDB.
- [ ] Semantic dependency/impact graph can block destructive changes.
- [ ] Contract/DTO tests prevent password/ciphertext leakage.
- [ ] CI has gates for unit, persistence, semantic, API, Avatica, and optional real JT400 smoke.


---

## 11. Implementation log — backend wave 1 (2026-05-22 02:02 IDT)

### 11.1 Orchestration recovery

- [x] Original deep-subagent handles were lost during context compaction/interruption.
- [x] Filesystem audit confirmed contractor patches landed under `[[implementations/leumitdb/backend]]`.
- [x] Fresh review contractors were spawned over three bounded backend areas:
  - [x] SQL safety / IBM i query / type utilities.
  - [x] Semantic Jena/SHACL substrate.
  - [x] L1 model / validation / SQL emitter kernel.
- [x] Main orchestrator integrated reviewer findings and ran targeted Maven verification.

### 11.2 Landed backend-only modules

- [x] Added Calcite-backed query safety policy:
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/validate/QuerySafetyPolicy.java]]`
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/validate/QuerySafetyException.java]]`
  - `[[implementations/leumitdb/backend/src/test/java/com/leumitdb/calcite/validate/QuerySafetyPolicyTest.java]]`
- [x] Added direct-JDBC IBM i query utilities, no sidecar runtime:
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/query/SelectStatementValidator.java]]`
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/query/QueryParamBinder.java]]`
  - matching tests under `[[implementations/leumitdb/backend/src/test/java/com/leumitdb/ibmi/query]]`.
- [x] Added IBM i DDS/SQL type mapping utilities:
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/type]]`
  - matching tests under `[[implementations/leumitdb/backend/src/test/java/com/leumitdb/ibmi/metadata/type]]`.
- [x] Added minimal semantic Jena/SHACL substrate:
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/semantic]]`
  - `[[implementations/leumitdb/backend/src/main/resources/shacl/semantic-shapes.ttl]]`
  - matching tests under `[[implementations/leumitdb/backend/src/test/java/com/leumitdb/semantic]]`.
- [x] Added minimal L1 projection kernel:
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/l1/model]]`
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/l1/validate]]`
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/l1/sql]]`
  - matching tests under `[[implementations/leumitdb/backend/src/test/java/com/leumitdb/vdb/l1]]`.
- [x] Added Apache Jena dependencies to `[[implementations/leumitdb/backend/pom.xml]]`.

### 11.3 Reviewer findings handled in wave 1

- [x] Fixed `QueryParamBinderTest` null-list construction bug (`List.of(null, ...)` → null-capable list).
- [x] Hardened `SelectStatementValidator` beyond first-keyword checks:
  - [x] rejects DML in CTE-like text such as `WITH changed AS (DELETE ...) SELECT ...`.
  - [x] rejects `SELECT ... FOR UPDATE` / lock-style bypass via `UPDATE` keyword detection.
  - [x] allows one trailing statement terminator.
  - [x] rejects double semicolon / multiple statements.
  - [x] ignores semicolons and rejected words in comments/string literals where appropriate.
- [x] Hardened `QuerySafetyPolicy`:
  - [x] validates raw SQL before normalization so double-semicolon bypass is detected.
  - [x] keeps single trailing semicolon normalization.
  - [x] adds read-lock / rejected keyword coverage.
- [x] Hardened SHACL validation:
  - [x] rejects empty SHACL resource lists instead of silently conforming everything.
  - [x] removed non-idiomatic commit from Jena read transactions.

### 11.4 Verification performed

- [x] `mvn -f backend/pom.xml test -Dtest='QuerySafetyPolicyTest,IbmiDdsSqlTypeMapperTest,IbmiSqlTypeMapperTest,QueryParamBinderTest,SelectStatementValidatorTest,ShaclValidationServiceTest,L1ExpressionSqlEmitterTest,L1ProjectionSqlEmitterTest,L1ProjectionValidatorTest'`
  - Result: **PASS**, 38 tests, 0 failures, 0 errors.
- [x] Full backend test command was attempted:
  - `mvn -f backend/pom.xml test -DskipTests=false`
  - Result: **FAIL**, but first observed failures are pre-existing/global Spring test-context pollution, not new module compile failures:
    - missing/imported test class resources such as `com/leumitdb/commands/CommandRuntimeApiTest.class`, `RuntimeConnectionApiTest.class`, `IbmiConnectionProfileApiTest.class`, `OperationProgressApiTest.class`.
    - test-slice contexts missing expected beans such as `PasswordEncoder`, `ActiveRuntimeConnectionStore`, or repositories.
  - Action: record as separate test-harness repair item; do not mask backend wave verification.

### 11.5 Explicitly not done yet / next backend wave

- [ ] Integrate `QuerySafetyPolicy`/`SelectStatementValidator` into every production direct-query execution path; current wave adds the guardrails and tests but does not prove all runtime paths call them.
- [ ] Integrate L1 kernel into `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/compile/VirtualDatabaseCompiler.java]]`.
- [ ] Add adapter from Leumit SQL persistence (`vdb_sql_object`, `vdb_field_mapping`, `l0_*`) into `L1ProjectionDefinition`.
- [ ] Resolve L1 multi-source semantics before using emitter as canonical compile output:
  - [ ] select primary source deterministically by source usage, not list order.
  - [ ] reject or model multi-source projections without join/access-path semantics.
  - [ ] validate transform expression grammar/arity; do not allow raw unvalidated SQL fragments.
  - [ ] map artifact schema to publication schema/area, not source library.
- [ ] Replace `PublishedVdbTable.scan()` empty enumerable with real Calcite/direct-JT400 execution using compiled artifacts and safe query policy.
- [ ] Persist semantic graph/candidate/provenance data durably with SQL-backed/Jena-backed repository strategy; current substrate is in-memory only.
- [ ] Fix full Maven test harness pollution so `mvn -f backend/pom.xml test` is authoritative again.
- [ ] Address restart data loss by replacing `jdbc:h2:mem:leumitdb` default with durable dev profile or explicit ephemeral-test profile.

---

## 12. Implementation log — backend wave 2 partial (2026-05-22 02:08 IDT)

### 12.1 Runtime/Avatica data path

- [x] Replaced fake empty runtime table scan for source-backed published VDB tables.
- [x] Added package-private direct JT400 runtime connection factory:
  - `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/runtime/PublishedVdbJdbcConnectionFactory.java]]`
- [x] Updated `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/runtime/PublishedVdbTable.java]]`:
  - [x] builds quoted source-backed `SELECT` from compiled L1 source schema/table/columns.
  - [x] enforces `QuerySafetyPolicy` before opening JDBC.
  - [x] applies max rows and query timeout.
  - [x] materializes `Object[]` rows and closes `ResultSet` / `PreparedStatement` / `Connection`.
  - [x] sanitizes JDBC errors before surfacing runtime failure text.
- [x] Updated `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/calcite/runtime/LeumitDbCalciteRuntimeFactory.java]]` to pass Avatica runtime profile/password context into table scanners.
- [x] Added scanner tests:
  - `[[implementations/leumitdb/backend/src/test/java/com/leumitdb/calcite/runtime/PublishedVdbTableTest.java]]`

Caveat:

- [ ] Derived L2/L3 view execution is still not fully modeled. Correct path is separate Calcite view registration plus hidden dependency-table metadata filtering. Do **not** expose hidden L1/raw tables merely to make derived SQL work.

### 12.2 Compile-time SQL safety

- [x] Updated `[[implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/compile/VirtualDatabaseCompiler.java]]` to validate derived object `calciteSql` with `QuerySafetyPolicy` before artifact creation.
- [x] This prevents unsafe DML/DDL/multiple-statement SQL from entering compiled/published artifacts.

### 12.3 Restart data durability

- [x] Fixed runtime default data loss in `[[implementations/leumitdb/backend/src/main/resources/application.yml]]`:
  - from in-memory H2 `jdbc:h2:mem:leumitdb`
  - to env-overridable file-backed H2 `jdbc:h2:file:./backend/data/leumitdb`.
- [x] Preserved test isolation because `[[implementations/leumitdb/backend/src/test/resources/application.yml]]` still uses `jdbc:h2:mem:leumitdb_test`.
- [x] Added `backend/data/` to `[[implementations/leumitdb/.gitignore]]`.

### 12.4 Verification performed

- [x] `mvn -f implementations/leumitdb/backend/pom.xml test -Dtest='PublishedVdbTableTest,QuerySafetyPolicyTest,ShaclValidationServiceTest'`
  - Result: **PASS**, 15 tests.
- [x] `mvn -f implementations/leumitdb/backend/pom.xml test -Dtest='PublishedVdbTableTest,QuerySafetyPolicyTest,VirtualDatabaseCompiler*Test,VdbModelCompileServiceTest'`
  - Result: **PASS**, 16 tests.
- [x] Prior backend wave focused suite remains passing after runtime scanner work:
  - 40 tests, 0 failures, 0 errors.

### 12.5 L1 adapter decision

- [ ] Do not rush L1 adapter in this wave.
- [ ] Scout recommendation is sound: add a validation-only adapter before replacing compiler output.
- [ ] Required next implementation:
  - [ ] expose or colocate issue mapping because `VdbValidationIssue.error` and `VdbCompileIssue.error` are package-private.
  - [ ] inject adapter into `VirtualDatabaseService` and `VdbModelCompileService`.
  - [ ] validate only single-source, no-transform L1 drafts/persisted models.
  - [ ] skip relation/column missing cases already handled by existing validators.
  - [ ] add focused adapter tests before API tests, because full Spring test harness currently has unrelated pollution.
