package com.leumitdb.vdb.commands;

import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.vdb.VirtualDatabaseService;
import com.leumitdb.vdb.VirtualDatabaseSnapshot;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CreateVirtualDatabaseCommandHandler implements SemanticApplyCommandHandler<CreateVirtualDatabaseCommandPayload> {
    private final VirtualDatabaseService service;
    public CreateVirtualDatabaseCommandHandler(VirtualDatabaseService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.vdb.create"; }
    public Class<CreateVirtualDatabaseCommandPayload> payloadType() { return CreateVirtualDatabaseCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.VDB_WORKING_STATE, List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, CreateVirtualDatabaseCommandPayload payload) {
        VirtualDatabaseSnapshot database = service.createDatabase(payload.name(), payload.displayName(), payload.description());
        return CommandResultFactory.applied(List.of("virtualDatabases"))
                .message("Virtual database created.")
                .changedResources(List.of("virtualDatabase:" + database.id()))
                .focus(Map.of("type", "virtualDatabase", "id", database.id().toString()))
                .panel(Map.of("type", "virtualDatabase", "database", database))
                .toast("Virtual database created.")
                .build();
    }
}
