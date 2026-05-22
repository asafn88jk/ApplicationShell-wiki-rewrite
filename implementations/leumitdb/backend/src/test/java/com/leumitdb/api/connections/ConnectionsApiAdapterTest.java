package com.leumitdb.api.connections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.ibmi.runtime.IbmiRuntimeConnectionException;
import com.leumitdb.ibmi.runtime.IbmiRuntimeConnectionSpec;
import com.leumitdb.ibmi.runtime.IbmiRuntimeConnectionTester;
import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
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
class ConnectionsApiAdapterTest {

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

    @Test
    void crudContractPathsRemainScopedToLoggedInOwner() throws Exception {
        Session first = login("first");
        Session second = login("second");

        String firstProfileId = createProfile(first, "prod", "plain-secret")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.profile.ownerUserId").value(firstUserId.toString()))
                .andExpect(jsonPath("$.panel.profile.ownerUsername").value("first"))
                .andExpect(jsonPath("$.panel.profile.ibmiPassword").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String profileId = JsonField.idFrom(firstProfileId);

        createProfile(second, "prod", "other-secret")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.profile.ownerUserId").value(secondUserId.toString()));

        mockMvc.perform(get("/api/leumitdb/connection-profiles/{id}", profileId)
                        .session(second.session())
                        .cookie(second.cookie()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("IBMI_PROFILE_NOT_FOUND"));

        command(second, "updateConnectionProfile", "{\"profileId\":\"" + profileId + "\",\"host\":\"other.example.com\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_NOT_FOUND"));

        command(second, "deleteConnectionProfile", "{\"profileId\":\"" + profileId + "\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_NOT_FOUND"));

        mockMvc.perform(get("/api/leumitdb/connection-profiles"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"));
    }

    @Test
    void contractRuntimeEndpointsUseProfilePathsAndResponseShapes() throws Exception {
        Session first = login("first");
        String profileId = createProfileId(first, "prod", "plain-secret");

        command(first, "commands.ibmi.connection.test", "{\"profileId\":\"" + profileId + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.operation.profileName").value("prod"))
                .andExpect(jsonPath("$.panel.operation.success").value(true));

        mockMvc.perform(get("/api/leumitdb/connection-profiles/current-active")
                        .session(first.session())
                        .cookie(first.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").doesNotExist());

        command(first, "connectConnectionProfile", "{\"profileId\":\"" + profileId + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.userId").value(firstUserId.toString()))
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.username").value("first"))
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.connectionProfileId").value(profileId))
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.connectionProfileName").value("prod"))
                .andExpect(jsonPath("$.panel.activeRuntimeConnection.connectedAt").exists());

        mockMvc.perform(get("/api/leumitdb/connection-profiles/current-active")
                        .session(first.session())
                        .cookie(first.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectionProfileId").value(profileId))
                .andExpect(jsonPath("$.connectedAt").exists());

        command(first, "disconnectConnectionProfile", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.activeRuntimeConnection").doesNotExist());
    }

    @Test
    void connectSetsActiveRuntimeProfileOnlyAfterSuccessfulValidation() throws Exception {
        Session first = login("first");
        String prodId = createProfileId(first, "prod", "plain-secret");
        String badId = createProfileId(first, "bad", "bad-secret");

        command(first, "connectConnectionProfile", "{\"profileId\":\"" + prodId + "\"}")
                .andExpect(status().isOk());

        doThrow(IbmiRuntimeConnectionException.unreachable("IBM i connection failed"))
                .when(connectionTester)
                .check(any(IbmiRuntimeConnectionSpec.class));

        command(first, "connectConnectionProfile", "{\"profileId\":\"" + badId + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.activeRuntimeConnection").doesNotExist())
                .andExpect(jsonPath("$.panel.operation.status").value("FAILED"))
                .andExpect(jsonPath("$.panel.operation.errorCode").value("IBMI_CONNECTION_UNREACHABLE"));

        mockMvc.perform(get("/api/leumitdb/connection-profiles/current-active")
                        .session(first.session())
                        .cookie(first.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectionProfileId").value(prodId))
                .andExpect(jsonPath("$.connectionProfileName").value("prod"));
    }

    @Test
    void contractValidationErrorsIncludeFieldErrors() throws Exception {
        Session first = login("first");

        command(first, "createConnectionProfile", """
                {
                  "name": "bad",
                  "host": " ",
                  "defaultSchema": "APP",
                  "ibmiUsername": "USR",
                  "ibmiPassword": "secret"
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_INVALID"))
                .andExpect(jsonPath("$.issues[0].target.field").exists())
                .andExpect(jsonPath("$.issues[0].message").isNotEmpty());

        command(first, "updateConnectionProfile", "{\"profileId\":\"" + UUID.randomUUID() + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_INVALID"))
                .andExpect(jsonPath("$.issues[0].target.field").exists());

        command(first, "connectConnectionProfile", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.invalidPayload"))
                .andExpect(jsonPath("$.issues[0].target.field").value("payload.profileId"));
    }

    @Test
    void runtimeAdapterUsesOwnedProfileCredentials() throws Exception {
        Session first = login("first");
        String profileId = createProfileId(first, "prod", "plain-secret");

        command(first, "commands.ibmi.connection.test", "{\"profileId\":\"" + profileId + "\"}")
                .andExpect(status().isOk());

        ArgumentCaptor<IbmiRuntimeConnectionSpec> spec = ArgumentCaptor.forClass(IbmiRuntimeConnectionSpec.class);
        then(connectionTester).should().check(spec.capture());
        assertThat(spec.getValue().host()).isEqualTo("ibmi.example.com");
        assertThat(spec.getValue().defaultSchema()).isEqualTo("APP");
        assertThat(spec.getValue().ibmiUsername()).isEqualTo("USR");
        assertThat(spec.getValue().ibmiPassword()).isEqualTo("plain-secret");
    }

    private org.springframework.test.web.servlet.ResultActions createProfile(
            Session session,
            String name,
            String password)
            throws Exception {
        return command(session, "createConnectionProfile", """
                {
                  "name": "%s",
                  "host": "ibmi.example.com",
                  "defaultSchema": "APP",
                  "tlsEnabled": false,
                  "ibmiUsername": "USR",
                  "ibmiPassword": "%s"
                }
                """.formatted(name, password));
    }

    private org.springframework.test.web.servlet.ResultActions command(Session session, String commandId, String payload) throws Exception {
        String content = payload == null
                ? "{\"commandId\":\"" + commandId + "\",\"source\":\"test\"}"
                : "{\"commandId\":\"" + commandId + "\",\"source\":\"test\",\"payload\":" + payload + "}";
        return mockMvc.perform(post("/api/leumitdb/commands")
                .session(session.session())
                .cookie(session.cookie())
                .with(csrf())
                .contentType("application/json")
                .content(content));
    }

    private String createProfileId(Session session, String name, String password) throws Exception {
        MvcResult result = createProfile(session, name, password)
                .andExpect(status().isOk())
                .andReturn();
        return JsonField.idFrom(result.getResponse().getContentAsString());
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
