package com.leumitdb.graph.commands;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.commands.CommandKind;
import com.leumitdb.commands.CommandContractRegistry;
import com.leumitdb.commands.LeumitDbCommandDispatcher;
import com.leumitdb.commands.LeumitDbCommandContext;
import com.leumitdb.commands.LeumitDbCommandRequestEnvelope;
import com.leumitdb.commands.SemanticCommandValidationService;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.semantic.store.DatasetProvider;
import com.leumitdb.semantic.store.InMemoryDatasetProvider;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import com.leumitdb.semantic.validation.ShaclValidationService;
import jakarta.validation.Validation;
import java.util.UUID;
import java.util.List;
import org.apache.jena.rdf.model.ResourceFactory;
import org.junit.jupiter.api.Test;

class GraphLayoutCommandHandlerTest {
    private static final String TYPE = SemanticRecordStore.NS + "GraphLayoutPreference";
    private static final String FIELD_NS = SemanticRecordStore.NS + "field/";

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final DatasetProvider datasetProvider = new InMemoryDatasetProvider();
    private final DatasetTransactionTemplate transactions = new DatasetTransactionTemplate(datasetProvider);
    private final SemanticRecordStore records = new SemanticRecordStore(
            transactions,
            objectMapper);
    private final SaveGraphLayoutCommandHandler save = new SaveGraphLayoutCommandHandler(records);
    private final ResetGraphLayoutCommandHandler reset = new ResetGraphLayoutCommandHandler(records);

    @Test
    void layoutIdentityIncludesDatabaseSchemaAndGraphProjection() {
        UUID databaseId = UUID.randomUUID();
        UUID schemaA = UUID.randomUUID();
        UUID schemaB = UUID.randomUUID();
        GraphLayoutCommandPayload graphA = payload(databaseId, schemaA, "object-graph", 10);
        GraphLayoutCommandPayload graphB = payload(databaseId, schemaB, "object-graph", 20);

        save.handle(context(), request(), graphA);
        save.handle(context(), request(), graphB);

        assertThat(records.count(SemanticGraphs.VDB_WORKING_STATE, TYPE)).isEqualTo(2);
        assertThat(records.find(
                        SemanticGraphs.VDB_WORKING_STATE,
                        TYPE,
                        SaveGraphLayoutCommandHandler.layoutId(graphA),
                        GraphLayoutPreference.class))
                .get()
                .extracting(GraphLayoutPreference::schemaId)
                .isEqualTo(schemaA);
        assertThat(records.find(
                        SemanticGraphs.VDB_WORKING_STATE,
                        TYPE,
                        SaveGraphLayoutCommandHandler.layoutId(graphB),
                        GraphLayoutPreference.class))
                .get()
                .extracting(GraphLayoutPreference::schemaId)
                .isEqualTo(schemaB);
    }

    @Test
    void savePersistsLayoutPreferencesWithoutTopologyNodesOrEdges() {
        UUID databaseId = UUID.randomUUID();
        UUID schemaId = UUID.randomUUID();
        GraphLayoutCommandPayload payload = payload(databaseId, schemaId, "object-graph", 10);

        save.handle(context(), request(), payload);

        assertThat(records.find(
                        SemanticGraphs.VDB_WORKING_STATE,
                        TYPE,
                        SaveGraphLayoutCommandHandler.layoutId(payload),
                        GraphLayoutPreference.class))
                .get()
                .extracting(GraphLayoutPreference::layout)
                .isEqualTo(payload.layout());
        transactions.read(dataset -> {
            var graph = dataset.getNamedModel(SemanticGraphs.VDB_WORKING_STATE);
            var subject = ResourceFactory.createResource(SemanticRecordStore.resourceUri(
                    TYPE,
                    SaveGraphLayoutCommandHandler.layoutId(payload)));
            assertThat(graph.contains(subject, ResourceFactory.createProperty(FIELD_NS + "nodes"))).isFalse();
            assertThat(graph.contains(subject, ResourceFactory.createProperty(FIELD_NS + "edges"))).isFalse();
            return null;
        });
    }

    @Test
    void resetRemovesOnlySelectedGraphProjection() {
        UUID databaseId = UUID.randomUUID();
        UUID schemaId = UUID.randomUUID();
        GraphLayoutCommandPayload left = payload(databaseId, schemaId, "left", 10);
        GraphLayoutCommandPayload right = payload(databaseId, schemaId, "right", 20);
        save.handle(context(), request(), left);
        save.handle(context(), request(), right);

        reset.handle(context(), request(), left);

        assertThat(records.find(
                        SemanticGraphs.VDB_WORKING_STATE,
                        TYPE,
                        SaveGraphLayoutCommandHandler.layoutId(left),
                        GraphLayoutPreference.class))
                .isEmpty();
        assertThat(records.find(
                        SemanticGraphs.VDB_WORKING_STATE,
                        TYPE,
                        SaveGraphLayoutCommandHandler.layoutId(right),
                        GraphLayoutPreference.class))
                .isPresent();
    }

    @Test
    void commandRuntimeRejectsMissingTupleFieldsBeforePersistence() {
        DatasetProvider datasetProvider = new InMemoryDatasetProvider();
        DatasetTransactionTemplate transactions = new DatasetTransactionTemplate(datasetProvider);
        SemanticRecordStore commandRecords = new SemanticRecordStore(transactions, objectMapper);
        LeumitDbCommandDispatcher dispatcher = new LeumitDbCommandDispatcher(
                objectMapper,
                Validation.buildDefaultValidatorFactory().getValidator(),
                new CommandContractRegistry(),
                new SemanticCommandValidationService(datasetProvider, new ShaclValidationService()),
                transactions,
                List.of(new SaveGraphLayoutCommandHandler(commandRecords)));

        var result = dispatcher.dispatch(
                context().user(),
                objectMapper.createObjectNode()
                        .put("commandId", "commands.ibmi.graph.saveLayout")
                        .put("source", "test")
                        .set("payload", objectMapper.createObjectNode().put("graphId", " ")));

        assertThat(result.httpStatus().value()).isEqualTo(400);
        assertThat(result.envelope().status().name()).isEqualTo("rejected");
        assertThat(result.envelope().issues()).extracting(issue -> issue.target().get("field"))
                .contains("payload.databaseId", "payload.schemaId", "payload.graphId");
        assertThat(commandRecords.count(SemanticGraphs.VDB_WORKING_STATE, TYPE)).isZero();
    }

    private GraphLayoutCommandPayload payload(UUID databaseId, UUID schemaId, String graphId, int x) {
        return new GraphLayoutCommandPayload(
                databaseId,
                schemaId,
                graphId,
                objectMapper.createArrayNode().add(objectMapper.createObjectNode().put("id", "node-1").put("x", x)),
                objectMapper.createArrayNode(),
                objectMapper.createObjectNode().put("mode", "manual"),
                objectMapper.createObjectNode().put("selected", "node-1"));
    }

    private static LeumitDbCommandContext context() {
        return new LeumitDbCommandContext(
                new LeumitUser(UUID.randomUUID(), "tester", "{noop}secret", true, true),
                null,
                null);
    }

    private static LeumitDbCommandRequestEnvelope request() {
        return new LeumitDbCommandRequestEnvelope("commands.ibmi.graph.saveLayout", "test", null, null, null, CommandKind.apply, null);
    }
}
