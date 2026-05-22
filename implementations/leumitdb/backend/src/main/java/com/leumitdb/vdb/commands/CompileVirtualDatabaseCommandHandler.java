package com.leumitdb.vdb.commands;

import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.vdb.compile.VdbCompileResult;
import com.leumitdb.vdb.compile.VdbModelCompileService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CompileVirtualDatabaseCommandHandler implements SemanticApplyCommandHandler<VirtualDatabaseIdCommandPayload> {
    private final VdbModelCompileService compileService;
    public CompileVirtualDatabaseCommandHandler(VdbModelCompileService compileService) { this.compileService = compileService; }
    public String commandId() { return "commands.ibmi.vdb.compileSnapshot"; }
    public Class<VirtualDatabaseIdCommandPayload> payloadType() { return VirtualDatabaseIdCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.VDB_SNAPSHOTS, List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, VirtualDatabaseIdCommandPayload payload) {
        VdbCompileResult result = Boolean.TRUE.equals(payload.activateAfterCompile())
                ? compileService.compileAndPublish(payload.databaseId(), context.requireUser().getId())
                : compileService.compile(payload.databaseId(), context.requireUser().getId());
        VdbCompileCommandResponse response = VdbCompileCommandResponse.from(result);
        List<String> resources = new ArrayList<>();
        resources.add("virtualDatabase:" + payload.databaseId());
        result.artifactId().ifPresent(id -> resources.add("vdbArtifact:" + id));
        CommandResultFactory.Builder builder = CommandResultFactory.applied(List.of("virtualDatabases"))
                .message("Virtual database compile result: " + result.status().name())
                .changedResources(resources)
                .panel(Map.of("type", "vdbCompile", "result", response));
        result.artifactId().ifPresent(id -> builder.snapshotId(id.toString()));
        return builder.build();
    }
}
