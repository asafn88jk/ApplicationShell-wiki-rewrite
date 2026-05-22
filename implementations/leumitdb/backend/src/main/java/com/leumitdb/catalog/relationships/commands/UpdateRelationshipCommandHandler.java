package com.leumitdb.catalog.relationships.commands;

import com.leumitdb.catalog.relationships.L0RelationshipService;
import com.leumitdb.commands.*;
import org.springframework.stereotype.Component;

@Component
public class UpdateRelationshipCommandHandler implements SemanticApplyCommandHandler<RelationshipCommandPayload> {
    private final L0RelationshipService service;
    public UpdateRelationshipCommandHandler(L0RelationshipService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.relationship.update"; }
    public Class<RelationshipCommandPayload> payloadType() { return RelationshipCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return RelationshipCommandSupport.plan(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, RelationshipCommandPayload p) {
        return RelationshipCommandSupport.saveResult("Relationship updated.", service.updateRelationship(p.relationshipId(), p.toDraft()));
    }
}
