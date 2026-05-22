package com.leumitdb.vdb.compile;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.semantic.store.InMemoryDatasetProvider;
import com.leumitdb.semantic.store.SemanticRecordStore;
import com.leumitdb.vdb.VirtualDatabaseDraft;
import com.leumitdb.vdb.VirtualDatabaseRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VdbModelCompileServiceTest {

    private CompiledVdbArtifactRepository artifactRepository;
    private VdbModelCompileService service;
    private VirtualDatabaseRepository databaseRepository;
    private UUID userId;

    @BeforeEach
    void setUp() {
        SemanticRecordStore records = new SemanticRecordStore(
                new DatasetTransactionTemplate(new InMemoryDatasetProvider()),
                new ObjectMapper().findAndRegisterModules());
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        databaseRepository = new VirtualDatabaseRepository(records);
        artifactRepository = new CompiledVdbArtifactRepository(records, objectMapper);
        service = new VdbModelCompileService(new VirtualDatabaseCompiler(databaseRepository), artifactRepository);
        userId = UUID.randomUUID();
    }

    @Test
    void compilesValidVdbToCredentialFreeSemanticArtifact() {
        UUID databaseId = createClaimsDatabase();

        VdbCompileResult result = service.compile(databaseId, userId);

        assertThat(result.status()).isEqualTo(VdbCompileStatus.COMPILED);
        assertThat(result.issues()).isEmpty();
        assertThat(result.artifactId()).isPresent();
        assertThat(result.model()).isPresent();
        assertThat(result.model().orElseThrow().defaultSchema()).isEqualTo("CLAIMS");
        assertThat(result.model().orElseThrow().credentialPolicy().containsIbmiCredentials()).isFalse();
        assertThat(artifactRepository.findArtifact(result.artifactId().orElseThrow()).orElseThrow().artifactJson())
                .doesNotContain("password", "plain-secret", "ibmiPassword");
    }

    @Test
    void publishPointerChangesOnlyAfterSuccessfulCompile() {
        UUID databaseId = createClaimsDatabase();

        VdbCompileResult result = service.compileAndPublish(databaseId, userId);

        assertThat(result.status()).isEqualTo(VdbCompileStatus.COMPILED);
        assertThat(artifactRepository.findPublishedArtifactId(databaseId)).contains(result.artifactId().orElseThrow());
    }

    @Test
    void missingDatabaseReturnsStructuredValidationIssueAndNoArtifact() {
        UUID missingDatabaseId = UUID.randomUUID();

        VdbCompileResult result = service.compile(missingDatabaseId, userId);

        assertThat(result.status()).isEqualTo(VdbCompileStatus.INVALID);
        assertThat(result.artifactId()).isEmpty();
        assertThat(result.issues()).extracting(VdbCompileIssue::code).contains("VDB_NOT_FOUND");
        assertThat(artifactRepository.findPublishedArtifactId(missingDatabaseId)).isEmpty();
    }

    private UUID createClaimsDatabase() {
        var snapshot = databaseRepository.createDatabase("claims-prod", "Claims Prod", null, userId);
        databaseRepository.replaceModel(snapshot.id(), new VirtualDatabaseDraft(List.of(
                new VirtualDatabaseDraft.VirtualSchemaDraft("CLAIMS", "Claims", null, List.of(
                        new VirtualDatabaseDraft.VirtualObjectDraft("L2", "CLEAN_CLAIMS", "VIEW", null,
                                "select CLAIM_ID from RAW_CLAIMS", List.of(
                                        new VirtualDatabaseDraft.VirtualFieldDraft("CLAIM_ID", null, "CLAIM_ID"))))))));
        return snapshot.id();
    }
}
