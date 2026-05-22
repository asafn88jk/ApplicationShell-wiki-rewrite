package com.leumitdb.graph.commands;

import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class SaveGraphLayoutCommandHandler implements SemanticApplyCommandHandler<GraphLayoutCommandPayload> {
    private static final String TYPE = SemanticRecordStore.NS + "GraphLayoutPreference";
    private final SemanticRecordStore records;
    public SaveGraphLayoutCommandHandler(SemanticRecordStore records) { this.records = records; }
    public String commandId() { return "commands.ibmi.graph.saveLayout"; }
    public Class<GraphLayoutCommandPayload> payloadType() { return GraphLayoutCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return GraphCommandSupport.plan(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, GraphLayoutCommandPayload payload) {
        UUID id = layoutId(payload);
        GraphLayoutPreference pref = new GraphLayoutPreference(
                id,
                payload.databaseId(),
                payload.schemaId(),
                payload.graphId(),
                payload.layout(),
                Instant.now());
        records.save(SemanticGraphs.VDB_WORKING_STATE, TYPE, id, pref);
        return CommandResultFactory.applied(List.of("graphLayout"))
                .message("Graph layout saved.")
                .changedResources(List.of("graphLayout:" + id))
                .panel(Map.of("type", "graphLayout", "layout", pref))
                .toast("Graph layout saved.")
                .build();
    }

    static UUID layoutId(GraphLayoutCommandPayload payload) {
        String key = "%s|%s|%s".formatted(
                payload.databaseId(),
                payload.schemaId(),
                payload.graphId() == null || payload.graphId().isBlank() ? "default" : payload.graphId().trim());
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }
}
