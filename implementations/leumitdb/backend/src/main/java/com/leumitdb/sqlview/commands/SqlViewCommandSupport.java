package com.leumitdb.sqlview.commands;

import com.leumitdb.api.vdb.VirtualDatabaseRequests;
import com.leumitdb.commands.*;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.vdb.VdbValidationIssue;
import com.leumitdb.vdb.VirtualDatabaseSaveResult;
import com.leumitdb.vdb.VirtualDatabaseService;
import com.leumitdb.vdb.VirtualDatabaseValidationResult;
import java.util.List;
import java.util.UUID;
import java.util.Map;

final class SqlViewCommandSupport {
    private SqlViewCommandSupport() {}
    static SemanticValidationPlan plan() { return SemanticValidationPlan.required(SemanticGraphs.VDB_WORKING_STATE, List.of("shacl/semantic-shapes.ttl")); }
    static LeumitDbCommandResultEnvelope save(VirtualDatabaseService service, SqlViewCommandPayload payload, String message) {
        return mutationResult(
                payload.databaseId(),
                message,
                "sqlViewSave",
                service.replaceModel(payload.databaseId(), VirtualDatabaseRequests.toDraft(payload.model())));
    }

    static LeumitDbCommandResultEnvelope mutationResult(UUID databaseId, String message, String panelType, VirtualDatabaseSaveResult result) {
        if (result.issues() != null && !result.issues().isEmpty()) {
            return CommandResultFactory.rejected(result.issues().stream()
                    .map(SqlViewCommandSupport::toValidationIssue)
                    .toList());
        }
        return CommandResultFactory.applied(List.of("virtualDatabases"))
                .message(message)
                .changedResources(List.of("virtualDatabase:" + databaseId))
                .panel(Map.of("type", panelType, "result", result))
                .toast(message)
                .build();
    }
    private static ValidationIssue toValidationIssue(VdbValidationIssue issue) {
        return new ValidationIssue(
                issue.severity(),
                issue.code(),
                issue.message(),
                issue.target(),
                issue.source(),
                null);
    }

    static LeumitDbCommandResultEnvelope validate(VirtualDatabaseService service, SqlViewCommandPayload payload, String message) {
        VirtualDatabaseValidationResult result = service.validateModel(payload.databaseId(), VirtualDatabaseRequests.toDraft(payload.model()));
        return CommandResultFactory.previewed(List.of())
                .message(message)
                .panel(Map.of("type", "sqlViewValidation", "result", result, "sql", payload.sql() == null ? "" : payload.sql()))
                .build();
    }
}
