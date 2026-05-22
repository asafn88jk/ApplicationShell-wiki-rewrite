package com.leumitdb.graph.commands;

import com.leumitdb.commands.*;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

final class ShellGraphCommandHandlers {
    private ShellGraphCommandHandlers() {}

    static LeumitDbCommandResultEnvelope panel(String type, GraphLayoutCommandPayload payload, String message) {
        return CommandResultFactory.previewed(List.of())
                .message(message)
                .focus(Map.of("type", type, "databaseId", String.valueOf(payload.databaseId()), "schemaId", String.valueOf(payload.schemaId())))
                .panel(Map.of("type", type, "payload", payload))
                .build();
    }

    @Component
    static class Open implements SemanticApplyCommandHandler<GraphLayoutCommandPayload> {
        public String commandId() { return "commands.ibmi.graph.open"; }
        public Class<GraphLayoutCommandPayload> payloadType() { return GraphLayoutCommandPayload.class; }
        public SemanticValidationPlan semanticValidationPlan() { return GraphCommandSupport.plan(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, GraphLayoutCommandPayload p) { return panel("graphOpen", p, "Graph opened."); }
    }
    @Component
    static class FocusObject implements SemanticApplyCommandHandler<GraphLayoutCommandPayload> {
        public String commandId() { return "commands.ibmi.graph.focusObject"; }
        public Class<GraphLayoutCommandPayload> payloadType() { return GraphLayoutCommandPayload.class; }
        public SemanticValidationPlan semanticValidationPlan() { return GraphCommandSupport.plan(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, GraphLayoutCommandPayload p) { return panel("graphFocusObject", p, "Graph object focused."); }
    }
    @Component
    static class Validate implements SemanticApplyCommandHandler<GraphLayoutCommandPayload> {
        public String commandId() { return "commands.ibmi.graph.validate"; }
        public Class<GraphLayoutCommandPayload> payloadType() { return GraphLayoutCommandPayload.class; }
        public SemanticValidationPlan semanticValidationPlan() { return GraphCommandSupport.plan(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, GraphLayoutCommandPayload p) { return panel("graphValidation", p, "Graph validation completed."); }
    }
    @Component
    static class AutoArrange implements SemanticApplyCommandHandler<GraphLayoutCommandPayload> {
        public String commandId() { return "commands.ibmi.graph.autoArrange"; }
        public Class<GraphLayoutCommandPayload> payloadType() { return GraphLayoutCommandPayload.class; }
        public SemanticValidationPlan semanticValidationPlan() { return GraphCommandSupport.plan(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, GraphLayoutCommandPayload p) { return panel("graphAutoArrange", p, "Graph auto-arranged."); }
    }
    @Component
    static class AutoArrangeSchema implements SemanticApplyCommandHandler<GraphLayoutCommandPayload> {
        public String commandId() { return "commands.ibmi.graph.autoArrangeSchema"; }
        public Class<GraphLayoutCommandPayload> payloadType() { return GraphLayoutCommandPayload.class; }
        public SemanticValidationPlan semanticValidationPlan() { return GraphCommandSupport.plan(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, GraphLayoutCommandPayload p) { return panel("graphAutoArrangeSchema", p, "Schema graph auto-arranged."); }
    }
}
