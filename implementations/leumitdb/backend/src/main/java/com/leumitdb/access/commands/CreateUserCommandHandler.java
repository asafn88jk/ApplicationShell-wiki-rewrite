package com.leumitdb.access.commands;

import com.leumitdb.access.AdminUserService;
import com.leumitdb.access.dto.CreateUserRequest;
import com.leumitdb.access.dto.UserView;
import com.leumitdb.commands.*;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CreateUserCommandHandler implements SemanticApplyCommandHandler<CreateUserRequest> {
    private final AdminUserService users;
    public CreateUserCommandHandler(AdminUserService users) { this.users = users; }
    public String commandId() { return "createUser"; }
    public Class<CreateUserRequest> payloadType() { return CreateUserRequest.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required("urn:leumitdb:graph:users", List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, CreateUserRequest payload) {
        UserView user = users.createUser(payload);
        return CommandResultFactory.applied(List.of("users"))
                .message("User created.")
                .changedResources(List.of("user:" + user.id()))
                .panel(Map.of("type", "user", "user", user))
                .toast("User created.")
                .build();
    }
}
