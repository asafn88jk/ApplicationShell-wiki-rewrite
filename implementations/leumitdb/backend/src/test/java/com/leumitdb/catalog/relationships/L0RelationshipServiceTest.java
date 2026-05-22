package com.leumitdb.catalog.relationships;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.catalog.MetadataCatalogRepository;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.semantic.store.InMemoryDatasetProvider;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class L0RelationshipServiceTest {

    private static final String RELATION_TYPE = SemanticRecordStore.NS + "L0Relation";
    private static final String COLUMN_TYPE = SemanticRecordStore.NS + "L0Column";

    private SemanticRecordStore records;
    private L0RelationshipService service;

    @BeforeEach
    void setUp() {
        records = new SemanticRecordStore(new DatasetTransactionTemplate(new InMemoryDatasetProvider()), new ObjectMapper().findAndRegisterModules());
        service = new L0RelationshipService(new L0RelationshipRepository(records));
    }

    @Test
    void createsUuidOnlyRelationshipInSemanticStore() {
        UUID source = insertRelation("APP", "CLAIM_LINE");
        UUID target = insertRelation("APP", "CLAIM");
        UUID sourceClaimId = insertColumn(source, "INTEGER");
        UUID targetClaimId = insertColumn(target, "INTEGER");

        L0RelationshipSaveResult result = service.createRelationship(draft(source, target, pair(1, sourceClaimId, targetClaimId)));

        assertThat(result.status()).isEqualTo("SAVED");
        assertThat(result.issues()).isEmpty();
        assertThat(result.relationship().sourceObjectId()).isEqualTo(source);
        assertThat(result.relationship().targetObjectId()).isEqualTo(target);
        assertThat(result.relationship().columnPairs())
                .extracting(L0RelationshipSnapshot.ColumnPairSnapshot::sourceColumnId)
                .containsExactly(sourceClaimId);
        assertThat(service.getRelationship(result.relationship().id()))
                .usingRecursiveComparison()
                .isEqualTo(result.relationship());
    }

    @Test
    void rejectsExactDuplicateAndConverseDuplicate() {
        UUID source = insertRelation("APP", "CLAIM_LINE");
        UUID target = insertRelation("APP", "CLAIM");
        UUID sourceClaimId = insertColumn(source, "INTEGER");
        UUID targetClaimId = insertColumn(target, "INTEGER");

        L0RelationshipDraft original = draft(source, target, pair(1, sourceClaimId, targetClaimId));
        assertThat(service.createRelationship(original).status()).isEqualTo("SAVED");

        assertThat(service.createRelationship(original).issues())
                .extracting(L0RelationshipValidationIssue::code)
                .contains("leumitdb.l0Relationship.duplicate");
        assertThat(service.createRelationship(draft(target, source, pair(1, targetClaimId, sourceClaimId))).issues())
                .extracting(L0RelationshipValidationIssue::code)
                .contains("leumitdb.l0Relationship.converseDuplicate");
    }

    @Test
    void exposesDeleteImpactAndDeletesRelatedRelationshipsForObject() {
        UUID source = insertRelation("APP", "CLAIM_LINE");
        UUID target = insertRelation("APP", "CLAIM");
        UUID unrelated = insertRelation("APP", "PATIENT");
        UUID sourceClaimId = insertColumn(source, "INTEGER");
        UUID targetClaimId = insertColumn(target, "INTEGER");
        UUID unrelatedId = insertColumn(unrelated, "INTEGER");

        UUID firstId = service.createRelationship(draft(source, target, pair(1, sourceClaimId, targetClaimId))).relationship().id();
        service.createRelationship(draft(source, unrelated, pair(1, sourceClaimId, unrelatedId)));

        L0RelationshipDeleteImpact impact = service.prepareDeleteObject(target);

        assertThat(impact.objectId()).isEqualTo(target);
        assertThat(impact.affectedRelationshipCount()).isEqualTo(1);
        assertThat(impact.affectedRelationshipIds()).containsExactly(firstId);

        service.deleteRelationshipsForObject(target);

        assertThat(countRelationships()).isEqualTo(1);
    }

    @Test
    void resolvesCurrentEndpointColumnsAndRejectsIncompatibleTypes() {
        UUID source = insertRelation("APP", "CLAIM_LINE");
        UUID target = insertRelation("APP", "CLAIM");
        UUID sourceClaimId = insertColumn(source, "INTEGER");
        UUID targetClaimId = insertColumn(target, "CHAR");

        L0RelationshipSaveResult result = service.createRelationship(draft(source, target, pair(1, sourceClaimId, targetClaimId)));

        assertThat(result.status()).isEqualTo("REJECTED");
        assertThat(result.issues()).extracting(L0RelationshipValidationIssue::code)
                .contains("leumitdb.l0Relationship.incompatibleColumnTypes");
        assertThat(countRelationships()).isZero();
    }

    private L0RelationshipDraft draft(UUID sourceObjectId, UUID targetObjectId, L0RelationshipDraft.ColumnPairDraft pair) {
        return new L0RelationshipDraft("FOREIGN_KEY", sourceObjectId, targetObjectId, List.of(pair), "MANY_TO_ONE", "valid");
    }

    private static L0RelationshipDraft.ColumnPairDraft pair(int ordinal, UUID sourceColumnId, UUID targetColumnId) {
        return new L0RelationshipDraft.ColumnPairDraft(ordinal, sourceColumnId, targetColumnId);
    }

    private UUID insertRelation(String sqlSchema, String sqlName) {
        UUID id = UUID.randomUUID();
        records.save(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, id,
                new MetadataCatalogRepository.RelationRow(
                        id,
                        "RELATION:" + sqlSchema + "." + sqlName,
                        sqlSchema,
                        sqlName,
                        "TABLE",
                        "IBM_I",
                        1));
        return id;
    }

    private UUID insertColumn(UUID relationId, String calciteType) {
        UUID id = UUID.randomUUID();
        records.save(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, id,
                new L0RelationshipRepository.ColumnRow(id, relationId, calciteType, calciteType, false, false));
        return id;
    }

    private long countRelationships() {
        return new L0RelationshipRepository(records).listRelationships().size();
    }
}
