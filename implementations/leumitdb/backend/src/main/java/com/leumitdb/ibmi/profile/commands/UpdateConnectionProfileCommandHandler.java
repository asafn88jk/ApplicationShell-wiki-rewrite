package com.leumitdb.ibmi.profile.commands;

import com.leumitdb.commands.*;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileService;
import com.leumitdb.ibmi.profile.dto.ConnectionProfileView;
import com.leumitdb.ibmi.profile.dto.UpdateConnectionProfileRequest;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class UpdateConnectionProfileCommandHandler implements SemanticApplyCommandHandler<UpdateConnectionProfileCommandPayload> {
    private final IbmiConnectionProfileService profiles;
    public UpdateConnectionProfileCommandHandler(IbmiConnectionProfileService profiles) { this.profiles = profiles; }
    public String commandId() { return "updateConnectionProfile"; }
    public Class<UpdateConnectionProfileCommandPayload> payloadType() { return UpdateConnectionProfileCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required("urn:leumitdb:graph:connection-profiles", List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, UpdateConnectionProfileCommandPayload payload) {
        ConnectionProfileView profile = profiles.updateProfile(payload.profileId(), new UpdateConnectionProfileRequest(payload.name(), payload.host(), payload.defaultSchema(), payload.tlsEnabled(), payload.ibmiUsername(), payload.ibmiPassword()));
        return CommandResultFactory.applied(List.of("connectionProfiles"))
                .message("Connection profile saved.")
                .changedResources(List.of("connectionProfile:" + profile.id()))
                .focus(Map.of("type", "connectionProfile", "profileId", profile.id().toString()))
                .panel(Map.of("type", "connectionProfile", "profile", profile))
                .toast("Connection profile saved.")
                .build();
    }
}
