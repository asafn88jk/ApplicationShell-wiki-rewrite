package com.leumitdb.ibmi.profile.commands;

import com.leumitdb.commands.*;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileService;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DeleteConnectionProfileCommandHandler implements SemanticApplyCommandHandler<ProfileIdCommandPayload> {
    private final IbmiConnectionProfileService profiles;
    public DeleteConnectionProfileCommandHandler(IbmiConnectionProfileService profiles) { this.profiles = profiles; }
    public String commandId() { return "deleteConnectionProfile"; }
    public Class<ProfileIdCommandPayload> payloadType() { return ProfileIdCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required("urn:leumitdb:graph:connection-profiles", List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, ProfileIdCommandPayload payload) {
        profiles.deleteProfile(payload.profileId());
        return CommandResultFactory.applied(List.of("connectionProfiles"))
                .message("Connection profile deleted.")
                .changedResources(List.of("connectionProfile:" + payload.profileId()))
                .toast("Connection profile deleted.")
                .build();
    }
}
