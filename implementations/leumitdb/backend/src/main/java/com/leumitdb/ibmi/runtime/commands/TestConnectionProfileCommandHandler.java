package com.leumitdb.ibmi.runtime.commands;

import com.leumitdb.commands.*;
import com.leumitdb.ibmi.profile.commands.ProfileIdCommandPayload;
import com.leumitdb.ibmi.runtime.ConnectionCheckResult;
import com.leumitdb.ibmi.runtime.RuntimeConnectionService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class TestConnectionProfileCommandHandler implements SemanticApplyCommandHandler<ProfileIdCommandPayload> {
    private final RuntimeConnectionService runtime;
    public TestConnectionProfileCommandHandler(RuntimeConnectionService runtime) { this.runtime = runtime; }
    public String commandId() { return "commands.ibmi.connection.test"; }
    public Class<ProfileIdCommandPayload> payloadType() { return ProfileIdCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, ProfileIdCommandPayload payload) {
        ConnectionCheckResult op = runtime.testConnectionForUi(payload.profileId());
        return CommandResultFactory.applied(List.of())
                .message(op.message())
                .operationId(op.operationId())
                .panel(Map.of("type", "connectionCheck", "operation", op))
                .operationOverlay(Map.of("type", "connectionCheck", "operation", op))
                .build();
    }
}
