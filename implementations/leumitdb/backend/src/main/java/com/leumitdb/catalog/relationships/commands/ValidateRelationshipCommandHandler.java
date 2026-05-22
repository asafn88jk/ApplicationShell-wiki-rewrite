package com.leumitdb.catalog.relationships.commands;

import com.leumitdb.catalog.relationships.L0RelationshipService;
import com.leumitdb.commands.*;
import org.springframework.stereotype.Component;

@Component
public class ValidateRelationshipCommandHandler implements SemanticApplyCommandHandler<RelationshipCommandPayload> {
    private final L0RelationshipService service;
    public ValidateRelationshipCommandHandler(L0RelationshipService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.relationship.validate"; }
    public Class<RelationshipCommandPayload> payloadType() { return RelationshipCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return RelationshipCommandSupport.plan(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, RelationshipCommandPayload p) {
        return RelationshipCommandSupport.validateResult("Relationship validation completed.", service.validateRelationship(p.toDraft()));
    }
}
