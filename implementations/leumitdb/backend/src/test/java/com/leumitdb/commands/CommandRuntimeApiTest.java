package com.leumitdb.commands;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitPrincipal;
import com.leumitdb.access.LeumitUserDetailsService;
import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.access.SecurityConfig;
import com.leumitdb.access.SelfUserController;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import com.leumitdb.semantic.store.SemanticStoreConfiguration;
import com.leumitdb.testsupport.SemanticTestConfiguration;
import com.leumitdb.testsupport.SemanticTestStoreReset;
import com.leumitdb.testsupport.SemanticUserFixtures;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(classes = CommandRuntimeApiTest.CommandRuntimeTestApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CommandRuntimeApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LeumitUserRepository userRepository;

    @Autowired
    SemanticTestStoreReset storeReset;

    @Autowired
    TestCommandRecorder recorder;

    private UUID adminId;

    @BeforeEach
    void setUp() {
        storeReset.clear();
        adminId = insertUser("admin", "secret", true, true);
        recorder.lastPayload.set(null);
    }

    @Test
    void unknownCommandIdReturnsRejectedEnvelopeWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/leumitdb/commands")
                        .with(user(principal()))
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content(
                                """
                                {
                                  "commandId": "importIbmiMetadata",
                                  "source": "test"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].severity").value("error"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.unknownCommand"))
                .andExpect(jsonPath("$.issues[0].source").value("command-runtime"));
    }

    @Test
    void invalidTypedPayloadReturnsValidationIssuesBeforeDispatch() throws Exception {
        mockMvc.perform(post("/api/leumitdb/commands")
                        .with(user(principal()))
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content(
                                """
                                {
                                  "commandId": "createMetadataSet",
                                  "source": "test",
                                  "payload": {
                                    "name": ""
                                  }
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.issues[0].severity").value("error"))
                .andExpect(jsonPath("$.issues[0].code").value("leumitdb.command.invalidPayload"))
                .andExpect(jsonPath("$.issues[0].source").value("command-runtime"));

        assertThat(recorder.lastPayload.get()).isNull();
    }

    @Test
    void validCommandDispatchesToRegisteredHandlerAndReturnsStableEnvelope() throws Exception {
        mockMvc.perform(post("/api/leumitdb/commands")
                        .with(user(principal()))
                        .with(csrf().asHeader())
                        .contentType("application/json")
                        .content(
                                """
                                {
                                  "commandId": "createMetadataSet",
                                  "source": "test",
                                  "kind": "apply",
                                  "requestId": "request-1",
                                  "payload": {
                                    "name": "Catalog"
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("applied"))
                .andExpect(jsonPath("$.message").value("Created Catalog"))
                .andExpect(jsonPath("$.changed[0]").value("metadata-set:Catalog"))
                .andExpect(jsonPath("$.focus.type").value("metadataSet"))
                .andExpect(jsonPath("$.panel.id").value("metadata"))
                .andExpect(jsonPath("$.toast").value("Catalog created"))
                .andExpect(jsonPath("$.operationOverlay.mode").value("blocking-operation"))
                .andExpect(jsonPath("$.operationOverlay.title").value("Create metadata set"))
                .andExpect(jsonPath("$.operationOverlay.closePolicy").value("allow-background"));

        assertThat(recorder.lastPayload.get()).isEqualTo(new TestCommandPayload("Catalog"));
    }

    private LeumitPrincipal principal() {
        return new LeumitPrincipal(adminId, "admin", "{noop}secret", true, true);
    }

    private UUID insertUser(String username, String password, boolean enabled, boolean admin) {
        return SemanticUserFixtures.saveUser(userRepository, username, password, enabled, admin).getId();
    }

    private record TestCommandPayload(@NotBlank String name) {}

    static final class TestCommandRecorder {
        private final AtomicReference<TestCommandPayload> lastPayload = new AtomicReference<>();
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
        CommandController.class,
        LeumitDbCommandDispatcher.class,
        CommandContractRegistry.class,
        CommandRuntimeTestConfig.class
    })
    static class CommandRuntimeTestApplication {}

    @TestConfiguration
    static class CommandRuntimeTestConfig {
        @Bean
        TestCommandRecorder testCommandRecorder() {
            return new TestCommandRecorder();
        }
        @Bean
        com.leumitdb.semantic.validation.ShaclValidationService shaclValidationService() {
            return new com.leumitdb.semantic.validation.ShaclValidationService();
        }

        @Bean
        SemanticCommandValidationService semanticCommandValidationService(com.leumitdb.semantic.store.DatasetProvider datasetProvider, com.leumitdb.semantic.validation.ShaclValidationService shacl) {
            return new SemanticCommandValidationService(datasetProvider, shacl);
        }


        @Bean
        SemanticApplyCommandHandler<TestCommandPayload> testCreateMetadataSetHandler(TestCommandRecorder recorder) {
            return new SemanticApplyCommandHandler<>() {
                @Override
                public String commandId() {
                    return "createMetadataSet";
                }

                @Override
                public Class<TestCommandPayload> payloadType() {
                    return TestCommandPayload.class;
                }

                @Override
                public SemanticValidationPlan semanticValidationPlan() {
                    return SemanticValidationPlan.notRequired();
                }

                @Override
                public LeumitDbCommandResultEnvelope handle(
                        LeumitDbCommandContext context,
                        LeumitDbCommandRequestEnvelope request,
                        TestCommandPayload payload) {
                    recorder.lastPayload.set(payload);
                    return CommandResultFactory.applied(List.of("metadata-set:" + payload.name()))
                            .message("Created " + payload.name())
                            .focus(Map.of("type", "metadataSet", "id", payload.name()))
                            .panel(Map.of("id", "metadata"))
                            .toast(payload.name() + " created")
                            .operationOverlay(Map.of(
                                    "mode", "blocking-operation",
                                    "title", "Create metadata set",
                                    "closePolicy", "allow-background"))
                            .build();
                }
            };
        }
    }
}
