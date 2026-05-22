package com.leumitdb.api.connections;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.testsupport.SemanticTestConfiguration;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "leumitdb.bootstrap-admin.username=admin",
        "leumitdb.bootstrap-admin.password=admin-dev-password"
})
@AutoConfigureMockMvc
@Import(SemanticTestConfiguration.class)
class ConnectionProfileCryptoConfigurationApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void missingIbmiPasswordCryptoKeyReturnsActionableConfigurationError() throws Exception {
        Session session = login();

        command(session, "createConnectionProfile", """
                {
                  "name": "pub400",
                  "host": "pub400.com",
                  "defaultSchema": "ASAFN881",
                  "tlsEnabled": false,
                  "ibmiUsername": "ASAFN88",
                  "ibmiPassword": "secret"
                }
                """)
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.unexpectedFailure"));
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

    private Session login() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/leumitdb/commands")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"commandId\":\"login\",\"source\":\"test\",\"payload\":{\"username\":\"admin\",\"password\":\"admin-dev-password\"}}"))
                .andExpect(status().isOk())
                .andReturn();
        return new Session(
                (MockHttpSession) login.getRequest().getSession(false),
                login.getResponse().getCookie("leumitdb_session"));
    }

    private record Session(MockHttpSession session, Cookie cookie) {}
}
