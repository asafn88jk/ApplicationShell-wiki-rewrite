package com.leumitdb.avatica;

import com.leumitdb.commands.CommandResultFactory;
import com.leumitdb.commands.LeumitDbCommandContext;
import com.leumitdb.commands.SemanticApplyCommandHandler;
import com.leumitdb.commands.SemanticValidationPlan;
import com.leumitdb.commands.LeumitDbCommandRequestEnvelope;
import com.leumitdb.commands.LeumitDbCommandResultEnvelope;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class StopAvaticaServerCommandHandler implements SemanticApplyCommandHandler<Void> {

    private final LeumitDbAvaticaServer server;

    public StopAvaticaServerCommandHandler(LeumitDbAvaticaServer server) {
        this.server = server;
    }

    @Override
    public String commandId() {
        return "stopAvaticaServer";
    }

    @Override
    public Class<Void> payloadType() {
        return Void.class;
    }

    @Override
    public SemanticValidationPlan semanticValidationPlan() {
        return SemanticValidationPlan.notRequired();
    }

    @Override
    public LeumitDbCommandResultEnvelope handle(
            LeumitDbCommandContext context,
            LeumitDbCommandRequestEnvelope request,
            Void payload) {
        server.stop();
        AvaticaStatus status = server.status();
        return CommandResultFactory.applied(List.of("avaticaServer"))
                .message("Avatica server stopped")
                .panel(panel(status))
                .toast("Avatica server stopped")
                .build();
    }

    private static Map<String, Object> panel(AvaticaStatus status) {
        return Map.of(
                "type", "avaticaServerStatus",
                "running", status.running(),
                "baseUrl", status.baseUrl(),
                "publishedVirtualDatabases", status.publishedVirtualDatabases(),
                "connectionProfiles", status.connectionProfiles());
    }
}
