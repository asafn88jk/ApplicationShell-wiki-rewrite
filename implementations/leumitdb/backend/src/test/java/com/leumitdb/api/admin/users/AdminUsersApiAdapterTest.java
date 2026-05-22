package com.leumitdb.api.admin.users;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.LeumitDbApplication;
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
class AdminUsersApiAdapterTest {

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
    void adminCanListCreateDisableAndResetPasswordWithoutSecretLeakage() throws Exception {
        SessionAuth adminSession = login("admin");

        MvcResult created = dispatchCommand(adminSession, "createUser", """
                        {
                          "username": " managed ",
                          "password": "new-secret",
                          "enabled": true,
                          "admin": false
                        }
                        """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.user.username").value("managed"))
                .andExpect(jsonPath("$.panel.user.enabled").value(true))
                .andExpect(jsonPath("$.panel.user.admin").value(false))
                .andExpect(jsonPath("$.panel.user.password").doesNotExist())
                .andExpect(jsonPath("$.panel.user.passwordHash").doesNotExist())
                .andReturn();

        String userId = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.panel.user.id");
        String createdHash = passwordHash(userId);
        assertThat(createdHash).startsWith("{bcrypt}");
        assertThat(createdHash).doesNotContain("new-secret");

        mockMvc.perform(get("/api/leumitdb/users").cookie(adminSession.cookie()).session(adminSession.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.username == 'managed')].password").doesNotExist())
                .andExpect(jsonPath("$[?(@.username == 'managed')].passwordHash").doesNotExist());

        dispatchCommand(adminSession, "updateUser", """
                        {
                          "userId": "%s",
                          "password": "changed",
                          "enabled": false
                        }
                        """.formatted(userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.panel.user.enabled").value(false))
                .andExpect(jsonPath("$.panel.user.password").doesNotExist())
                .andExpect(jsonPath("$.panel.user.passwordHash").doesNotExist());

        String changedHash = passwordHash(userId);
        assertThat(changedHash).startsWith("{bcrypt}");
        assertThat(changedHash).doesNotContain("changed");
        assertThat(TEST_ENCODER.matches("changed", changedHash.substring("{bcrypt}".length()))).isTrue();
    }

    @Test
    void nonAdminReceivesForbiddenOnAdminUsersApi() throws Exception {
        SessionAuth readerSession = login("reader");

        mockMvc.perform(get("/api/leumitdb/users").cookie(readerSession.cookie()).session(readerSession.session()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("USER_NOT_ADMIN"));
    }

    @Test
    void duplicateUsernameReturnsCommandConflictForAdapterContract() throws Exception {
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

    private String passwordHash(String userId) {
        return userRepository.findById(UUID.fromString(userId)).orElseThrow().getPasswordHash();
    }

    private UUID insertUser(String username, String password, boolean enabled, boolean admin) {
        return SemanticUserFixtures.saveUser(userRepository, username, password, enabled, admin).getId();
    }

    private record SessionAuth(Cookie cookie, MockHttpSession session) {}
}
