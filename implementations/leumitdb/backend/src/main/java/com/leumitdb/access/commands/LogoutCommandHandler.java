package com.leumitdb.access.commands;

import com.leumitdb.access.UserSessionService;
import com.leumitdb.commands.CommandResultFactory;
import com.leumitdb.commands.LeumitDbCommandContext;
import com.leumitdb.commands.LeumitDbCommandRequestEnvelope;
import com.leumitdb.commands.LeumitDbCommandResultEnvelope;
import com.leumitdb.commands.SemanticApplyCommandHandler;
import com.leumitdb.commands.SemanticValidationPlan;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LogoutCommandHandler implements SemanticApplyCommandHandler<Void> {

    private final UserSessionService sessions;

    public LogoutCommandHandler(UserSessionService sessions) { this.sessions = sessions; }

    @Override
    public String commandId() { return "logout"; }

    @Override
    public Class<Void> payloadType() { return Void.class; }

    @Override
    public SemanticValidationPlan semanticValidationPlan() {
        return SemanticValidationPlan.notRequired();
    }

    @Override
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, Void payload) {
        sessions.logout(context.servletRequest(), context.servletResponse());
        return CommandResultFactory.applied(List.of("session")).message("Signed out.").build();
    }
}
