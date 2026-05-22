package com.leumitdb.api.vdb;

import com.leumitdb.vdb.VirtualDatabaseDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualFieldDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualObjectDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualSchemaDraft;
import com.leumitdb.vdb.compile.VdbCompileResult;
import java.util.List;

public final class VirtualDatabaseRequests {
    private VirtualDatabaseRequests() {}

    public static VirtualDatabaseDraft toDraft(VirtualDatabaseModelRequest request) {
        if (request == null) {
            return null;
        }
        List<VirtualSchemaDraft> schemas = request.schemas() == null ? List.of() : request.schemas().stream()
                .map(schema -> new VirtualSchemaDraft(
                        schema.name(), schema.displayName(), schema.description(),
                        schema.objects() == null ? List.of() : schema.objects().stream()
                                .map(object -> new VirtualObjectDraft(
                                        object.modelLayer(), object.name(), object.objectKind(), object.sourceRelationId(), object.calciteSql(),
                                        object.fields() == null ? List.of() : object.fields().stream()
                                                .map(field -> new VirtualFieldDraft(field.name(), field.sourceColumnId(), field.expression()))
                                                .toList()))
                                .toList()))
                .toList();
        return new VirtualDatabaseDraft(schemas);
    }

    public static VdbCompileResponse compileResponse(VdbCompileResult result) {
        return new VdbCompileResponse(
                result.status().name(),
                result.artifactId().orElse(null),
                result.model().orElse(null),
                result.issues());
    }
}
