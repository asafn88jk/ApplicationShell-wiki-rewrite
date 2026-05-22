package com.leumitdb.catalog.relationships.commands;

import com.leumitdb.catalog.relationships.L0RelationshipDeleteImpact;
import com.leumitdb.catalog.relationships.L0RelationshipService;
import com.leumitdb.commands.*;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DeleteRelationshipCommandHandler implements SemanticApplyCommandHandler<RelationshipCommandPayload.IdOnly> {
    private final L0RelationshipService service;
    public DeleteRelationshipCommandHandler(L0RelationshipService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.relationship.delete"; }
    public Class<RelationshipCommandPayload.IdOnly> payloadType() { return RelationshipCommandPayload.IdOnly.class; }
    public SemanticValidationPlan semanticValidationPlan() { return RelationshipCommandSupport.plan(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, RelationshipCommandPayload.IdOnly p) {
        L0RelationshipDeleteImpact impact = service.deleteRelationship(p.relationshipId());
        return CommandResultFactory.applied(List.of("relationships"))
                .message("Relationship deleted.")
                .changedResources(List.of("relationship:" + p.relationshipId()))
                .panel(Map.of("type", "relationshipDelete", "impact", impact))
                .toast("Relationship deleted.")
                .build();
    }
}
