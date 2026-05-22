package com.leumitdb.ibmi.runtime.commands;

import com.leumitdb.commands.*;
import com.leumitdb.ibmi.runtime.RuntimeConnectionResponse;
import com.leumitdb.ibmi.runtime.RuntimeConnectionService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DisconnectConnectionProfileCommandHandler implements SemanticApplyCommandHandler<Void> {
    private final RuntimeConnectionService runtime;
    public DisconnectConnectionProfileCommandHandler(RuntimeConnectionService runtime) { this.runtime = runtime; }
    public String commandId() { return "disconnectConnectionProfile"; }
    public Class<Void> payloadType() { return Void.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, Void payload) {
        RuntimeConnectionResponse response = runtime.disconnect();
        Map<String, Object> panel = new LinkedHashMap<>();
        panel.put("type", "disconnectConnectionProfile");
        panel.put("activeRuntimeConnection", response.activeRuntimeConnection());
        return CommandResultFactory.applied(List.of("activeRuntimeConnection"))
                .message("Runtime connection disconnected.")
                .changedResources(List.of("activeRuntimeConnection"))
                .panel(panel)
                .toast("Runtime connection disconnected.")
                .build();
    }
}
