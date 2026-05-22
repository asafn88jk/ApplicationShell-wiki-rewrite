package com.leumitdb.api.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.LeumitDbApplication;
import com.leumitdb.catalog.DiscoveredRelation;
import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.catalog.MetadataCatalogRepository;
import com.leumitdb.catalog.MetadataImportSource;
import com.leumitdb.ibmi.runtime.IbmiRuntimeConnectionTester;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.apache.jena.vocabulary.RDF;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.semantic.store.SemanticRecordStore;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(classes = LeumitDbApplication.class, properties = {
        "leumitdb.crypto.ibmi-password.active-key-id=test-key",
        "leumitdb.crypto.ibmi-password.active-key=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
})
@AutoConfigureMockMvc
@Import(SemanticTestConfiguration.class)
class MetadataCatalogApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    MetadataCatalogRepository catalogRepository;

    @Autowired
    SemanticRecordStore records;

    @Autowired
    DatasetTransactionTemplate transactions;

    @Autowired
    SemanticTestStoreReset storeReset;

    @MockBean
    IbmiRuntimeConnectionTester connectionTester;

    @MockBean
    MetadataImportSource metadataImportSource;

    @BeforeEach
    void setUp() {
        cleanDatabase();
        reset(connectionTester);
        reset(metadataImportSource);
        when(metadataImportSource.discoverRelation(any(), any()))
                .thenAnswer(invocation -> {
                    var input = (com.leumitdb.catalog.MetadataSetInputRow) invocation.getArgument(1);
                    return new DiscoveredRelation(
                            input.sqlSchema(),
                            input.sqlName(),
                            "BASE",
                            "TEST_METADATA_SOURCE",
                            null,
                            null,
                            null,
                            null);
                });
        insertUser("catalog-user", "secret");
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    @Test
    void importWithoutActiveRuntimeConnectionReturnsBlockedStatus() throws Exception {
        Session session = login("catalog-user");
        String setId = createSet(session, "claims", "Claims");
        replaceInputs(session, setId, "APP", "CLAIMS");

        dispatchCommand(session, "commands.ibmi.metadata.import", """
                        {
                          "setId": "%s"
                        }
                        """.formatted(setId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.result.status").value("BLOCKED"))
                .andExpect(jsonPath("$.panel.result.diagnosticCode").value("MISSING_ACTIVE_RUNTIME_CONNECTION"));

        assertThat(relationCount()).isZero();
    }

    @Test
    void sameImportedRelationInTwoSetsUsesOneGlobalRelationRow() throws Exception {
        Session session = login("catalog-user");
        connectRuntime(session);
        String firstSetId = createSet(session, "claims-a", "Claims A");
        String secondSetId = createSet(session, "claims-b", "Claims B");
        replaceInputs(session, firstSetId, "app", "claims");
        replaceInputs(session, secondSetId, "APP", "CLAIMS");

        dispatchCommand(session, "commands.ibmi.metadata.import", """
                        {
                          "setId": "%s"
                        }
                        """.formatted(firstSetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.result.status").value("IMPORTED"))
                .andExpect(jsonPath("$.panel.result.importedCount").value(1));

        dispatchCommand(session, "commands.ibmi.metadata.import", """
                        {
                          "setId": "%s"
                        }
                        """.formatted(secondSetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.result.status").value("IMPORTED"))
                .andExpect(jsonPath("$.panel.result.importedCount").value(1));

        assertThat(relationCount()).isEqualTo(1);
        assertThat(catalogRepository.listMembers(UUID.fromString(firstSetId)))
                .extracting(member -> member.relationId())
                .containsExactlyElementsOf(catalogRepository.listMembers(UUID.fromString(secondSetId)).stream()
                        .map(member -> member.relationId())
                        .toList());

        mockMvc.perform(get("/api/leumitdb/catalog/sets/{setId}", secondSetId)
                        .session(session.session())
                        .cookie(session.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].stableKey").value("RELATION:APP.CLAIMS"))
                .andExpect(jsonPath("$.members[0].sqlSchema").value("APP"))
                .andExpect(jsonPath("$.members[0].sqlName").value("CLAIMS"));
    }

    @Test
    void createMetadataSetValidatesMetadataImportsGraphBeforeCommit() throws Exception {
        Session session = login("catalog-user");
        poisonMetadataImportsGraphWithInvalidMetadataSet();

        dispatchCommand(session, "createMetadataSet", """
                        {
                          "name": "semantic-gate",
                          "displayName": "Semantic Gate"
                        }
                        """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.shaclViolation"));

        assertThat(catalogRepository.listSets())
                .extracting(com.leumitdb.catalog.MetadataSetRow::name)
                .doesNotContain("semantic-gate");
    }

    @Test
    void updateMetadataSetValidatesMetadataImportsGraphBeforeCommit() throws Exception {
        Session session = login("catalog-user");
        String setId = createSet(session, "claims-catalog", "Claims Catalog");
        poisonMetadataImportsGraphWithInvalidMetadataSet();

        dispatchCommand(session, "updateMetadataSet", """
                        {
                          "setId": "%s",
                          "inputs": [
                            {
                              "sqlSchema": "APP",
                              "sqlName": "CLAIMS",
                              "includeRelatedAccessPaths": true,
                              "includeRelatedDerivedRelations": false
                            }
                          ]
                        }
                        """.formatted(setId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.shaclViolation"));

        assertThat(catalogRepository.listInputs(UUID.fromString(setId))).isEmpty();
    }

    @Test
    void importMetadataSetValidatesMetadataImportsGraphBeforeCommit() throws Exception {
        Session session = login("catalog-user");
        connectRuntime(session);
        String setId = createSet(session, "claims-import", "Claims Import");
        replaceInputs(session, setId, "APP", "CLAIMS");
        poisonMetadataImportsGraphWithInvalidMetadataSet();

        dispatchCommand(session, "commands.ibmi.metadata.import", """
                        {
                          "setId": "%s"
                        }
                        """.formatted(setId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.shaclViolation"));

        assertThat(relationCount()).isZero();
        assertThat(catalogRepository.listMembers(UUID.fromString(setId))).isEmpty();
    }

    private String createSet(Session session, String name, String displayName) throws Exception {
        MvcResult result = dispatchCommand(session, "createMetadataSet", """
                        {
                          "name": "%s",
                          "displayName": "%s"
                        }
                        """.formatted(name, displayName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andReturn();
        return JsonField.valueFrom(result.getResponse().getContentAsString(), "id");
    }

    private void replaceInputs(Session session, String setId, String sqlSchema, String sqlName) throws Exception {
        dispatchCommand(session, "updateMetadataSet", """
                        {
                          "setId": "%s",
                          "inputs": [
                            {
                              "sqlSchema": "%s",
                              "sqlName": "%s",
                              "includeRelatedAccessPaths": true,
                              "includeRelatedDerivedRelations": false
                            }
                          ]
                        }
                        """.formatted(setId, sqlSchema, sqlName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.metadataSet.inputs[0].sqlSchema").value(sqlSchema.toUpperCase()))
                .andExpect(jsonPath("$.panel.metadataSet.inputs[0].sqlName").value(sqlName.toUpperCase()));
    }

    private void connectRuntime(Session session) throws Exception {
        String profileId = createProfile(session);
        dispatchCommand(session, "connectConnectionProfile", """
                        {
                          "profileId": "%s"
                        }
                        """.formatted(profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"));
    }

    private String createProfile(Session session) throws Exception {
        MvcResult result = dispatchCommand(session, "createConnectionProfile", """
                        {
                          "name": "prod",
                          "host": "ibmi.example.com",
                          "defaultSchema": "APP",
                          "tlsEnabled": false,
                          "ibmiUsername": "USR",
                          "ibmiPassword": "plain-secret"
                        }
                        """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andReturn();
        return JsonField.valueFrom(result.getResponse().getContentAsString(), "id");
    }

    private org.springframework.test.web.servlet.ResultActions dispatchCommand(
            Session session,
            String commandId,
            String payload) throws Exception {
        return mockMvc.perform(post("/api/leumitdb/commands")
                .session(session.session())
                .cookie(session.cookie())
                .with(csrf())
                .contentType("application/json")
                .content(commandEnvelope(commandId, payload)));
    }

    private static String commandEnvelope(String commandId, String payload) {
        return """
                {
                  "commandId": "%s",
                  "source": "test",
                  "kind": "apply",
                  "payload": %s
                }
                """.formatted(commandId, payload);
    }

    private Session login(String username) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"" + username + "\",\"password\":\"secret\"}}"))
                .andExpect(status().isOk())
                .andReturn();
        return new Session(
                (MockHttpSession) login.getRequest().getSession(false),
                login.getResponse().getCookie("leumitdb_session"));
    }

    private void insertUser(String username, String password) {
        SemanticUserFixtures.saveUser(userRepository, username, password, true, false);
    }

    private long relationCount() {
        return records.count(SemanticGraphs.METADATA_IMPORTS, SemanticRecordStore.NS + "L0Relation");
    }

    private void cleanDatabase() {
        storeReset.clear();
    }

    private void poisonMetadataImportsGraphWithInvalidMetadataSet() {
        transactions.writeVoid(dataset -> {
            var graph = dataset.getNamedModel(SemanticGraphs.METADATA_IMPORTS);
            var subject = graph.createResource(SemanticRecordStore.resourceUri(
                    SemanticRecordStore.NS + "MetadataSet",
                    UUID.randomUUID()));
            subject.addProperty(RDF.type, graph.createResource(SemanticRecordStore.NS + "MetadataSet"));
            subject.addLiteral(graph.createProperty(SemanticRecordStore.NS + "field/id"), UUID.randomUUID().toString());
        });
    }

    private record Session(MockHttpSession session, Cookie cookie) {}

    private static final class JsonField {
        private JsonField() {}

        static String valueFrom(String json, String fieldName) {
            int fieldStart = json.indexOf("\"" + fieldName + "\":\"");
            int valueStart = fieldStart + ("\"" + fieldName + "\":\"").length();
            int valueEnd = json.indexOf('"', valueStart);
            return json.substring(valueStart, valueEnd);
        }
    }
}
