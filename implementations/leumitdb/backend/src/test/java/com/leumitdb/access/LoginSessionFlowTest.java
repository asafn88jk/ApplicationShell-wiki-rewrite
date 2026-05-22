package com.leumitdb.access;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(SemanticTestConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LoginSessionFlowTest {

    private static final BCryptPasswordEncoder TEST_ENCODER = new BCryptPasswordEncoder(12);

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    SemanticTestStoreReset storeReset;

    private UUID adminId;
    private UUID disabledId;

    @BeforeEach
    void setUp() {
        storeReset.clear();
        adminId = insertUser("admin", "secret", true, true);
        insertUser("reader", "secret", true, false);
        disabledId = insertUser("disabled", "secret", false, false);
    }

    @Test
    void anonymousClientCanFetchCsrfTokenBeforeLogin() throws Exception {
        mockMvc.perform(get("/api/leumitdb/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                .andExpect(jsonPath("$.parameterName").value("_csrf"))
                .andExpect(jsonPath("$.token").isString());
    }

    @Test
    void enabledUserCanLoginAndReadCurrentSessionWithoutLeakingSecrets() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"admin\",\"password\":\"secret\"}}"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("leumitdb_session"))
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.panel.user.id").value(adminId.toString()))
                .andExpect(jsonPath("$.panel.user.username").value("admin"))
                .andExpect(jsonPath("$.panel.user.enabled").value(true))
                .andExpect(jsonPath("$.panel.user.admin").value(true))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.panel.user.password").doesNotExist())
                .andReturn();

        Cookie session = login.getResponse().getCookie("leumitdb_session");
        MockHttpSession mockSession = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/api/leumitdb/me").cookie(session).session(mockSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(adminId.toString()))
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.admin").value(true))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void loginRejectsWrongPasswordAndDisabledUserWithoutBasicChallenge() throws Exception {
        mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"admin\",\"password\":\"wrong\"}}"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.issues[0].code").value("USER_INVALID_LOGIN"));

        mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"disabled\",\"password\":\"secret\"}}"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.issues[0].code").value("USER_DISABLED"));
    }

    @Test
    void csrfProtectsLoginAndLogout() throws Exception {
        mockMvc.perform(post("/api/leumitdb/commands")
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"admin\",\"password\":\"secret\"}}"))
                .andExpect(status().isForbidden());

        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"admin\",\"password\":\"secret\"}}"))
                .andExpect(status().isOk())
                .andReturn();

        Cookie session = login.getResponse().getCookie("leumitdb_session");
        MockHttpSession mockSession = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(post("/api/leumitdb/commands")
                        .cookie(session)
                        .session(mockSession)
                        .contentType("application/json")
                        .content("{\"commandId\":\"logout\",\"source\":\"test\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/leumitdb/commands")
                        .cookie(session)
                        .session(mockSession)
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"logout\",\"source\":\"test\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/leumitdb/me").cookie(session).session(mockSession))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("USER_INVALID_LOGIN"));
    }

    @Test
    void disabledAuthenticatedUserSessionIsRejectedOnNextMeCall() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"admin\",\"password\":\"secret\"}}"))
                .andExpect(status().isOk())
                .andReturn();

        LeumitUser admin = userRepository.findById(adminId).orElseThrow();
        admin.setEnabled(false);
        userRepository.save(admin);

        MockHttpSession mockSession = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/api/leumitdb/me")
                        .cookie(login.getResponse().getCookie("leumitdb_session"))
                        .session(mockSession))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("USER_DISABLED"));
    }


    @Test
    void semanticShellAliasSupportsCsrfLoginMeAndLogout() throws Exception {
        mockMvc.perform(get("/api/semantic-shell/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"));

        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"admin\",\"password\":\"secret\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.panel.user.username").value("admin"))
                .andReturn();

        Cookie session = login.getResponse().getCookie("leumitdb_session");
        MockHttpSession mockSession = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/api/semantic-shell/me").cookie(session).session(mockSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));

        mockMvc.perform(post("/api/leumitdb/commands")
                        .cookie(session)
                        .session(mockSession)
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content("{\"commandId\":\"logout\",\"source\":\"test\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void storedPasswordsUsePrefixedBcryptHashes() {
        String hash = userRepository.findById(disabledId).orElseThrow().getPasswordHash();

        assertThat(hash).startsWith("{bcrypt}");
        assertThat(hash).doesNotContain("secret");
        assertThat(TEST_ENCODER.matches("secret", hash.substring("{bcrypt}".length()))).isTrue();
    }

    private UUID insertUser(String username, String password, boolean enabled, boolean admin) {
        return SemanticUserFixtures.saveUser(userRepository, username, password, enabled, admin).getId();
    }
}
