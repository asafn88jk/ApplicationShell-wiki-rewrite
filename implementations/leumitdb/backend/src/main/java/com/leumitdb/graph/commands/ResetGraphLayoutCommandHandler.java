package com.leumitdb.graph.commands;

import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ResetGraphLayoutCommandHandler implements SemanticApplyCommandHandler<GraphLayoutCommandPayload> {
    private static final String TYPE = SemanticRecordStore.NS + "GraphLayoutPreference";
    private final SemanticRecordStore records;
    public ResetGraphLayoutCommandHandler(SemanticRecordStore records) { this.records = records; }
    public String commandId() { return "commands.ibmi.graph.resetLayout"; }
    public Class<GraphLayoutCommandPayload> payloadType() { return GraphLayoutCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return GraphCommandSupport.plan(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, GraphLayoutCommandPayload payload) {
        UUID id = SaveGraphLayoutCommandHandler.layoutId(payload);
        records.delete(SemanticGraphs.VDB_WORKING_STATE, TYPE, id);
        return CommandResultFactory.applied(List.of("graphLayout"))
                .message("Graph layout reset.")
                .changedResources(List.of("graphLayout:" + id))
                .panel(Map.of("type", "graphLayoutReset", "databaseId", String.valueOf(payload.databaseId())))
                .toast("Graph layout reset.")
                .build();
    }
}
