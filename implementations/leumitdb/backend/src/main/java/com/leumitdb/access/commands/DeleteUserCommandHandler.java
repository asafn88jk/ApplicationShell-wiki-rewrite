package com.leumitdb.access.commands;

import com.leumitdb.access.AdminUserService;
import com.leumitdb.commands.*;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DeleteUserCommandHandler implements SemanticApplyCommandHandler<DeleteUserCommandHandler.Payload> {
    public record Payload(@NotNull UUID userId) {}
    private final AdminUserService users;
    public DeleteUserCommandHandler(AdminUserService users) { this.users = users; }
    public String commandId() { return "deleteUser"; }
    public Class<Payload> payloadType() { return Payload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required("urn:leumitdb:graph:users", List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, Payload payload) {
        users.deleteUser(payload.userId());
        return CommandResultFactory.applied(List.of("users"))
                .message("User deleted.")
                .changedResources(List.of("user:" + payload.userId()))
                .toast("User deleted.")
                .build();
    }
}
