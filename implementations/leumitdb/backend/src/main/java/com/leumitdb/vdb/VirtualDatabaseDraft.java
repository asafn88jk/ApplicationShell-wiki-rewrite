package com.leumitdb.vdb;

import java.util.List;
import java.util.UUID;

public record VirtualDatabaseDraft(List<VirtualSchemaDraft> schemas) {

    public record VirtualSchemaDraft(
            String name,
            String displayName,
            String description,
            List<VirtualObjectDraft> objects) {}

    public record VirtualObjectDraft(
            String modelLayer,
            String name,
            String objectKind,
            UUID sourceRelationId,
            String calciteSql,
            List<VirtualFieldDraft> fields) {}

    public record VirtualFieldDraft(
            String name,
            UUID sourceColumnId,
            String expression) {}
}
