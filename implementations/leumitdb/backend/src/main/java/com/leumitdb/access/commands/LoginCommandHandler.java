package com.leumitdb.access.commands;

import com.leumitdb.access.UserSessionService;
import com.leumitdb.access.dto.LoginRequest;
import com.leumitdb.access.dto.LoginResponse;
import com.leumitdb.commands.CommandResultFactory;
import com.leumitdb.commands.LeumitDbCommandContext;
import com.leumitdb.commands.LeumitDbCommandRequestEnvelope;
import com.leumitdb.commands.LeumitDbCommandResultEnvelope;
import com.leumitdb.commands.SemanticApplyCommandHandler;
import com.leumitdb.commands.SemanticValidationPlan;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LoginCommandHandler implements SemanticApplyCommandHandler<LoginRequest> {

    private final UserSessionService sessions;

    public LoginCommandHandler(UserSessionService sessions) {
        this.sessions = sessions;
    }

    @Override
    public String commandId() { return "login"; }

    @Override
    public Class<LoginRequest> payloadType() { return LoginRequest.class; }

    @Override
    public SemanticValidationPlan semanticValidationPlan() {
        return SemanticValidationPlan.notRequired();
    }

    @Override
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, LoginRequest payload) {
        LoginResponse response = sessions.login(payload, context.servletRequest(), context.servletResponse());
        return CommandResultFactory.applied(List.of("session"))
                .message("Signed in.")
                .panel(Map.of("type", "login", "user", response.user()))
                .build();
    }
}
