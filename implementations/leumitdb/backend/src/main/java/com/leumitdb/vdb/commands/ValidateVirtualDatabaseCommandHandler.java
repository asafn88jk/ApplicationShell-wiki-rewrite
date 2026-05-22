package com.leumitdb.vdb.commands;

import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.vdb.VirtualDatabaseService;
import com.leumitdb.vdb.VirtualDatabaseValidationResult;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ValidateVirtualDatabaseCommandHandler implements SemanticApplyCommandHandler<SaveVirtualDatabaseModelCommandPayload> {
    private final VirtualDatabaseService service;
    public ValidateVirtualDatabaseCommandHandler(VirtualDatabaseService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.vdb.validateWorkingState"; }
    public Class<SaveVirtualDatabaseModelCommandPayload> payloadType() { return SaveVirtualDatabaseModelCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.VDB_WORKING_STATE, List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, SaveVirtualDatabaseModelCommandPayload payload) {
        VirtualDatabaseValidationResult result = service.validateModel(payload.databaseId(), payload.model());
        return CommandResultFactory.previewed(List.of())
                .message(result.status())
                .panel(Map.of("type", "vdbValidation", "result", result))
                .build();
    }
}
