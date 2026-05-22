package com.leumitdb.vdb;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualFieldDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualObjectDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualSchemaDraft;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VirtualDatabaseService {

    private static final String SAVED = "SAVED";
    private static final String REJECTED = "REJECTED";
    private static final String VALID = "VALID";
    private static final String INVALID = "INVALID";

    private final VirtualDatabaseRepository repository;
    private final CurrentUserResolver currentUserResolver;

    public VirtualDatabaseService(VirtualDatabaseRepository repository, CurrentUserResolver currentUserResolver) {
        this.repository = repository;
        this.currentUserResolver = currentUserResolver;
    }
    public VirtualDatabaseSnapshot createDatabase(String name, String displayName, String description) {
        LeumitUser user = currentUserResolver.requireCurrentUser();
        String normalizedName = normalizeRequired(name, "Virtual database name is required");
        String normalizedDisplayName = normalizeRequired(
                displayName == null || displayName.isBlank() ? normalizedName : displayName,
                "Display name is required");
        return repository.createDatabase(
                normalizedName,
                normalizedDisplayName,
                blankToNull(description),
                user.getId());
    }
    public List<VirtualDatabaseSnapshot> listDatabases() {
        currentUserResolver.requireCurrentUser();
        return repository.listSnapshots();
    }
    public VirtualDatabaseSnapshot getDatabase(UUID databaseId) {
        currentUserResolver.requireCurrentUser();
        return requireDatabase(databaseId);
    }
    public VirtualDatabaseValidationResult validateModel(UUID databaseId, VirtualDatabaseDraft draft) {
        currentUserResolver.requireCurrentUser();
        requireDatabase(databaseId);
        List<VdbValidationIssue> issues = validateDraft(draft);
        return new VirtualDatabaseValidationResult(issues.isEmpty() ? VALID : INVALID, issues);
    }
    public VirtualDatabaseSaveResult replaceModel(UUID databaseId, VirtualDatabaseDraft draft) {
        currentUserResolver.requireCurrentUser();
        VirtualDatabaseSnapshot current = requireDatabase(databaseId);
        List<VdbValidationIssue> issues = validateDraft(draft);
        if (!issues.isEmpty()) {
            return new VirtualDatabaseSaveResult(REJECTED, issues, current);
        }
        repository.replaceModel(databaseId, normalizedDraft(draft));
        return new VirtualDatabaseSaveResult(
                SAVED,
                List.of(),
                repository.findSnapshot(databaseId).orElseThrow());
    }

    public void deleteDatabase(UUID databaseId) {
        currentUserResolver.requireCurrentUser();
        requireDatabase(databaseId);
        repository.deleteDatabase(databaseId);
    }

    private VirtualDatabaseSnapshot requireDatabase(UUID databaseId) {
        if (databaseId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Virtual database id is required");
        }
        return repository.findSnapshot(databaseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Virtual database not found"));
    }

    private List<VdbValidationIssue> validateDraft(VirtualDatabaseDraft draft) {
        List<VdbValidationIssue> issues = new ArrayList<>();
        if (draft == null) {
            issues.add(issue(
                    "leumitdb.vdb.invalidPayload",
                    "Virtual database model request is required",
                    "$"));
            return issues;
        }

        List<VirtualSchemaDraft> schemas = draft.schemas() == null ? List.of() : draft.schemas();
        Set<String> schemaNames = new HashSet<>();
        for (int schemaIndex = 0; schemaIndex < schemas.size(); schemaIndex++) {
            VirtualSchemaDraft schema = schemas.get(schemaIndex);
            String schemaPath = "$.schemas[" + schemaIndex + "]";
            String schemaName = normalizeOptionalSqlIdentifier(schema.name());
            if (schemaName == null) {
                issues.add(issue("leumitdb.vdb.requiredSchemaName", "Schema name is required", schemaPath + ".name"));
                continue;
            }
            if (!schemaNames.add(schemaName)) {
                issues.add(issue("leumitdb.vdb.duplicateSchemaName", "Schema name is duplicated", schemaPath + ".name"));
            }

            List<VirtualObjectDraft> objects = schema.objects() == null ? List.of() : schema.objects();
            Set<String> objectNames = new HashSet<>();
            for (int objectIndex = 0; objectIndex < objects.size(); objectIndex++) {
                validateObject(objects.get(objectIndex), schemaPath + ".objects[" + objectIndex + "]", objectNames, issues);
            }
        }
        return issues;
    }

    private void validateObject(
            VirtualObjectDraft object,
            String objectPath,
            Set<String> objectNames,
            List<VdbValidationIssue> issues) {
        String layer = normalizeOptionalLayer(object.modelLayer());
        if (layer == null) {
            issues.add(issue("leumitdb.vdb.invalidModelLayer", "Model layer must be L1, L2, or L3", objectPath + ".modelLayer"));
            return;
        }

        String objectName = normalizeOptionalSqlIdentifier(object.name());
        if (objectName == null) {
            issues.add(issue("leumitdb.vdb.requiredObjectName", "Object name is required", objectPath + ".name"));
        } else if (!objectNames.add(objectName)) {
            issues.add(issue("leumitdb.vdb.duplicateObjectName", "Object name is duplicated inside this schema", objectPath + ".name"));
        }

        if ("L1".equals(layer)) {
            validateL1Object(object, objectPath, issues);
        } else {
            validateCalciteView(object, objectPath, layer, issues);
        }
    }

    private void validateL1Object(VirtualObjectDraft object, String objectPath, List<VdbValidationIssue> issues) {
        UUID relationId = object.sourceRelationId();
        boolean relationExists = relationId != null && repository.relationExists(relationId);
        if (relationId == null || !relationExists) {
            issues.add(issue(
                    "leumitdb.vdb.missingL0Relation",
                    "L1 object must reference an existing L0 relation",
                    objectPath + ".sourceRelationId"));
        }
        if (object.calciteSql() != null && !object.calciteSql().isBlank()) {
            issues.add(issue("leumitdb.vdb.l1CalciteSqlForbidden", "L1 object must not define Calcite SQL", objectPath + ".calciteSql"));
        }

        List<VirtualFieldDraft> fields = object.fields() == null ? List.of() : object.fields();
        Set<String> fieldNames = new HashSet<>();
        for (int fieldIndex = 0; fieldIndex < fields.size(); fieldIndex++) {
            VirtualFieldDraft field = fields.get(fieldIndex);
            String fieldPath = objectPath + ".fields[" + fieldIndex + "]";
            validateFieldName(field, fieldPath, fieldNames, issues);
            UUID columnId = field.sourceColumnId();
            if (columnId == null || !repository.columnExists(columnId)) {
                issues.add(issue(
                        "leumitdb.vdb.missingL0Column",
                        "L1 field must reference an existing L0 column",
                        fieldPath + ".sourceColumnId"));
            } else if (relationExists && !repository.columnBelongsToRelation(columnId, relationId)) {
                issues.add(issue(
                        "leumitdb.vdb.l0ColumnRelationMismatch",
                        "L1 field source column must belong to the L1 source relation",
                        fieldPath + ".sourceColumnId"));
            }
        }
    }

    private void validateCalciteView(
            VirtualObjectDraft object,
            String objectPath,
            String layer,
            List<VdbValidationIssue> issues) {
        if (object.sourceRelationId() != null) {
            issues.add(issue(
                    "leumitdb.vdb.calciteViewSourceRelationForbidden",
                    layer + " object must not reference L0 relation directly",
                    objectPath + ".sourceRelationId"));
        }
        if (object.calciteSql() == null || object.calciteSql().isBlank()) {
            issues.add(issue(
                    "leumitdb.vdb.requiredCalciteSql",
                    layer + " object must define Calcite SQL",
                    objectPath + ".calciteSql"));
        }

        List<VirtualFieldDraft> fields = object.fields() == null ? List.of() : object.fields();
        Set<String> fieldNames = new HashSet<>();
        for (int fieldIndex = 0; fieldIndex < fields.size(); fieldIndex++) {
            VirtualFieldDraft field = fields.get(fieldIndex);
            String fieldPath = objectPath + ".fields[" + fieldIndex + "]";
            validateFieldName(field, fieldPath, fieldNames, issues);
            if (field.sourceColumnId() != null) {
                issues.add(issue(
                        "leumitdb.vdb.calciteFieldSourceColumnForbidden",
                        layer + " field must use an expression instead of an L0 column reference",
                        fieldPath + ".sourceColumnId"));
            }
        }
    }

    private static void validateFieldName(
            VirtualFieldDraft field,
            String fieldPath,
            Set<String> fieldNames,
            List<VdbValidationIssue> issues) {
        String fieldName = normalizeOptionalSqlIdentifier(field.name());
        if (fieldName == null) {
            issues.add(issue("leumitdb.vdb.requiredFieldName", "Field name is required", fieldPath + ".name"));
        } else if (!fieldNames.add(fieldName)) {
            issues.add(issue("leumitdb.vdb.duplicateFieldName", "Field name is duplicated inside this object", fieldPath + ".name"));
        }
    }

    private static VirtualDatabaseDraft normalizedDraft(VirtualDatabaseDraft draft) {
        List<VirtualSchemaDraft> schemas = draft.schemas() == null ? List.of() : draft.schemas().stream()
                .map(schema -> new VirtualSchemaDraft(
                        VirtualDatabaseRepository.normalizeSqlIdentifier(schema.name()),
                        blankToNull(schema.displayName()),
                        blankToNull(schema.description()),
                        schema.objects() == null ? List.of() : schema.objects().stream()
                                .map(VirtualDatabaseService::normalizedObject)
                                .toList()))
                .toList();
        return new VirtualDatabaseDraft(schemas);
    }

    private static VirtualObjectDraft normalizedObject(VirtualObjectDraft object) {
        String layer = normalizeOptionalLayer(object.modelLayer());
        List<VirtualFieldDraft> fields = object.fields() == null ? List.of() : object.fields().stream()
                .map(field -> new VirtualFieldDraft(
                        VirtualDatabaseRepository.normalizeSqlIdentifier(field.name()),
                        field.sourceColumnId(),
                        blankToNull(field.expression())))
                .toList();
        return new VirtualObjectDraft(
                layer,
                VirtualDatabaseRepository.normalizeSqlIdentifier(object.name()),
                object.objectKind() == null || object.objectKind().isBlank() ? ("L1".equals(layer) ? "TABLE" : "VIEW") : object.objectKind().trim().toUpperCase(),
                object.sourceRelationId(),
                object.calciteSql() == null ? null : object.calciteSql().trim(),
                fields);
    }

    private static VdbValidationIssue issue(String code, String message, String path) {
        return VdbValidationIssue.error(code, message, Map.of("path", path));
    }

    private static String normalizeRequired(String value, String message) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return normalized;
    }

    private static String normalizeOptionalSqlIdentifier(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        return normalized.isBlank() ? null : normalized;
    }

    private static String normalizeOptionalLayer(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (!normalized.equals("L1") && !normalized.equals("L2") && !normalized.equals("L3")) {
            return null;
        }
        return normalized;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
