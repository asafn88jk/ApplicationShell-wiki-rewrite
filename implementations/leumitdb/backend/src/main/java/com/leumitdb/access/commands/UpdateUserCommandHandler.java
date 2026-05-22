package com.leumitdb.access.commands;

import com.leumitdb.access.AdminUserService;
import com.leumitdb.access.dto.UpdateUserRequest;
import com.leumitdb.access.dto.UserView;
import com.leumitdb.commands.*;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class UpdateUserCommandHandler implements SemanticApplyCommandHandler<UpdateUserCommandPayload> {
    private final AdminUserService users;
    public UpdateUserCommandHandler(AdminUserService users) { this.users = users; }
    public String commandId() { return "updateUser"; }
    public Class<UpdateUserCommandPayload> payloadType() { return UpdateUserCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required("urn:leumitdb:graph:users", List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, UpdateUserCommandPayload payload) {
        UserView user = users.updateUser(payload.userId(), new UpdateUserRequest(payload.password(), payload.enabled(), payload.admin()));
        return CommandResultFactory.applied(List.of("users"))
                .message("User updated.")
                .changedResources(List.of("user:" + user.id()))
                .panel(Map.of("type", "user", "user", user))
                .toast("User updated.")
                .build();
    }
}
