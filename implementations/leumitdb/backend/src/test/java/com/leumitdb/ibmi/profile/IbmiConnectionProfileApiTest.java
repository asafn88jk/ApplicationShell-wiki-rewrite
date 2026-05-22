package com.leumitdb.ibmi.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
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
class IbmiConnectionProfileApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    IbmiConnectionProfileRepository profileRepository;

    @Autowired
    SemanticTestStoreReset storeReset;

    private UUID firstUserId;
    private UUID secondUserId;

    @BeforeEach
    void setUp() {
        storeReset.clear();
        firstUserId = insertUser("first", "secret");
        secondUserId = insertUser("second", "secret");
    }

    @Test
    void sameProfileNameCanExistForDifferentUsersButDuplicateForSameUserIsRejected() throws Exception {
        Session first = login("first");
        Session second = login("second");

        createProfile(first, "prod", "first-password")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.profile.ownerUserId").value(firstUserId.toString()))
                .andExpect(jsonPath("$.panel.profile.ownerUsername").value("first"))
                .andExpect(jsonPath("$.panel.profile.name").value("prod"))
                .andExpect(jsonPath("$.panel.profile.passwordSet").value(true))
                .andExpect(jsonPath("$.panel.profile.ibmiPassword").doesNotExist())
                .andExpect(jsonPath("$.panel.profile.ibmiPasswordEncrypted").doesNotExist())
                .andExpect(jsonPath("$.panel.profile.activeRuntimeConnection").value(false));

        createProfile(second, "prod", "second-password")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.profile.ownerUserId").value(secondUserId.toString()))
                .andExpect(jsonPath("$.panel.profile.name").value("prod"));

        createProfile(first, "prod", "another-password")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_DUPLICATE_NAME"));

        long count = profileRepository.findByOwnerUserIdOrderByNameAsc(firstUserId).stream().filter(profile -> profile.getName().equals("prod")).count()
                + profileRepository.findByOwnerUserIdOrderByNameAsc(secondUserId).stream().filter(profile -> profile.getName().equals("prod")).count();
        assertThat(count).isEqualTo(2);
    }

    @Test
    void storedPasswordIsEncryptedAndResponsesExposeOnlyPasswordSet() throws Exception {
        Session first = login("first");

        MvcResult result = createProfile(first, "prod", "plain-secret")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.profile.passwordSet").value(true))
                .andExpect(jsonPath("$.panel.profile.ibmiPassword").doesNotExist())
                .andExpect(jsonPath("$.panel.profile.ibmiPasswordEncrypted").doesNotExist())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertThat(response).doesNotContain("plain-secret");

        String encrypted = profileRepository.findByOwnerUserIdOrderByNameAsc(firstUserId).stream()
                .filter(profile -> profile.getName().equals("prod"))
                .findFirst()
                .orElseThrow()
                .getIbmiPasswordEncrypted();
        assertThat(encrypted).startsWith("v1:test-key:");
        assertThat(encrypted).doesNotContain("plain-secret");
    }


    @Test
    void defaultSchemaIsOptionalOnCreateAndUpdate() throws Exception {
        Session first = login("first");

        MvcResult created = command(first, "createConnectionProfile", """
                {
                  "name": "pub400",
                  "host": "pub400.com",
                  "tlsEnabled": false,
                  "ibmiUsername": "ASAFN88",
                  "ibmiPassword": "secret"
                }
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.profile.defaultSchema").value(""))
                .andReturn();

        String profileId = JsonField.idFrom(created.getResponse().getContentAsString());

        command(first, "updateConnectionProfile", "{\"profileId\":\"" + profileId + "\",\"defaultSchema\":\"   \"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.profile.defaultSchema").value(""));
    }

    @Test
    void tlsFlagDeterminesDerivedPortConvention() {
        IbmiConnectionProfile nonTls = new IbmiConnectionProfile(
                UUID.randomUUID(), firstUserId, "dev", "host", "LIB", false, "USR", "v1:k:n:c");
        IbmiConnectionProfile tls = new IbmiConnectionProfile(
                UUID.randomUUID(), firstUserId, "prod", "host", "LIB", true, "USR", "v1:k:n:c");

        assertThat(nonTls.derivedPort()).isEqualTo(8471);
        assertThat(tls.derivedPort()).isEqualTo(9471);
    }

    @Test
    void validationErrorsAreBadRequestAndMissingSessionIsUnauthorized() throws Exception {
        Session first = login("first");

        command(first, "createConnectionProfile", """
                {
                  "name": "bad",
                  "host": " ",
                  "defaultSchema": "APP",
                  "tlsEnabled": false,
                  "ibmiUsername": "USR",
                  "ibmiPassword": "secret"
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.issues[0].code").value("IBMI_PROFILE_INVALID"));

        mockMvc.perform(get("/api/leumitdb/connection-profiles"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"));
    }

    @Test
    void profileNotOwnedByCurrentUserReturnsNotFoundForReadUpdateAndDelete() throws Exception {
        Session first = login("first");
        Session second = login("second");

        MvcResult created = createProfile(first, "prod", "plain-secret")
                .andExpect(status().isOk())
                .andReturn();
        String profileId = JsonField.idFrom(created.getResponse().getContentAsString());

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
        String content = "{\"commandId\":\"" + commandId + "\",\"source\":\"test\",\"payload\":" + payload + "}";
        return mockMvc.perform(post("/api/leumitdb/commands")
                .session(session.session())
                .cookie(session.cookie())
                .with(csrf())
                .contentType("application/json")
                .content(content));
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
