package com.leumitdb.sqlview;

import com.leumitdb.calcite.validate.QuerySafetyException;
import com.leumitdb.calcite.validate.QuerySafetyPolicy;
import com.leumitdb.vdb.VirtualDatabaseDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualFieldDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualObjectDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualSchemaDraft;
import com.leumitdb.vdb.VirtualDatabaseSaveResult;
import com.leumitdb.vdb.VirtualDatabaseService;
import com.leumitdb.vdb.VirtualDatabaseSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualObjectSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualSchemaSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SqlViewService {
    private final VirtualDatabaseService vdbService;
    private final SqlViewRuntimeQueryService runtimeQueryService;
    private final QuerySafetyPolicy querySafetyPolicy = new QuerySafetyPolicy();

    public SqlViewService(VirtualDatabaseService vdbService, SqlViewRuntimeQueryService runtimeQueryService) {
        this.vdbService = vdbService;
        this.runtimeQueryService = runtimeQueryService;
    }

    public SqlViewDefinition openDefinition(UUID databaseId, String schemaName, String viewName) {
        VirtualObjectSnapshot object = requireSqlView(vdbService.getDatabase(databaseId), schemaName, viewName);
        return new SqlViewDefinition(databaseId, normalizeIdentifier(schemaName, "Schema name is required"), object.name(), object.calciteSql());
    }

    public VirtualDatabaseSaveResult create(UUID databaseId, String schemaName, String viewName, String sql) {
        VirtualDatabaseSnapshot snapshot = vdbService.getDatabase(databaseId);
        String schemaKey = normalizeIdentifier(schemaName, "Schema name is required");
        String viewKey = normalizeIdentifier(viewName, "SQL view name is required");
        enforceSafeSql(sql);
        boolean schemaFound = false;
        List<VirtualSchemaDraft> schemas = new ArrayList<>();
        for (VirtualSchemaSnapshot schema : safeSchemas(snapshot)) {
            List<VirtualObjectDraft> objects = toObjectDrafts(schema.objects());
            if (schema.name().equalsIgnoreCase(schemaKey)) {
                schemaFound = true;
                if (objects.stream().anyMatch(object -> object.name().equalsIgnoreCase(viewKey))) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "SQL view already exists");
                }
                objects.add(new VirtualObjectDraft("L2", viewKey, "VIEW", null, requireSql(sql), List.of()));
            }
            schemas.add(toSchemaDraft(schema, objects));
        }
        if (!schemaFound) {
            schemas.add(new VirtualSchemaDraft(schemaKey, schemaKey, null, List.of(new VirtualObjectDraft("L2", viewKey, "VIEW", null, requireSql(sql), List.of()))));
        }
        return vdbService.replaceModel(databaseId, new VirtualDatabaseDraft(schemas));
    }

    public VirtualDatabaseSaveResult save(UUID databaseId, String schemaName, String viewName, String sql) {
        enforceSafeSql(sql);
        return replaceObject(databaseId, schemaName, viewName, object -> new VirtualObjectDraft(
                object.modelLayer(), object.name(), object.objectKind(), object.sourceRelationId(), requireSql(sql), toFieldDrafts(object.fields())));
    }

    public VirtualDatabaseSaveResult rename(UUID databaseId, String schemaName, String viewName, String newName) {
        String newKey = normalizeIdentifier(newName, "New SQL view name is required");
        VirtualDatabaseSnapshot snapshot = vdbService.getDatabase(databaseId);
        VirtualSchemaSnapshot schema = requireSchema(snapshot, schemaName);
        if (safeObjects(schema).stream().anyMatch(object -> object.name().equalsIgnoreCase(newKey))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SQL view name already exists");
        }
        return replaceObject(databaseId, schemaName, viewName, object -> new VirtualObjectDraft(
                object.modelLayer(), newKey, object.objectKind(), object.sourceRelationId(), object.calciteSql(), toFieldDrafts(object.fields())));
    }

    public VirtualDatabaseSaveResult move(UUID databaseId, String schemaName, String viewName, String targetSchemaName) {
        VirtualDatabaseSnapshot snapshot = vdbService.getDatabase(databaseId);
        String sourceKey = normalizeIdentifier(schemaName, "Schema name is required");
        String targetKey = normalizeIdentifier(targetSchemaName, "Target schema name is required");
        VirtualObjectSnapshot moving = requireSqlView(snapshot, sourceKey, viewName);
        List<VirtualSchemaDraft> schemas = new ArrayList<>();
        boolean targetFound = false;
        for (VirtualSchemaSnapshot schema : safeSchemas(snapshot)) {
            List<VirtualObjectDraft> objects = new ArrayList<>();
            for (VirtualObjectSnapshot object : safeObjects(schema)) {
                if (!(schema.name().equalsIgnoreCase(sourceKey) && object.name().equalsIgnoreCase(moving.name()))) {
                    objects.add(toObjectDraft(object));
                }
            }
            if (schema.name().equalsIgnoreCase(targetKey)) {
                targetFound = true;
                if (objects.stream().anyMatch(object -> object.name().equalsIgnoreCase(moving.name()))) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Target schema already contains SQL view");
                }
                objects.add(toObjectDraft(moving));
            }
            schemas.add(toSchemaDraft(schema, objects));
        }
        if (!targetFound) {
            schemas.add(new VirtualSchemaDraft(targetKey, targetKey, null, List.of(toObjectDraft(moving))));
        }
        return vdbService.replaceModel(databaseId, new VirtualDatabaseDraft(schemas));
    }

    public VirtualDatabaseSaveResult delete(UUID databaseId, String schemaName, String viewName) {
        VirtualDatabaseSnapshot snapshot = vdbService.getDatabase(databaseId);
        String schemaKey = normalizeIdentifier(schemaName, "Schema name is required");
        String viewKey = normalizeIdentifier(viewName, "SQL view name is required");
        requireSqlView(snapshot, schemaKey, viewKey);
        List<VirtualSchemaDraft> schemas = safeSchemas(snapshot).stream()
                .map(schema -> toSchemaDraft(schema, safeObjects(schema).stream()
                        .filter(object -> !(schema.name().equalsIgnoreCase(schemaKey) && object.name().equalsIgnoreCase(viewKey)))
                        .map(SqlViewService::toObjectDraft)
                        .toList()))
                .toList();
        return vdbService.replaceModel(databaseId, new VirtualDatabaseDraft(schemas));
    }

    public SqlViewExplain explain(UUID databaseId, String sql) {
        return runtimeQueryService.explain(databaseId, sql);
    }

    public SqlViewExplain explain(String sql) {
        QuerySafetyPolicy.SafeQuery safe = enforceSafeSql(sql);
        try {
            SqlNode parsed = SqlParser.create(safe.sql()).parseStmt();
            return new SqlViewExplain(safe.sql(), parsed.getKind().name(), parsed.toString());
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, querySafetyPolicy.sanitizeError(exception));
        }
    }

    public SqlViewPreview preview(UUID databaseId, String sql, Integer maxRows) {
        return runtimeQueryService.preview(databaseId, sql, maxRows);
    }

    public SqlViewPreview preview(String sql, Integer maxRows) {
        QuerySafetyPolicy.SafeQuery safe = enforceSafeSql(sql, maxRows);
        return new SqlViewPreview(safe.sql(), safe.maxRows(), List.of(), "validated-not-executed");
    }


    private QuerySafetyPolicy.SafeQuery enforceSafeSql(String sql) {
        return enforceSafeSql(sql, null);
    }

    private QuerySafetyPolicy.SafeQuery enforceSafeSql(String sql, Integer maxRows) {
        try {
            return querySafetyPolicy.enforce(sql, maxRows, null);
        } catch (QuerySafetyException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    private VirtualDatabaseSaveResult replaceObject(UUID databaseId, String schemaName, String viewName, ObjectReplacement replacement) {
        VirtualDatabaseSnapshot snapshot = vdbService.getDatabase(databaseId);
        String schemaKey = normalizeIdentifier(schemaName, "Schema name is required");
        String viewKey = normalizeIdentifier(viewName, "SQL view name is required");
        requireSqlView(snapshot, schemaKey, viewKey);
        List<VirtualSchemaDraft> schemas = safeSchemas(snapshot).stream()
                .map(schema -> toSchemaDraft(schema, safeObjects(schema).stream()
                        .map(object -> schema.name().equalsIgnoreCase(schemaKey) && object.name().equalsIgnoreCase(viewKey)
                                ? replacement.replace(object)
                                : toObjectDraft(object))
                        .toList()))
                .toList();
        return vdbService.replaceModel(databaseId, new VirtualDatabaseDraft(schemas));
    }

    private static VirtualSchemaSnapshot requireSchema(VirtualDatabaseSnapshot snapshot, String schemaName) {
        String schemaKey = normalizeIdentifier(schemaName, "Schema name is required");
        return safeSchemas(snapshot).stream()
                .filter(schema -> schema.name().equalsIgnoreCase(schemaKey))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Schema not found"));
    }

    private static VirtualObjectSnapshot requireSqlView(VirtualDatabaseSnapshot snapshot, String schemaName, String viewName) {
        VirtualSchemaSnapshot schema = requireSchema(snapshot, schemaName);
        String viewKey = normalizeIdentifier(viewName, "SQL view name is required");
        return safeObjects(schema).stream()
                .filter(object -> object.name().equalsIgnoreCase(viewKey) && !"L1".equalsIgnoreCase(object.modelLayer()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "SQL view not found"));
    }

    private static List<VirtualSchemaSnapshot> safeSchemas(VirtualDatabaseSnapshot snapshot) {
        return snapshot.schemas() == null ? List.of() : snapshot.schemas();
    }

    private static List<VirtualObjectSnapshot> safeObjects(VirtualSchemaSnapshot schema) {
        return schema.objects() == null ? List.of() : schema.objects();
    }

    private static List<VirtualObjectDraft> toObjectDrafts(List<VirtualObjectSnapshot> objects) {
        return (objects == null ? List.<VirtualObjectSnapshot>of() : objects).stream().map(SqlViewService::toObjectDraft).toList();
    }

    private static VirtualSchemaDraft toSchemaDraft(VirtualSchemaSnapshot schema, List<VirtualObjectDraft> objects) {
        return new VirtualSchemaDraft(schema.name(), schema.displayName(), schema.description(), objects);
    }

    private static VirtualObjectDraft toObjectDraft(VirtualObjectSnapshot object) {
        return new VirtualObjectDraft(object.modelLayer(), object.name(), object.objectKind(), object.sourceRelationId(), object.calciteSql(), toFieldDrafts(object.fields()));
    }

    private static List<VirtualFieldDraft> toFieldDrafts(List<VirtualDatabaseSnapshot.VirtualFieldSnapshot> fields) {
        return (fields == null ? List.<VirtualDatabaseSnapshot.VirtualFieldSnapshot>of() : fields).stream()
                .map(field -> new VirtualFieldDraft(field.name(), field.sourceColumnId(), field.expression()))
                .toList();
    }

    private static String normalizeIdentifier(String value, String message) {
        String normalized = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
        if (normalized.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return normalized;
    }

    private static String requireSql(String sql) {
        String normalized = sql == null ? "" : sql.trim();
        if (normalized.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "SQL text is required");
        }
        return normalized;
    }

    private interface ObjectReplacement { VirtualObjectDraft replace(VirtualObjectSnapshot object); }

    public record SqlViewDefinition(UUID databaseId, String schemaName, String viewName, String sql) {}
    public record SqlViewExplain(String sql, String kind, String parsedSql) {}
    public record SqlViewPreview(String sql, int rowCap, List<Map<String, Object>> rows, String status) {}
}
