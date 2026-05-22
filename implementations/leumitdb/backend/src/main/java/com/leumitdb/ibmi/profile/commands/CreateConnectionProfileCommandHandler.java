package com.leumitdb.ibmi.profile.commands;

import com.leumitdb.commands.*;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileService;
import com.leumitdb.ibmi.profile.dto.ConnectionProfileView;
import com.leumitdb.ibmi.profile.dto.CreateConnectionProfileRequest;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CreateConnectionProfileCommandHandler implements SemanticApplyCommandHandler<CreateConnectionProfileRequest> {
    private final IbmiConnectionProfileService profiles;
    public CreateConnectionProfileCommandHandler(IbmiConnectionProfileService profiles) { this.profiles = profiles; }
    public String commandId() { return "createConnectionProfile"; }
    public Class<CreateConnectionProfileRequest> payloadType() { return CreateConnectionProfileRequest.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required("urn:leumitdb:graph:connection-profiles", List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, CreateConnectionProfileRequest payload) {
        ConnectionProfileView profile = profiles.createProfile(payload);
        return CommandResultFactory.applied(List.of("connectionProfiles"))
                .message("Connection profile created.")
                .changedResources(List.of("connectionProfile:" + profile.id()))
                .focus(Map.of("type", "connectionProfile", "profileId", profile.id().toString()))
                .panel(Map.of("type", "connectionProfile", "profile", profile))
                .toast("Connection profile created.")
                .build();
    }
}
