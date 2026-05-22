package com.leumitdb.vdb.commands;

import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.vdb.VirtualDatabaseSaveResult;
import com.leumitdb.vdb.VdbValidationIssue;
import com.leumitdb.vdb.VirtualDatabaseService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SaveVirtualDatabaseModelCommandHandler implements SemanticApplyCommandHandler<SaveVirtualDatabaseModelCommandPayload> {
    private final VirtualDatabaseService service;
    public SaveVirtualDatabaseModelCommandHandler(VirtualDatabaseService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.vdb.saveState"; }
    public Class<SaveVirtualDatabaseModelCommandPayload> payloadType() { return SaveVirtualDatabaseModelCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.VDB_WORKING_STATE, List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, SaveVirtualDatabaseModelCommandPayload payload) {
        VirtualDatabaseSaveResult result = service.replaceModel(payload.databaseId(), payload.model());
        if ("REJECTED".equals(result.status())) {
            return CommandResultFactory.rejected(result.issues().stream()
                    .map(SaveVirtualDatabaseModelCommandHandler::validationIssue)
                    .toList());
        }
        return CommandResultFactory.applied(List.of("virtualDatabases"))
                .message(result.status())
                .changedResources(List.of("virtualDatabase:" + payload.databaseId()))
                .panel(Map.of("type", "vdbSave", "result", result))
                .build();
    }

    private static ValidationIssue validationIssue(VdbValidationIssue issue) {
        return new ValidationIssue(
                issue.severity(),
                issue.code(),
                issue.message(),
                issue.target(),
                issue.source(),
                null);
    }
}
