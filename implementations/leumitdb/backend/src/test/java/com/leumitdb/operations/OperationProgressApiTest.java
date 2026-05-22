package com.leumitdb.operations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitPrincipal;
import com.leumitdb.access.LeumitUserDetailsService;
import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.access.SecurityConfig;
import com.leumitdb.access.SelfUserController;
import com.leumitdb.semantic.store.SemanticStoreConfiguration;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = OperationProgressApiTest.OperationProgressTestApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OperationProgressApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    OperationService operationService;

    @Autowired
    SemanticTestStoreReset storeReset;

    private UUID adminId;

    @BeforeEach
    void setUp() {
        storeReset.clear();
        adminId = insertUser("admin", "secret", true, true);
    }

    @Test
    void operationIdCanBeQueriedFromReadEndpoint() throws Exception {
        String operationId = createOperation();

        mockMvc.perform(get("/api/leumitdb/operations/{operationId}", operationId)
                        .with(authentication(testAuthentication())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operationId").value(operationId))
                .andExpect(jsonPath("$.commandId").value("connectConnectionProfile"))
                .andExpect(jsonPath("$.activityId").value("activity-1"))
                .andExpect(jsonPath("$.title").value("Connect profile"))
                .andExpect(jsonPath("$.status").value("running"))
                .andExpect(jsonPath("$.running").value(true))
                .andExpect(jsonPath("$.progress.label").value("Resolving profile"));
    }

    @Test
    void progressEventsPreserveOrderThroughReadEndpoint() throws Exception {
        String operationId = createOperation();

        operationService.progress(operationId, new OperationProgress(1.0, 4.0, "Opening JDBC connection"));
        operationService.progress(operationId, new OperationProgress(2.0, 4.0, "Verifying JDBC connection"));
        operationService.progress(operationId, new OperationProgress(3.0, 4.0, "Setting active runtime connection"));

        mockMvc.perform(get("/api/leumitdb/operations/{operationId}/events", operationId)
                        .with(authentication(testAuthentication())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sequence").value(1))
                .andExpect(jsonPath("$[0].type").value("operation.started"))
                .andExpect(jsonPath("$[1].sequence").value(2))
                .andExpect(jsonPath("$[1].progress.label").value("Opening JDBC connection"))
                .andExpect(jsonPath("$[2].sequence").value(3))
                .andExpect(jsonPath("$[2].progress.label").value("Verifying JDBC connection"))
                .andExpect(jsonPath("$[3].sequence").value(4))
                .andExpect(jsonPath("$[3].progress.label").value("Setting active runtime connection"));
    }

    @Test
    void completedOperationExposesFinalStatusThroughReadEndpoint() throws Exception {
        String operationId = createOperation();
        operationService.succeeded(operationId, new CompleteOperationRequest(
                "applied",
                "Connection ready",
                null,
                null,
                null,
                "Connected",
                null,
                null));

        mockMvc.perform(get("/api/leumitdb/operations/{operationId}", operationId)
                        .with(authentication(testAuthentication())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("succeeded"))
                .andExpect(jsonPath("$.running").value(false))
                .andExpect(jsonPath("$.result.status").value("applied"))
                .andExpect(jsonPath("$.result.message").value("Connection ready"));
    }

    @Test
    void unknownOperationIdReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/leumitdb/operations/{operationId}", "missing-operation")
                        .with(authentication(testAuthentication())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("OPERATION_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Operation not found"));
    }

    private String createOperation() {
        OperationState state = operationService.start(new StartOperationRequest(
                "connectConnectionProfile",
                "activity-1",
                "Connect profile",
                null,
                new OperationProgress(0.0, 4.0, "Resolving profile")));
        assertThat(state.operationId()).isNotBlank();
        return state.operationId();
    }

    private org.springframework.security.core.Authentication testAuthentication() {
        LeumitPrincipal principal = new LeumitPrincipal(adminId, "admin", "{noop}secret", true, true);
        return new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal, principal.getPassword(), principal.getAuthorities());
    }

    private UUID insertUser(String username, String password, boolean enabled, boolean admin) {
        return SemanticUserFixtures.saveUser(userRepository, username, password, enabled, admin).getId();
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import({
        SecurityConfig.class,
        SelfUserController.class,
        CurrentUserResolver.class,
        LeumitUserDetailsService.class,
        LeumitUserRepository.class,
        SemanticStoreConfiguration.class,
        SemanticTestConfiguration.class,
        OperationController.class,
        OperationService.class,
        OperationApiExceptionHandler.class
    })
    static class OperationProgressTestApplication {}
}
