package com.leumitdb.api.vdb;

import java.util.List;
import java.util.UUID;

public record VirtualDatabaseModelRequest(List<VirtualSchemaRequest> schemas) {

    public record VirtualSchemaRequest(
            String name,
            String displayName,
            String description,
            List<VirtualObjectRequest> objects) {}

    public record VirtualObjectRequest(
            String modelLayer,
            String name,
            String objectKind,
            UUID sourceRelationId,
            String calciteSql,
            List<VirtualFieldRequest> fields) {}

    public record VirtualFieldRequest(
            String name,
            UUID sourceColumnId,
            String expression) {}
}
