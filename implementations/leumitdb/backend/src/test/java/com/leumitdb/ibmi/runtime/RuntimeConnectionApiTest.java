package com.leumitdb.ibmi.runtime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
class RuntimeConnectionApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    SemanticTestStoreReset storeReset;

    @MockBean
    IbmiRuntimeConnectionTester connectionTester;

    private UUID firstUserId;
    private UUID secondUserId;

    @BeforeEach
    void setUp() {
        storeReset.clear();
        reset(connectionTester);
        firstUserId = insertUser("first", "secret");
        secondUserId = insertUser("second", "secret");
    }

    @AfterEach
    void tearDown() {
        storeReset.clear();
    }

    @Test
    void testConnectionUsesSelectedOwnedProfileAndDoesNotSetActiveRuntimeConnection() throws Exception {
        Session first = login("first");
        String profileId = createProfile(first, "prod", "plain-secret");

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(first.session())
                        .cookie(first.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("commands.ibmi.connection.test", "{\"profileId\":\"" + profileId + "\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.operation.success").value(true));

        mockMvc.perform(get("/api/leumitdb/runtime/active-runtime-connection")
                        .session(first.session())
                        .cookie(first.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeRuntimeConnection").doesNotExist());

        ArgumentCaptor<IbmiRuntimeConnectionSpec> spec = ArgumentCaptor.forClass(IbmiRuntimeConnectionSpec.class);
        then(connectionTester).should().check(spec.capture());
        assertThat(spec.getValue().host()).isEqualTo("ibmi.example.com");
        assertThat(spec.getValue().port()).isEqualTo(8471);
        assertThat(spec.getValue().defaultSchema()).isEqualTo("APP");
        assertThat(spec.getValue().ibmiUsername()).isEqualTo("USR");
        assertThat(spec.getValue().ibmiPassword()).isEqualTo("plain-secret");
    }

    @Test
    void connectSetsActiveRuntimeConnectionOnlyAfterValidationSucceeds() throws Exception {
        Session first = login("first");
        String profileId = createProfile(first, "prod", "plain-secret");

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(first.session())
                        .cookie(first.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("connectConnectionProfile", "{\"profileId\":\"" + profileId + "\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.username").value("first"))
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.connectionProfileId").value(profileId))
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.connectionProfileName").value("prod"));

        mockMvc.perform(get("/api/leumitdb/runtime/active-runtime-connection")
                        .session(first.session())
                        .cookie(first.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeRuntimeConnection.username").value("first"))
                .andExpect(jsonPath("$.activeRuntimeConnection.connectionProfileName").value("prod"));
    }

    @Test
    void failedConnectDoesNotChangeExistingActiveRuntimeConnection() throws Exception {
        Session first = login("first");
        String prodId = createProfile(first, "prod", "plain-secret");
        String badId = createProfile(first, "bad", "bad-secret");

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(first.session())
                        .cookie(first.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("connectConnectionProfile", "{\"profileId\":\"" + prodId + "\"}")))
                .andExpect(status().isOk());

        doThrow(IbmiRuntimeConnectionException.unreachable("IBM i connection failed"))
                .when(connectionTester)
                .check(any(IbmiRuntimeConnectionSpec.class));

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(first.session())
                        .cookie(first.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("connectConnectionProfile", "{\"profileId\":\"" + badId + "\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.activeRuntimeConnection").doesNotExist())
                .andExpect(jsonPath("$.panel.operation.status").value("FAILED"))
                .andExpect(jsonPath("$.panel.operation.errorCode").value("IBMI_CONNECTION_UNREACHABLE"));

        mockMvc.perform(get("/api/leumitdb/runtime/active-runtime-connection")
                        .session(first.session())
                        .cookie(first.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeRuntimeConnection.connectionProfileId").value(prodId))
                .andExpect(jsonPath("$.activeRuntimeConnection.connectionProfileName").value("prod"));
    }


    @Test
    void connectionProfileApiReturnsRichOperationResultWithoutExposingPassword() throws Exception {
        Session first = login("first");
        String profileId = createProfile(first, "prod", "plain-secret");
        when(connectionTester.check(any(IbmiRuntimeConnectionSpec.class))).thenReturn(RuntimeConnectionCheckOutput.success(
                "jdbc:as400://ibmi.example.com:8471/APP",
                java.util.Map.of("user", "USR", "password", "<redacted>", "secure", "false")));

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(first.session())
                        .cookie(first.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("commands.ibmi.connection.test", "{\"profileId\":\"" + profileId + "\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.operation.operationId").exists())
                .andExpect(jsonPath("$.panel.operation.action").value("TEST"))
                .andExpect(jsonPath("$.panel.operation.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.panel.operation.success").value(true))
                .andExpect(jsonPath("$.panel.operation.profileName").value("prod"))
                .andExpect(jsonPath("$.panel.operation.host").value("ibmi.example.com"))
                .andExpect(jsonPath("$.panel.operation.defaultSchema").value("APP"))
                .andExpect(jsonPath("$.panel.operation.effectiveJdbcProperties.password").value("<redacted>"))
                .andExpect(jsonPath("$.panel.operation.effectiveJdbcUrl").value("jdbc:as400://ibmi.example.com:8471/APP"))
                .andExpect(jsonPath("$.panel.operation.logs[0].message").value(org.hamcrest.Matchers.containsString("JDBC")));
    }


    @Test
    void connectionProfileApiFailureIncludesEffectiveJdbcUrlAndSanitizedDiagnosticLog() throws Exception {
        Session first = login("first");
        String profileId = createProfile(first, "prod", "plain-secret");
        doThrow(IbmiRuntimeConnectionException.unreachable("IBM i connection failed. Root cause: SQLException: library not found"))
                .when(connectionTester)
                .check(any(IbmiRuntimeConnectionSpec.class));

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(first.session())
                        .cookie(first.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("commands.ibmi.connection.test", "{\"profileId\":\"" + profileId + "\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.operation.success").value(false))
                .andExpect(jsonPath("$.panel.operation.status").value("FAILED"))
                .andExpect(jsonPath("$.panel.operation.effectiveJdbcUrl").value("jdbc:as400://ibmi.example.com:8471/APP"))
                .andExpect(jsonPath("$.panel.operation.logs[0].message").value(org.hamcrest.Matchers.containsString("jdbc:as400://ibmi.example.com:8471/APP")))
                .andExpect(jsonPath("$.panel.operation.logs[0].message").value(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("plain-secret"))));
    }

    @Test
    void activeRuntimeConnectionIsScopedToSessionAndCanBeCleared() throws Exception {
        Session firstA = login("first");
        Session firstB = login("first");
        String profileId = createProfile(firstA, "prod", "plain-secret");

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(firstA.session())
                        .cookie(firstA.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("connectConnectionProfile", "{\"profileId\":\"" + profileId + "\"}")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/leumitdb/runtime/active-runtime-connection")
                        .session(firstB.session())
                        .cookie(firstB.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeRuntimeConnection").doesNotExist());

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(firstA.session())
                        .cookie(firstA.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("disconnectConnectionProfile", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.activeRuntimeConnection").doesNotExist());

        mockMvc.perform(get("/api/leumitdb/runtime/active-runtime-connection")
                        .session(firstA.session())
                        .cookie(firstA.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeRuntimeConnection").doesNotExist());
    }

    @Test
    void profileOwnedByAnotherUserCannotBeTestedOrConnected() throws Exception {
        Session first = login("first");
        Session second = login("second");
        String profileId = createProfile(first, "prod", "plain-secret");

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(second.session())
                        .cookie(second.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("commands.ibmi.connection.test", "{\"profileId\":\"" + profileId + "\"}")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_NOT_FOUND"));

        mockMvc.perform(post("/api/leumitdb/commands")
                        .session(second.session())
                        .cookie(second.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("connectConnectionProfile", "{\"profileId\":\"" + profileId + "\"}")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_NOT_FOUND"));
    }

    private String createProfile(Session session, String name, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/leumitdb/commands")
                        .session(session.session())
                        .cookie(session.cookie())
                        .with(csrf())
                        .contentType("application/json")
                        .content(commandJson("createConnectionProfile", """
                                {
                                  "name": "%s",
                                  "host": "ibmi.example.com",
                                  "defaultSchema": "APP",
                                  "tlsEnabled": false,
                                  "ibmiUsername": "USR",
                                  "ibmiPassword": "%s"
                                }
                                """.formatted(name, password))))
                .andExpect(status().isOk())
                .andReturn();
        return JsonField.idFrom(result.getResponse().getContentAsString());
    }

    private String commandJson(String commandId, String payload) {
        return payload == null
                ? "{\"commandId\":\"" + commandId + "\",\"source\":\"test\"}"
                : "{\"commandId\":\"" + commandId + "\",\"source\":\"test\",\"payload\":" + payload + "}";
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

    private UUID insertUser(String username, String password) {
        return SemanticUserFixtures.saveUser(userRepository, username, password, true, false).getId();
    }

    private record Session(MockHttpSession session, Cookie cookie) {}

    private static final class JsonField {
        private JsonField() {}

        static String idFrom(String json) {
            int fieldStart = json.indexOf("\"id\":\"");
            int valueStart = fieldStart + "\"id\":\"".length();
            int valueEnd = json.indexOf('"', valueStart);
            return json.substring(valueStart, valueEnd);
        }
    }
}
