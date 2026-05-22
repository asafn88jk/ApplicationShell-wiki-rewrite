package com.leumitdb.commands;

import com.fasterxml.jackson.databind.JsonNode;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.vdb.VirtualDatabaseSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualFieldSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualObjectSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualSchemaSnapshot;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Explicit backend ownership for canonical shell commands that are not yet backed by a deeper domain service.
 *
 * <p>Cheap read/open/validation commands use existing semantic working-state records. Mutating commands are implemented
 * only when they can update the semantic model truthfully; otherwise they reject with a stable not-implemented issue
 * instead of pretending to work.
 */
final class CanonicalSurfaceCommandHandlers {
    private CanonicalSurfaceCommandHandlers() {}

    abstract static class Preview implements SemanticApplyCommandHandler<JsonNode> {
        private final String commandId;
        private final String panelType;
        private final String message;

        Preview(String commandId, String panelType, String message) {
            this.commandId = commandId;
            this.panelType = panelType;
            this.message = message;
        }

        public String commandId() { return commandId; }
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }

        public LeumitDbCommandResultEnvelope handle(
                LeumitDbCommandContext context,
                LeumitDbCommandRequestEnvelope request,
                JsonNode payload) {
            return CommandResultFactory.previewed(List.of())
                    .message(message)
                    .focus(Map.of("type", panelType, "payload", payload))
                    .panel(Map.of("type", panelType, "payload", payload))
                    .build();
        }
    }

    abstract static class ExplicitlyRejected implements SemanticApplyCommandHandler<JsonNode> {
        private final String commandId;
        private final String reason;

        ExplicitlyRejected(String commandId) {
            this(commandId, commandId + " is contract-registered but has no semantic mutation service yet.");
        }

        ExplicitlyRejected(String commandId, String reason) {
            this.commandId = commandId;
            this.reason = reason;
        }

        public String commandId() { return commandId; }
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }

        public LeumitDbCommandResultEnvelope handle(
                LeumitDbCommandContext context,
                LeumitDbCommandRequestEnvelope request,
                JsonNode payload) {
            return CommandResultFactory.rejected(List.of(ValidationIssue.commandRuntime(
                    "leumitdb.command.notImplemented",
                    reason)));
        }
    }

    abstract static class VdbMutation implements SemanticApplyCommandHandler<JsonNode> {
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() {
            return SemanticValidationPlan.required(SemanticGraphs.VDB_WORKING_STATE, List.of("shacl/semantic-shapes.ttl"));
        }
    }

    @Component
    static class ColumnOpen implements SemanticApplyCommandHandler<JsonNode> {
        private final CanonicalSurfaceCommandService service;
        ColumnOpen(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.column.open"; }
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            VirtualFieldSnapshot column = service.requireColumn(payload, request);
            return CommandResultFactory.previewed(List.of())
                    .message("Column opened.")
                    .focus(Map.of("type", "column", "id", column.id().toString()))
                    .panel(Map.of("type", "columnOpen", "column", column))
                    .build();
        }
    }
    @Component static class ColumnSuggestFunction extends Preview { ColumnSuggestFunction() { super("commands.ibmi.column.suggestFunction", "columnFunctionSuggestions", "Column function suggestions prepared."); } }
    @Component static class ColumnSuggestMapping extends Preview { ColumnSuggestMapping() { super("commands.ibmi.column.suggestMapping", "columnMappingSuggestions", "Column mapping suggestions prepared."); } }
    @Component static class ColumnValidate extends Preview { ColumnValidate() { super("commands.ibmi.column.validate", "columnValidation", "Column validation completed."); } }
    @Component static class ColumnUpdateMapping extends ExplicitlyRejected { ColumnUpdateMapping() { super("commands.ibmi.column.updateMapping"); } }

    @Component static class MetadataOpenSnapshot extends Preview { MetadataOpenSnapshot() { super("commands.ibmi.metadata.openSnapshot", "metadataSnapshot", "Metadata snapshot opened."); } }
    @Component static class MetadataValidateSnapshot extends Preview { MetadataValidateSnapshot() { super("commands.ibmi.metadata.validateSnapshot", "metadataSnapshotValidation", "Metadata snapshot validation completed."); } }

    @Component
    static class SchemaOpen implements SemanticApplyCommandHandler<JsonNode> {
        private final CanonicalSurfaceCommandService service;
        SchemaOpen(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.schema.open"; }
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            VirtualSchemaSnapshot schema = service.requireSchema(payload, request);
            return CommandResultFactory.previewed(List.of())
                    .message("Schema opened.")
                    .focus(Map.of("type", "schema", "id", schema.id().toString()))
                    .panel(Map.of("type", "schemaOpen", "schema", schema))
                    .build();
        }
    }
    @Component
    static class SchemaValidate implements SemanticApplyCommandHandler<JsonNode> {
        private final CanonicalSurfaceCommandService service;
        SchemaValidate(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.schema.validate"; }
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            List<ValidationIssue> issues = service.validateSchema(payload, request);
            return CommandResultFactory.previewed(List.of())
                    .message(issues.isEmpty() ? "Schema validation completed." : "Schema validation found issues.")
                    .issues(issues)
                    .panel(Map.of("type", "schemaValidation", "issues", issues))
                    .build();
        }
    }
    @Component
    static class SchemaCreate extends VdbMutation {
        private final CanonicalSurfaceCommandService service;
        SchemaCreate(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.schema.create"; }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            context.requireUser();
            VirtualSchemaSnapshot schema = service.createSchema(payload, request);
            return CommandResultFactory.applied(List.of("virtualDatabases"))
                    .message("Schema created.")
                    .changedResources(List.of("schema:" + schema.id()))
                    .focus(Map.of("type", "schema", "id", schema.id().toString()))
                    .panel(Map.of("type", "schemaOpen", "schema", schema))
                    .toast("Schema created.")
                    .build();
        }
    }
    @Component
    static class SchemaDelete extends VdbMutation {
        private final CanonicalSurfaceCommandService service;
        SchemaDelete(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.schema.delete"; }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            context.requireUser();
            VirtualSchemaSnapshot schema = service.deleteSchema(payload, request);
            return CommandResultFactory.applied(List.of("virtualDatabases"))
                    .message("Schema deleted.")
                    .changedResources(List.of("schema:" + schema.id()))
                    .toast("Schema deleted.")
                    .build();
        }
    }
    @Component
    static class SchemaRename extends VdbMutation {
        private final CanonicalSurfaceCommandService service;
        SchemaRename(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.schema.rename"; }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            context.requireUser();
            VirtualSchemaSnapshot schema = service.renameSchema(payload, request);
            return CommandResultFactory.applied(List.of("virtualDatabases"))
                    .message("Schema renamed.")
                    .changedResources(List.of("schema:" + schema.id()))
                    .focus(Map.of("type", "schema", "id", schema.id().toString()))
                    .panel(Map.of("type", "schemaOpen", "schema", schema))
                    .toast("Schema renamed.")
                    .build();
        }
    }
    @Component static class SchemaSetColor extends ExplicitlyRejected {
        SchemaSetColor() { super("commands.ibmi.schema.setColor", "commands.ibmi.schema.setColor is registered, but VirtualSchemaSnapshot has no persisted color field yet."); }
    }

    @Component static class SourceFieldOpen extends Preview { SourceFieldOpen() { super("commands.ibmi.sourceField.open", "sourceFieldOpen", "Source field opened."); } }
    @Component
    static class SqlObjectOpen implements SemanticApplyCommandHandler<JsonNode> {
        private final CanonicalSurfaceCommandService service;
        SqlObjectOpen(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.sqlObject.open"; }
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            VirtualObjectSnapshot object = service.requireSqlObject(payload, request);
            return CommandResultFactory.previewed(List.of())
                    .message("SQL object opened.")
                    .focus(Map.of("type", "sqlObject", "id", object.id().toString()))
                    .panel(Map.of("type", "sqlObjectOpen", "object", object))
                    .build();
        }
    }

    @Component
    static class VdbOpen implements SemanticApplyCommandHandler<JsonNode> {
        private final CanonicalSurfaceCommandService service;
        VdbOpen(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.vdb.open"; }
        public Class<JsonNode> payloadType() { return JsonNode.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SemanticValidationPlan.notRequired(); }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            VirtualDatabaseSnapshot database = service.openDatabase(payload, request);
            return CommandResultFactory.previewed(List.of())
                    .message("Virtual database opened.")
                    .focus(Map.of("type", "virtualDatabase", "id", database.id().toString()))
                    .panel(Map.of("type", "virtualDatabaseOpen", "database", database))
                    .build();
        }
    }
    @Component
    static class VdbActivateSnapshot extends VdbMutation {
        private final CanonicalSurfaceCommandService service;
        VdbActivateSnapshot(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.vdb.activateSnapshot"; }
        public SemanticValidationPlan semanticValidationPlan() {
            return SemanticValidationPlan.required(SemanticGraphs.VDB_SNAPSHOTS, List.of("shacl/semantic-shapes.ttl"));
        }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            UUID databaseId = service.activateSnapshot(payload, context.requireUser().getId());
            return CommandResultFactory.applied(List.of("virtualDatabases"))
                    .message("Virtual database snapshot activated.")
                    .changedResources(List.of("virtualDatabase:" + databaseId))
                    .focus(Map.of("type", "virtualDatabase", "id", databaseId.toString()))
                    .toast("Snapshot activated.")
                    .build();
        }
    }
    @Component
    static class VdbRename extends VdbMutation {
        private final CanonicalSurfaceCommandService service;
        VdbRename(CanonicalSurfaceCommandService service) { this.service = service; }
        public String commandId() { return "commands.ibmi.vdb.rename"; }
        public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext context, LeumitDbCommandRequestEnvelope request, JsonNode payload) {
            context.requireUser();
            VirtualDatabaseSnapshot database = service.renameDatabase(payload, request);
            return CommandResultFactory.applied(List.of("virtualDatabases"))
                    .message("Virtual database renamed.")
                    .changedResources(List.of("virtualDatabase:" + database.id()))
                    .focus(Map.of("type", "virtualDatabase", "id", database.id().toString()))
                    .panel(Map.of("type", "virtualDatabaseOpen", "database", database))
                    .toast("Virtual database renamed.")
                    .build();
        }
    }
}
