package com.leumitdb.vdb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.catalog.MetadataCatalogRepository;
import com.leumitdb.catalog.relationships.L0RelationshipRepository;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import com.leumitdb.vdb.compile.CompiledVdbArtifactRepository.CompiledVdbArtifactRow;
import com.leumitdb.vdb.compile.CompiledVdbArtifactRepository;
import jakarta.servlet.http.Cookie;
import java.time.Instant;
import java.util.UUID;
import org.apache.jena.vocabulary.RDF;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "leumitdb.crypto.ibmi-password.active-key-id=test-key",
        "leumitdb.crypto.ibmi-password.active-key=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
})
@AutoConfigureMockMvc
@Import(SemanticTestConfiguration.class)
class VirtualDatabaseApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    VirtualDatabaseRepository databaseRepository;

    @Autowired
    CompiledVdbArtifactRepository artifactRepository;

    @Autowired
    SemanticRecordStore records;

    @Autowired
    DatasetTransactionTemplate transactions;

    @Autowired
    SemanticTestStoreReset storeReset;

    @BeforeEach
    void setUp() {
        cleanDatabase();
        insertUser("vdb-user", "secret");
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    @Test
    void saveModelPersistsL1ReferencesAndCalciteOverCalciteViews() throws Exception {
        Session session = login("vdb-user");
        UUID relationId = insertL0Relation("APP", "CLAIMS");
        UUID claimId = insertL0Column(relationId, 1, "CLAIM_ID", "INTEGER", false);
        UUID amount = insertL0Column(relationId, 2, "AMOUNT", "DECIMAL", true);
        String databaseId = createDatabase(session, "claims-prod", "Claims Prod");

        saveModel(session, databaseId, validModel(relationId, claimId, amount))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.result.status").value("SAVED"))
                .andExpect(jsonPath("$.panel.result.issues").isEmpty())
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[0].modelLayer").value("L1"))
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[0].sourceRelationId").value(relationId.toString()))
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[0].avaticaExposed").value(false))
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[0].fields[0].sourceColumnId").value(claimId.toString()))
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[1].modelLayer").value("L2"))
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[1].calciteSql").value("select CLAIM_ID, AMOUNT from RAW_CLAIMS"))
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[1].avaticaExposed").value(true))
                .andExpect(jsonPath("$.panel.result.database.schemas[0].objects[2].modelLayer").value("L3"));

        long l1Count = databaseRepository.findSnapshot(UUID.fromString(databaseId)).orElseThrow().schemas().stream()
                .flatMap(schema -> schema.objects().stream())
                .filter(object -> object.modelLayer().equals("L1"))
                .count();
        assertThat(l1Count).isEqualTo(1);

        mockMvc.perform(get("/api/leumitdb/vdb/databases/{databaseId}", databaseId)
                        .session(session.session())
                        .cookie(session.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemas[0].objects[0].fields[1].sourceColumnId").value(amount.toString()));
    }

    @Test
    void invalidL1ReferenceReturnsValidationIssuesAndDoesNotChangeSavedModel() throws Exception {
        Session session = login("vdb-user");
        UUID relationId = insertL0Relation("APP", "CLAIMS");
        UUID claimId = insertL0Column(relationId, 1, "CLAIM_ID", "INTEGER", false);
        UUID amount = insertL0Column(relationId, 2, "AMOUNT", "INTEGER", true);
        String databaseId = createDatabase(session, "claims-prod", "Claims Prod");

        saveModel(session, databaseId, validModel(relationId, claimId, amount))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.result.status").value("SAVED"));

        UUID missingRelationId = UUID.randomUUID();
        UUID missingColumnId = UUID.randomUUID();
        saveModel(session, databaseId, invalidModel(missingRelationId, missingColumnId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.changedResources").doesNotExist())
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.vdb.missingL0Relation"))
                .andExpect(jsonPath("$.issues[1].code").value("leumitdb.vdb.missingL0Column"));

        mockMvc.perform(get("/api/leumitdb/vdb/databases/{databaseId}", databaseId)
                        .session(session.session())
                        .cookie(session.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemas[0].objects[0].name").value("RAW_CLAIMS"))
                .andExpect(jsonPath("$.schemas[0].objects[0].sourceRelationId").value(relationId.toString()))
                .andExpect(jsonPath("$.schemas[0].objects[0].fields[0].sourceColumnId").value(claimId.toString()));
    }

    @Test
    void compileAndPublishEndpointsPersistCredentialFreeArtifacts() throws Exception {
        Session session = login("vdb-user");
        UUID relationId = insertL0Relation("APP", "CLAIMS");
        UUID claimId = insertL0Column(relationId, 1, "CLAIM_ID", "INTEGER", false);
        UUID amount = insertL0Column(relationId, 2, "AMOUNT", "INTEGER", true);
        String databaseId = createDatabase(session, "claims-prod", "Claims Prod");

        saveModel(session, databaseId, validModel(relationId, claimId, amount))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.result.status").value("SAVED"));

        MvcResult compiled = compileDatabase(session, databaseId, false)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.result.status").value("COMPILED"))
                .andExpect(jsonPath("$.panel.result.artifactId").isNotEmpty())
                .andExpect(jsonPath("$.panel.result.issues").isEmpty())
                .andExpect(jsonPath("$.panel.result.model.credentialPolicy.containsIbmiCredentials").value(false))
                .andReturn();

        String artifactId = com.jayway.jsonpath.JsonPath.read(compiled.getResponse().getContentAsString(), "$.panel.result.artifactId");
        String artifactJson = artifactRepository.findArtifact(UUID.fromString(artifactId)).orElseThrow().artifactJson();
        assertThat(artifactJson).doesNotContain("password", "plain-secret", "ibmiPassword");

        compileDatabase(session, databaseId, true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.result.status").value("COMPILED"))
                .andExpect(jsonPath("$.panel.result.artifactId").isNotEmpty());

        assertThat(artifactRepository.findPublishedArtifactId(UUID.fromString(databaseId))).isPresent();
    }

    @Test
    void compileSnapshotValidatesVdbSnapshotsGraphBeforeCommit() throws Exception {
        Session session = login("vdb-user");
        UUID relationId = insertL0Relation("APP", "CLAIMS");
        UUID claimId = insertL0Column(relationId, 1, "CLAIM_ID", "INTEGER", false);
        UUID amount = insertL0Column(relationId, 2, "AMOUNT", "INTEGER", true);
        String databaseId = createDatabase(session, "claims-prod", "Claims Prod");
        saveModel(session, databaseId, validModel(relationId, claimId, amount))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"));
        poisonSnapshotsGraphWithInvalidCompiledArtifact();

        compileDatabase(session, databaseId, false)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.shaclViolation"));

        assertThat(records.count(SemanticGraphs.VDB_SNAPSHOTS, SemanticRecordStore.NS + "CompiledVdbArtifact"))
                .isEqualTo(1);
    }

    @Test
    void activateSnapshotValidatesVdbSnapshotsGraphBeforeCommit() throws Exception {
        Session session = login("vdb-user");
        String databaseId = createDatabase(session, "claims-prod", "Claims Prod");
        UUID artifactId = UUID.randomUUID();
        records.save(SemanticGraphs.VDB_SNAPSHOTS, SemanticRecordStore.NS + "CompiledVdbArtifact", artifactId,
                new CompiledVdbArtifactRow(
                        artifactId,
                        UUID.fromString(databaseId),
                        1,
                        "v1",
                        "test-revision",
                        "{\"virtualDatabaseId\":\"%s\"}".formatted(databaseId),
                        UUID.randomUUID(),
                        Instant.now(),
                        Instant.now()));
        poisonSnapshotsGraphWithInvalidCompiledArtifact();

        dispatchCommand(session, "commands.ibmi.vdb.activateSnapshot", """
                {
                  "databaseId": "%s",
                  "snapshotId": "%s"
                }
                """.formatted(databaseId, artifactId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.shaclViolation"));

        assertThat(artifactRepository.findPublishedArtifactId(UUID.fromString(databaseId))).isEmpty();
    }

    private String createDatabase(Session session, String name, String displayName) throws Exception {
        MvcResult result = dispatchCommand(session, "commands.ibmi.vdb.create", """
                {
                  "name": "%s",
                  "displayName": "%s"
                }
                """.formatted(name, displayName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.panel.database.id");
    }

    private org.springframework.test.web.servlet.ResultActions dispatchCommand(Session session, String commandId, String payload) throws Exception {
        return mockMvc.perform(post("/api/leumitdb/commands")
                .session(session.session())
                .cookie(session.cookie())
                .with(csrf().asHeader())
                .contentType("application/json")
                .content("""
                        {
                          "commandId": "%s",
                          "source": "test",
                          "payload": %s
                        }
                        """.formatted(commandId, payload)));
    }

    private org.springframework.test.web.servlet.ResultActions saveModel(Session session, String databaseId, String modelJson) throws Exception {
        return dispatchCommand(session, "commands.ibmi.vdb.saveState", """
                {
                  "databaseId": "%s",
                  "model": %s
                }
                """.formatted(databaseId, modelJson));
    }

    private org.springframework.test.web.servlet.ResultActions compileDatabase(Session session, String databaseId, boolean activateAfterCompile) throws Exception {
        return dispatchCommand(session, "commands.ibmi.vdb.compileSnapshot", """
                {
                  "databaseId": "%s",
                  "activateAfterCompile": %s
                }
                """.formatted(databaseId, activateAfterCompile));
    }

    private Session login(String username) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"" + username + "\",\"password\":\"secret\"}}"))
                .andExpect(status().isOk())
                .andReturn();
        return new Session(
                (MockHttpSession) login.getRequest().getSession(false),
                login.getResponse().getCookie("leumitdb_session"));
    }

    private UUID insertL0Relation(String sqlSchema, String sqlName) {
        UUID id = UUID.randomUUID();
        records.save(SemanticGraphs.METADATA_IMPORTS, SemanticRecordStore.NS + "L0Relation", id,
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

    private UUID insertL0Column(UUID relationId, int ordinal, String columnName, String calciteType, boolean nullable) {
        UUID id = UUID.randomUUID();
        records.save(SemanticGraphs.METADATA_IMPORTS, SemanticRecordStore.NS + "L0Column", id,
                new L0RelationshipRepository.ColumnRow(id, relationId, calciteType, calciteType, false, false));
        return id;
    }

    private void insertUser(String username, String password) {
        SemanticUserFixtures.saveUser(userRepository, username, password, true, false);
    }

    private void cleanDatabase() {
        storeReset.clear();
    }

    private void poisonSnapshotsGraphWithInvalidCompiledArtifact() {
        transactions.writeVoid(dataset -> {
            var graph = dataset.getNamedModel(SemanticGraphs.VDB_SNAPSHOTS);
            var subject = graph.createResource(SemanticRecordStore.resourceUri(
                    SemanticRecordStore.NS + "CompiledVdbArtifact",
                    UUID.randomUUID()));
            subject.addProperty(RDF.type, graph.createResource(SemanticRecordStore.NS + "CompiledVdbArtifact"));
        });
    }

    private static String validModel(UUID relationId, UUID claimId, UUID amount) {
        return """
                {
                  "schemas": [
                    {
                      "name": "CLAIMS",
                      "displayName": "Claims",
                      "objects": [
                        {
                          "modelLayer": "L1",
                          "name": "RAW_CLAIMS",
                          "objectKind": "TABLE",
                          "sourceRelationId": "%s",
                          "fields": [
                            {"name": "CLAIM_ID", "sourceColumnId": "%s"},
                            {"name": "AMOUNT", "sourceColumnId": "%s"}
                          ]
                        },
                        {
                          "modelLayer": "L2",
                          "name": "CLEAN_CLAIMS",
                          "objectKind": "VIEW",
                          "calciteSql": "select CLAIM_ID, AMOUNT from RAW_CLAIMS",
                          "fields": [
                            {"name": "CLAIM_ID", "expression": "CLAIM_ID"},
                            {"name": "AMOUNT", "expression": "AMOUNT"}
                          ]
                        },
                        {
                          "modelLayer": "L3",
                          "name": "CLAIM_SUMMARY",
                          "objectKind": "SAVED_SQL_VIEW",
                          "calciteSql": "select CLAIM_ID from CLEAN_CLAIMS",
                          "fields": [
                            {"name": "CLAIM_ID", "expression": "CLAIM_ID"}
                          ]
                        }
                      ]
                    }
                  ]
                }
                """.formatted(relationId, claimId, amount);
    }

    private static String invalidModel(UUID relationId, UUID columnId) {
        return """
                {
                  "schemas": [
                    {
                      "name": "CLAIMS",
                      "objects": [
                        {
                          "modelLayer": "L1",
                          "name": "BROKEN_CLAIMS",
                          "objectKind": "TABLE",
                          "sourceRelationId": "%s",
                          "fields": [
                            {"name": "CLAIM_ID", "sourceColumnId": "%s"}
                          ]
                        }
                      ]
                    }
                  ]
                }
                """.formatted(relationId, columnId);
    }

    private record Session(MockHttpSession session, Cookie cookie) {}

}
