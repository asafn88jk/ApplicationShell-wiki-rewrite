package com.leumitdb.ibmi.runtime.commands;

import com.leumitdb.commands.*;
import com.leumitdb.ibmi.profile.commands.ProfileIdCommandPayload;
import com.leumitdb.ibmi.runtime.RuntimeConnectionResponse;
import com.leumitdb.ibmi.runtime.RuntimeConnectionService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ConnectConnectionProfileCommandHandler implements SemanticApplyCommandHandler<ProfileIdCommandPayload> {
    private final RuntimeConnectionService runtime;
    public ConnectConnectionProfileCommandHandler(RuntimeConnectionService runtime) { this.runtime = runtime; }
    public String commandId() { return "connectConnectionProfile"; }
    public Class<ProfileIdCommandPayload> payloadType() { return ProfileIdCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, ProfileIdCommandPayload payload) {
        RuntimeConnectionResponse response = runtime.connectForUi(payload.profileId());
        Map<String, Object> panel = new LinkedHashMap<>();
        panel.put("type", "connectConnectionProfile");
        panel.put("activeRuntimeConnection", response.activeRuntimeConnection());
        panel.put("operation", response.operation());
        return CommandResultFactory.applied(List.of("activeRuntimeConnection"))
                .message(response.operation() == null ? "Runtime connection updated." : response.operation().message())
                .operationId(response.operation() == null ? null : response.operation().operationId())
                .changedResources(List.of("activeRuntimeConnection", "connectionProfile:" + payload.profileId()))
                .panel(panel)
                .operationOverlay(response.operation() == null ? null : Map.of("type", "connectionCheck", "operation", response.operation()))
                .build();
    }
}
