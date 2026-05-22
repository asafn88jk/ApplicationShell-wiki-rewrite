package com.leumitdb.catalog.commands;

import com.leumitdb.catalog.MetadataCatalogService;
import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class UpdateMetadataSetCommandHandler implements SemanticApplyCommandHandler<UpdateMetadataSetCommandPayload> {
    private final MetadataCatalogService catalog;
    public UpdateMetadataSetCommandHandler(MetadataCatalogService catalog) { this.catalog = catalog; }
    public String commandId() { return "updateMetadataSet"; }
    public Class<UpdateMetadataSetCommandPayload> payloadType() { return UpdateMetadataSetCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.METADATA_IMPORTS, List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, UpdateMetadataSetCommandPayload payload) {
        MetadataSetCommandView view = MetadataSetCommandView.from(catalog.replaceInputs(payload.setId(), CreateMetadataSetCommandHandler.drafts(payload.inputs())));
        return CommandResultFactory.applied(List.of("metadataCatalog"))
                .message("Metadata set inputs updated.")
                .changedResources(List.of("metadataSet:" + view.id()))
                .focus(Map.of("type", "metadataSet", "id", view.id().toString()))
                .panel(Map.of("type", "metadataSet", "metadataSet", view))
                .toast("Metadata set inputs updated.")
                .build();
    }
}
