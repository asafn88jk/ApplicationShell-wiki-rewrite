package com.leumitdb.catalog.relationships.commands;

import com.leumitdb.catalog.relationships.L0RelationshipService;
import com.leumitdb.commands.*;
import org.springframework.stereotype.Component;

@Component
public class CreateRelationshipCommandHandler implements SemanticApplyCommandHandler<RelationshipCommandPayload> {
    private final L0RelationshipService service;
    public CreateRelationshipCommandHandler(L0RelationshipService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.relationship.create"; }
    public Class<RelationshipCommandPayload> payloadType() { return RelationshipCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return RelationshipCommandSupport.plan(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, RelationshipCommandPayload p) {
        return RelationshipCommandSupport.saveResult("Relationship created.", service.createRelationship(p.toDraft()));
    }
}
