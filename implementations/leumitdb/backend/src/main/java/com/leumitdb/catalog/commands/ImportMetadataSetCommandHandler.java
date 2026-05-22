package com.leumitdb.catalog.commands;

import com.leumitdb.catalog.MetadataCatalogImportResult;
import com.leumitdb.catalog.MetadataCatalogService;
import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ImportMetadataSetCommandHandler implements SemanticApplyCommandHandler<MetadataSetIdCommandPayload> {
    private final MetadataCatalogService catalog;
    public ImportMetadataSetCommandHandler(MetadataCatalogService catalog) { this.catalog = catalog; }
    public String commandId() { return "commands.ibmi.metadata.import"; }
    public Class<MetadataSetIdCommandPayload> payloadType() { return MetadataSetIdCommandPayload.class; }
    public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.required(SemanticGraphs.METADATA_IMPORTS, List.of("shacl/semantic-shapes.ttl")); }
    public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, MetadataSetIdCommandPayload payload) {
        MetadataCatalogImportResult result = catalog.importSet(payload.setId());
        MetadataCatalogImportResult response = result;
        return CommandResultFactory.applied(List.of("metadataCatalog"))
                .message(result.message())
                .changedResources(List.of("metadataSet:" + payload.setId()))
                .panel(Map.of("type", "metadataImport", "result", response))
                .toast(result.message())
                .build();
    }
}
