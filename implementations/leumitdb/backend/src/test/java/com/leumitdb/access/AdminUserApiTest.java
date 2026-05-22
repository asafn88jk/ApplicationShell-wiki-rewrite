package com.leumitdb.access;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.LeumitDbApplication;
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
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(classes = LeumitDbApplication.class)
@AutoConfigureMockMvc
@Import(SemanticTestConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AdminUserApiTest {

    private static final BCryptPasswordEncoder TEST_ENCODER = new BCryptPasswordEncoder(12);

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    SemanticTestStoreReset storeReset;

    @BeforeEach
    void setUp() {
        storeReset.clear();
        insertUser("admin", "secret", true, true);
        insertUser("reader", "secret", true, false);
    }

    @Test
    void adminCanCreateListUpdateAndDeleteUsersWithoutPasswordLeakage() throws Exception {
        SessionAuth adminSession = login("admin");

        MvcResult created = dispatchCommand(adminSession, "createUser", """
                        {
                          "username": "newuser",
                          "password": "new-secret",
                          "enabled": true,
                          "admin": false
                        }
                        """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.user.username").value("newuser"))
                .andExpect(jsonPath("$.panel.user.enabled").value(true))
                .andExpect(jsonPath("$.panel.user.admin").value(false))
                .andExpect(jsonPath("$.panel.user.passwordHash").doesNotExist())
                .andReturn();

        String userId = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.panel.user.id");
        String createdHash = userRepository.findById(UUID.fromString(userId)).orElseThrow().getPasswordHash();
        assertThat(createdHash).startsWith("{bcrypt}");
        assertThat(createdHash).doesNotContain("new-secret");

        mockMvc.perform(get("/api/leumitdb/users").cookie(adminSession.cookie()).session(adminSession.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.username == 'newuser')].passwordHash").doesNotExist());

        dispatchCommand(adminSession, "updateUser", """
                        {
                          "userId": "%s",
                          "password": "changed",
                          "enabled": false,
                          "admin": true
                        }
                        """.formatted(userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.user.enabled").value(false))
                .andExpect(jsonPath("$.panel.user.admin").value(true))
                .andExpect(jsonPath("$.panel.user.password").doesNotExist());

        String changedHash = userRepository.findById(UUID.fromString(userId)).orElseThrow().getPasswordHash();
        assertThat(changedHash).startsWith("{bcrypt}");
        assertThat(changedHash).doesNotContain("changed");
        assertThat(TEST_ENCODER.matches("changed", changedHash.substring("{bcrypt}".length()))).isTrue();

        dispatchCommand(adminSession, "deleteUser", """
                        {
                          "userId": "%s"
                        }
                        """.formatted(userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"));

        assertThat(userRepository.existsById(UUID.fromString(userId))).isFalse();
    }

    @Test
    void nonAdminAndMissingSessionCannotUseAdminEndpoints() throws Exception {
        SessionAuth readerSession = login("reader");

        mockMvc.perform(get("/api/leumitdb/users").cookie(readerSession.cookie()).session(readerSession.session()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("USER_NOT_ADMIN"));

        mockMvc.perform(get("/api/leumitdb/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("USER_INVALID_LOGIN"));
    }

    @Test
    void duplicateAndInvalidUserWritesReturnCommandErrorsAndCsrfIsRequired() throws Exception {
        SessionAuth adminSession = login("admin");

        dispatchCommand(adminSession, "createUser", """
                        {
                          "username": "ADMIN",
                          "password": "secret",
                          "enabled": true,
                          "admin": false
                        }
                        """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("USER_DUPLICATE_NAME"));

        dispatchCommand(adminSession, "createUser", """
                        {
                          "username": "   ",
                          "password": "secret",
                          "enabled": true,
                          "admin": false
                        }
                        """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.invalidPayload"));

        mockMvc.perform(post("/api/leumitdb/commands")
                        .cookie(adminSession.cookie())
                        .session(adminSession.session())
                        .contentType("application/json")
                        .content(commandEnvelope("createUser", """
                                {
                                  "username": "another",
                                  "password": "secret",
                                  "enabled": true,
                                  "admin": false
                                }
                                """)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateAndDeleteMissingUserReturnNotFound() throws Exception {
        SessionAuth adminSession = login("admin");
        UUID missing = UUID.randomUUID();

        dispatchCommand(adminSession, "updateUser", """
                        {
                          "userId": "%s",
                          "enabled": false
                        }
                        """.formatted(missing))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("USER_NOT_FOUND"));

        dispatchCommand(adminSession, "deleteUser", """
                        {
                          "userId": "%s"
                        }
                        """.formatted(missing))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].code").value("USER_NOT_FOUND"));
    }

    private ResultActions dispatchCommand(SessionAuth auth, String commandId, String payload) throws Exception {
        return mockMvc.perform(post("/api/leumitdb/commands")
                .cookie(auth.cookie())
                .session(auth.session())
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

    private SessionAuth login(String username) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"" + username + "\",\"password\":\"secret\"}}"))
                .andExpect(status().isOk())
                .andReturn();
        return new SessionAuth(
                login.getResponse().getCookie("leumitdb_session"),
                (MockHttpSession) login.getRequest().getSession(false));
    }

    private record SessionAuth(Cookie cookie, MockHttpSession session) {}

    private UUID insertUser(String username, String password, boolean enabled, boolean admin) {
        return SemanticUserFixtures.saveUser(userRepository, username, password, enabled, admin).getId();
    }
}
