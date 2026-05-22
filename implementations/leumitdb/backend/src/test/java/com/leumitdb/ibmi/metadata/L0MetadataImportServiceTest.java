package com.leumitdb.ibmi.metadata;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.catalog.MetadataCatalogRepository;
import com.leumitdb.catalog.MetadataSetInputDraft;
import com.leumitdb.catalog.MetadataSetInputRow;
import com.leumitdb.catalog.MetadataSetKind;
import com.leumitdb.catalog.MetadataSetRow;
import com.leumitdb.catalog.relationships.L0RelationshipRepository;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.semantic.store.InMemoryDatasetProvider;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class L0MetadataImportServiceTest {

    private static final String SET_TYPE = SemanticRecordStore.NS + "MetadataSet";
    private static final String INPUT_TYPE = SemanticRecordStore.NS + "MetadataSetInput";
    private static final String RELATION_TYPE = SemanticRecordStore.NS + "L0Relation";
    private static final String COLUMN_TYPE = SemanticRecordStore.NS + "L0Column";

    private SemanticRecordStore records;
    private FixtureQsys2MetadataClient metadataClient;
    private L0MetadataImportService importService;
    private UUID namedSetId;

    @BeforeEach
    void setUp() {
        records = new SemanticRecordStore(new DatasetTransactionTemplate(new InMemoryDatasetProvider()), new ObjectMapper().findAndRegisterModules());
        metadataClient = new FixtureQsys2MetadataClient();
        importService = new L0MetadataImportService(new L0MetadataCatalogStore(records), metadataClient);
        namedSetId = insertNamedSet("SET_A");
    }

    @Test
    void importsSqlViewAndReferencedBaseTableIntoSemanticStore() {
        MetadataInput input = insertInput("LDBFIX", "ACTIVE_CUSTOMER_VIEW");

        L0ImportResult result = importService.importInput(null, input, ImportOptions.defaults());

        assertThat(result.status()).isEqualTo(L0ImportStatus.IMPORTED);
        assertThat(relation("LDBFIX", "ACTIVE_CUSTOMER_VIEW")).isPresent();
        assertThat(relation("LDBFIX", "SQL_CUSTOMER")).isPresent();
        assertThat(columnTypes(result.targetRelationId())).contains("INTEGER", "VARCHAR", "CHAR");
        assertThat(inputStatus(input.id())).isEqualTo("IMPORTED");
    }

    @Test
    void refreshUpdatesExistingGlobalRelationInPlace() {
        MetadataInput input = insertInput("LDBFIX", "SQL_CUSTOMER");
        UUID firstRelationId = importService.importInput(null, input, ImportOptions.defaults()).targetRelationId();
        metadataClient.sqlCustomerColumns = List.of(
                column("CUSTOMER_ID", "INTEGER", 1),
                column("CUSTOMER_NAME", "VARCHAR", 2),
                column("STATUS", "CHAR", 3),
                column("SEGMENT", "VARCHAR", 4));

        L0ImportResult refreshed = importService.importInput(null, input, ImportOptions.defaults());

        assertThat(refreshed.targetRelationId()).isEqualTo(firstRelationId);
        assertThat(columnTypes(firstRelationId)).containsExactlyInAnyOrder("INTEGER", "VARCHAR", "CHAR", "VARCHAR");
        assertThat(relation("LDBFIX", "SQL_CUSTOMER").orElseThrow().generation()).isEqualTo(2L);
    }

    @Test
    void missingFixtureIsReportedWithoutCreatingRelation() {
        MetadataInput input = insertInput("LDBFIX", "MISSING_OBJECT");

        L0ImportResult result = importService.importInput(null, input, ImportOptions.defaults());

        assertThat(result.status()).isEqualTo(L0ImportStatus.MISSING);
        assertThat(result.diagnosticCode()).isEqualTo("TARGET_NOT_FOUND");
        assertThat(relation("LDBFIX", "MISSING_OBJECT")).isEmpty();
        assertThat(inputStatus(input.id())).isEqualTo("MISSING");
    }

    @Test
    void qsys2FailureMarksFailedAndLeavesPriorMetadataIntact() {
        MetadataInput input = insertInput("LDBFIX", "SQL_CUSTOMER");
        UUID relationId = importService.importInput(null, input, ImportOptions.defaults()).targetRelationId();
        List<String> originalTypes = columnTypes(relationId);
        metadataClient.failResolving = true;

        L0ImportResult failed = importService.importInput(null, input, ImportOptions.defaults());

        assertThat(failed.status()).isEqualTo(L0ImportStatus.FAILED);
        assertThat(failed.diagnosticCode()).isEqualTo("QSYS2_DISCOVERY_FAILED");
        assertThat(failed.message()).doesNotContain("password", "secret");
        assertThat(columnTypes(relationId)).isEqualTo(originalTypes);
        assertThat(inputStatus(input.id())).isEqualTo("FAILED");
    }

    private UUID insertNamedSet(String name) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        records.save(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, id,
                new MetadataSetRow(id, MetadataSetKind.NAMED, name, name, null, now, now));
        return id;
    }

    private MetadataInput insertInput(String sqlSchema, String sqlName) {
        MetadataSetInputRow row = new MetadataCatalogRepository(records).replaceInputs(
                namedSetId,
                List.of(new MetadataSetInputDraft(sqlSchema, sqlName, true, true))).getFirst();
        return new MetadataInput(row.id(), row.setId(), row.sqlSchema(), row.sqlName());
    }

    private Optional<MetadataCatalogRepository.RelationRow> relation(String schema, String name) {
        String stableKey = "RELATION:" + schema + "." + name;
        return records.findFirst(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, MetadataCatalogRepository.RelationRow.class,
                row -> row.stableKey().equals(stableKey));
    }

    private List<String> columnTypes(UUID relationId) {
        return records.list(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, L0RelationshipRepository.ColumnRow.class).stream()
                .filter(column -> relationId.equals(column.relationId()))
                .map(L0RelationshipRepository.ColumnRow::sourceSqlTypeName)
                .toList();
    }

    private String inputStatus(UUID inputId) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, inputId, MetadataSetInputRow.class).orElseThrow().lastStatus();
    }

    private static ColumnMetadata column(String name, String type, int ordinal) {
        return new ColumnMetadata(name, name, ordinal, type, null, null, null, null, true, false, null);
    }

    private static final class FixtureQsys2MetadataClient implements Qsys2MetadataClient {
        private boolean failResolving;
        private List<ColumnMetadata> sqlCustomerColumns = List.of(
                column("CUSTOMER_ID", "INTEGER", 1),
                column("CUSTOMER_NAME", "VARCHAR", 2),
                column("STATUS", "CHAR", 3));

        @Override
        public Optional<ResolvedSqlObject> resolveTarget(Connection connection, SqlName name) throws SQLException {
            if (failResolving) {
                throw new SQLException("boom");
            }
            return switch (name.qualifiedName()) {
                case "LDBFIX.ACTIVE_CUSTOMER_VIEW" -> Optional.of(ResolvedSqlObject.sqlView(name));
                case "LDBFIX.SQL_CUSTOMER" -> Optional.of(ResolvedSqlObject.sqlTable(name));
                default -> Optional.empty();
            };
        }

        @Override
        public List<ColumnMetadata> loadColumns(Connection connection, SqlName name) {
            if (name.qualifiedName().equals("LDBFIX.ACTIVE_CUSTOMER_VIEW")) {
                return List.of(column("CUSTOMER_ID", "INTEGER", 1), column("CUSTOMER_NAME", "VARCHAR", 2), column("STATUS", "CHAR", 3));
            }
            return sqlCustomerColumns;
        }

        @Override
        public List<IndexMetadata> loadSqlIndexesForBase(Connection connection, SqlName baseName) { return List.of(); }

        @Override
        public Optional<IndexMetadata> loadSqlIndexByName(Connection connection, SqlName indexName) { return Optional.empty(); }

        @Override
        public List<KeyMetadata> loadIndexKeys(Connection connection, SqlName indexName) { return List.of(); }

        @Override
        public List<DependencyMetadata> loadViewDependencies(Connection connection, SqlName viewName) {
            return viewName.qualifiedName().equals("LDBFIX.ACTIVE_CUSTOMER_VIEW")
                    ? List.of(new DependencyMetadata(SqlName.of("LDBFIX", "SQL_CUSTOMER"), "VIEW"))
                    : List.of();
        }
    }
}
