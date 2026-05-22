package com.leumitdb.catalog.commands;

import com.leumitdb.catalog.*;
import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CreateMetadataSetCommandHandler implements SemanticApplyCommandHandler<CreateMetadataSetCommandPayload> {
    private final MetadataCatalogService catalog;
    public CreateMetadataSetCommandHandler(MetadataCatalogService catalog) { this.catalog = catalog; }
    public String commandId() { return "createMetadataSet"; }
    public Class<CreateMetadataSetCommandPayload> payloadType() { return CreateMetadataSetCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.METADATA_IMPORTS, List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, CreateMetadataSetCommandPayload payload) {
        MetadataSetRow set = catalog.createSet(payload.name(), payload.displayName(), payload.description());
        MetadataSetCommandView view = MetadataSetCommandView.from(set, List.of(), List.of());
        if (payload.inputs() != null && !payload.inputs().isEmpty()) {
            view = MetadataSetCommandView.from(catalog.replaceInputs(set.id(), drafts(payload.inputs())));
        }
        return CommandResultFactory.applied(List.of("metadataCatalog"))
                .message("Metadata set created.")
                .changedResources(List.of("metadataSet:" + view.id()))
                .focus(Map.of("type", "metadataSet", "id", view.id().toString()))
                .panel(Map.of("type", "metadataSet", "metadataSet", view))
                .toast("Metadata set created.")
                .build();
    }
    static List<MetadataSetInputDraft> drafts(List<MetadataSetInputCommandPayload> inputs) {
        return inputs == null ? List.of() : inputs.stream().map(input -> new MetadataSetInputDraft(
                input.sqlSchema(), input.sqlName(),
                input.includeRelatedAccessPaths() == null || input.includeRelatedAccessPaths(),
                input.includeRelatedDerivedRelations() != null && input.includeRelatedDerivedRelations())).toList();
    }
}
