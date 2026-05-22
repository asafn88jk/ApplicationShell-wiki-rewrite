package com.leumitdb.catalog.relationships.commands;

import com.leumitdb.catalog.relationships.L0RelationshipSnapshot;
import com.leumitdb.catalog.relationships.L0RelationshipService;
import com.leumitdb.commands.*;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OpenRelationshipCommandHandler implements SemanticApplyCommandHandler<RelationshipCommandPayload.IdOnly> {
    private final L0RelationshipService service;
    public OpenRelationshipCommandHandler(L0RelationshipService service) { this.service = service; }
    public String commandId() { return "commands.ibmi.relationship.open"; }
    public Class<RelationshipCommandPayload.IdOnly> payloadType() { return RelationshipCommandPayload.IdOnly.class; }
    public SemanticValidationPlan semanticValidationPlan() { return RelationshipCommandSupport.plan(); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, RelationshipCommandPayload.IdOnly p) {
        L0RelationshipSnapshot rel = service.getRelationship(p.relationshipId());
        if (rel == null) {
            return CommandResultFactory.rejected(List.of(ValidationIssue.commandRuntime(
                    "leumitdb.relationship.notFound",
                    "Relationship was not found.")));
        }
        return CommandResultFactory.previewed(List.of())
                .message("Relationship opened.")
                .focus(Map.of("type", "relationship", "id", p.relationshipId().toString()))
                .panel(Map.of("type", "relationship", "relationship", rel))
                .build();
    }
}
