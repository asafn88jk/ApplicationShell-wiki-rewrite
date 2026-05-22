package com.leumitdb.commands;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LeumitDbCommandRequestEnvelope(
        String commandId,
        String source,
        SelectionRef primarySelection,
        JsonNode secondarySelection,
        JsonNode payload,
        CommandKind kind,
        String requestId) {

    public CommandKind effectiveKind() {
        return kind == null ? CommandKind.apply : kind;
    }
}
