package com.leumitdb.vdb.compile;

import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CompiledColumnType;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CompiledDiagnostic;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CompiledSourceRefs;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CompiledVirtualColumn;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CompiledVirtualReference;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CompiledVirtualSchema;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CompiledVirtualTable;
import com.leumitdb.calcite.model.CompiledVirtualDatabase.CredentialPolicy;
import com.leumitdb.vdb.VirtualDatabaseSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualFieldSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualObjectSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualSchemaSnapshot;
import com.leumitdb.vdb.VirtualDatabaseRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class VirtualDatabaseCompiler {

    private final VirtualDatabaseRepository databases;

    public VirtualDatabaseCompiler(VirtualDatabaseRepository databases) {
        this.databases = databases;
    }

    public VdbCompileResult compile(UUID virtualDatabaseId, UUID compiledByUserId) {
        return databases.findSnapshot(virtualDatabaseId)
                .map(snapshot -> VdbCompileResult.candidate(toCompiledModel(snapshot, compiledByUserId)))
                .orElseGet(() -> VdbCompileResult.invalid(List.of(VdbCompileIssue.error(
                        "VDB_NOT_FOUND",
                        "Virtual database was not found.",
                        Map.of("virtualDatabaseId", String.valueOf(virtualDatabaseId))))));
    }

    private CompiledVirtualDatabase toCompiledModel(VirtualDatabaseSnapshot snapshot, UUID compiledByUserId) {
        List<CompiledVirtualSchema> schemas = snapshot.schemas().stream()
                .map(this::compileSchema)
                .toList();
        List<UUID> objectIds = snapshot.schemas().stream()
                .flatMap(schema -> schema.objects().stream())
                .map(VirtualObjectSnapshot::id)
                .toList();
        List<UUID> columnIds = snapshot.schemas().stream()
                .flatMap(schema -> schema.objects().stream())
                .flatMap(object -> object.fields().stream())
                .map(VirtualFieldSnapshot::id)
                .toList();
        return new CompiledVirtualDatabase(
                CompiledVirtualDatabase.CURRENT_MODEL_VERSION,
                snapshot.id(),
                snapshot.modelVersion(),
                "semantic-global",
                List.of(),
                schemas.isEmpty() ? null : schemas.getFirst().name(),
                schemas,
                new CompiledSourceRefs(objectIds, columnIds, List.of(), List.of()),
                CredentialPolicy.runtimeOnly(),
                List.<CompiledDiagnostic>of(),
                Instant.now(),
                compiledByUserId);
    }

    private CompiledVirtualSchema compileSchema(VirtualSchemaSnapshot schema) {
        return new CompiledVirtualSchema(
                schema.name(),
                schema.ordinalPosition(),
                schema.objects().stream().map(this::compileTable).toList());
    }

    private CompiledVirtualTable compileTable(VirtualObjectSnapshot object) {
        return new CompiledVirtualTable(
                object.id(),
                object.name(),
                object.modelLayer(),
                object.objectKind(),
                object.avaticaExposed(),
                object.sourceRelationId(),
                null,
                null,
                object.calciteSql(),
                object.fields().stream().map(this::compileColumn).toList(),
                List.of(),
                List.<CompiledVirtualReference>of(),
                List.of());
    }

    private CompiledVirtualColumn compileColumn(VirtualFieldSnapshot field) {
        return new CompiledVirtualColumn(
                field.id(),
                field.name(),
                field.ordinalPosition(),
                field.sourceColumnId(),
                null,
                field.expression(),
                new CompiledColumnType("VARCHAR", null, null, null, true, false, false));
    }
}
