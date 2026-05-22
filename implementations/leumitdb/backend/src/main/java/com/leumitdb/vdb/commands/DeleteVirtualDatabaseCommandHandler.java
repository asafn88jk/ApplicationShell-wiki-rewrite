package com.leumitdb.vdb.commands;

import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.vdb.VirtualDatabaseService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DeleteVirtualDatabaseCommandHandler implements SemanticApplyCommandHandler<VirtualDatabaseIdCommandPayload> {
    private final VirtualDatabaseService service;

    public DeleteVirtualDatabaseCommandHandler(VirtualDatabaseService service) {
        this.service = service;
    }

    public String commandId() { return "commands.ibmi.vdb.delete"; }
    public Class<VirtualDatabaseIdCommandPayload> payloadType() { return VirtualDatabaseIdCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.VDB_WORKING_STATE, List.of("shacl/semantic-shapes.ttl")); }

    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, VirtualDatabaseIdCommandPayload payload) {
        service.deleteDatabase(payload.databaseId());
        return CommandResultFactory.applied(List.of("virtualDatabases"))
                .message("Virtual database deleted.")
                .changedResources(List.of("virtualDatabase:" + payload.databaseId()))
                .focus(Map.of("type", "virtualDatabases"))
                .toast("Virtual database deleted.")
                .build();
    }
}
