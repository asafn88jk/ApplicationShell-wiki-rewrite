package com.leumitdb.commands;

import com.fasterxml.jackson.databind.JsonNode;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import com.leumitdb.vdb.VirtualDatabaseSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualFieldSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualObjectSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualSchemaSnapshot;
import com.leumitdb.vdb.compile.CompiledVdbArtifactRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class CanonicalSurfaceCommandService {
    private static final String VDB_TYPE = SemanticRecordStore.NS + "VirtualDatabase";
    private static final String PUBLISHED_TYPE = SemanticRecordStore.NS + "PublishedVdbArtifact";

    private final SemanticRecordStore records;
    private final CompiledVdbArtifactRepository artifactRepository;

    CanonicalSurfaceCommandService(SemanticRecordStore records, CompiledVdbArtifactRepository artifactRepository) {
        this.records = records;
        this.artifactRepository = artifactRepository;
    }

    VirtualDatabaseSnapshot requireDatabase(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        UUID databaseId = firstUuid(payload, request, "databaseId", "virtualDatabaseId", "vdbId", "id")
                .orElseThrow(() -> invalid("databaseId or virtualDatabaseId is required."));
        return records.find(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, databaseId, VirtualDatabaseSnapshot.class)
                .orElseThrow(() -> invalid("Virtual database not found: " + databaseId));
    }

    VirtualDatabaseSnapshot openDatabase(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        return requireDatabase(payload, request);
    }

    VirtualSchemaSnapshot requireSchema(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        Optional<UUID> databaseId = firstUuid(payload, null, "databaseId", "virtualDatabaseId", "vdbId");
        Optional<UUID> schemaId = firstUuid(payload, request, "schemaId");
        Optional<String> schemaName = firstText(payload, "schemaName", "name").map(CanonicalSurfaceCommandService::normalizeIdentifier);
        List<VirtualDatabaseSnapshot> databases = databaseScope(databaseId);
        return databases.stream()
                .flatMap(database -> safeSchemas(database).stream())
                .filter(schema -> schemaId.map(id -> id.equals(schema.id())).orElse(false)
                        || schemaName.map(name -> name.equals(schema.name())).orElse(false))
                .findFirst()
                .orElseThrow(() -> invalid("Schema not found."));
    }

    VirtualObjectSnapshot requireSqlObject(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        Optional<UUID> databaseId = firstUuid(payload, null, "databaseId", "virtualDatabaseId", "vdbId");
        Optional<UUID> objectId = firstUuid(payload, request, "objectId", "sqlObjectId");
        Optional<String> objectName = firstText(payload, "objectName", "sqlObjectName", "name")
                .map(CanonicalSurfaceCommandService::normalizeIdentifier);
        return databaseScope(databaseId).stream()
                .flatMap(database -> safeSchemas(database).stream())
                .flatMap(schema -> safeObjects(schema).stream())
                .filter(object -> objectId.map(id -> id.equals(object.id())).orElse(false)
                        || objectName.map(name -> name.equals(object.name())).orElse(false))
                .findFirst()
                .orElseThrow(() -> invalid("SQL object not found."));
    }

    VirtualFieldSnapshot requireColumn(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        Optional<UUID> databaseId = firstUuid(payload, null, "databaseId", "virtualDatabaseId", "vdbId");
        Optional<UUID> columnId = firstUuid(payload, request, "columnId", "fieldId");
        Optional<String> columnName = firstText(payload, "columnName", "fieldName", "name")
                .map(CanonicalSurfaceCommandService::normalizeIdentifier);
        return databaseScope(databaseId).stream()
                .flatMap(database -> safeSchemas(database).stream())
                .flatMap(schema -> safeObjects(schema).stream())
                .flatMap(object -> safeFields(object).stream())
                .filter(field -> columnId.map(id -> id.equals(field.id())).orElse(false)
                        || columnName.map(name -> name.equals(field.name())).orElse(false))
                .findFirst()
                .orElseThrow(() -> invalid("Column not found."));
    }

    VirtualDatabaseSnapshot renameDatabase(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        VirtualDatabaseSnapshot current = requireDatabase(payload, request);
        String name = normalizeIdentifier(firstText(payload, "name", "newName")
                .orElseThrow(() -> invalid("New virtual database name is required.")));
        ensureUniqueDatabaseName(current.id(), name);
        String displayName = firstText(payload, "displayName", "newDisplayName").map(String::trim).filter(s -> !s.isBlank()).orElse(name);
        String description = firstText(payload, "description").map(String::trim).filter(s -> !s.isBlank()).orElse(current.description());
        VirtualDatabaseSnapshot updated = new VirtualDatabaseSnapshot(
                current.id(), name, displayName, description, current.modelVersion(), current.createdAt(), Instant.now(), current.schemas());
        return records.save(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, current.id(), updated);
    }

    UUID activateSnapshot(JsonNode payload, UUID userId) {
        UUID artifactId = firstUuid(payload, null, "artifactId", "snapshotId")
                .orElseThrow(() -> invalid("artifactId or snapshotId is required."));
        var artifact = artifactRepository.findArtifact(artifactId)
                .orElseThrow(() -> invalid("Compiled snapshot artifact not found: " + artifactId));
        firstUuid(payload, null, "databaseId", "virtualDatabaseId", "vdbId")
                .ifPresent(databaseId -> {
                    if (!databaseId.equals(artifact.virtualDatabaseId())) {
                        throw invalid("Snapshot artifact does not belong to virtual database: " + databaseId);
                    }
                });
        records.save(SemanticGraphs.VDB_SNAPSHOTS, PUBLISHED_TYPE, artifact.virtualDatabaseId(),
                new CompiledVdbArtifactRepository.PublishedArtifactRow(artifact.virtualDatabaseId(), artifactId, userId, Instant.now()));
        return artifact.virtualDatabaseId();
    }

    VirtualSchemaSnapshot createSchema(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        VirtualDatabaseSnapshot current = requireDatabase(payload, request);
        String name = normalizeIdentifier(firstText(payload, "schemaName", "name")
                .orElseThrow(() -> invalid("Schema name is required.")));
        ensureUniqueSchemaName(current, name, null);
        VirtualSchemaSnapshot schema = new VirtualSchemaSnapshot(
                UUID.randomUUID(),
                name,
                firstText(payload, "displayName").map(String::trim).filter(s -> !s.isBlank()).orElse(name),
                firstText(payload, "description").map(String::trim).filter(s -> !s.isBlank()).orElse(null),
                safeSchemas(current).size() + 1,
                List.of());
        List<VirtualSchemaSnapshot> schemas = new ArrayList<>(safeSchemas(current));
        schemas.add(schema);
        saveWithSchemas(current, schemas);
        return schema;
    }

    VirtualSchemaSnapshot renameSchema(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        VirtualDatabaseSnapshot current = requireDatabase(payload, request);
        VirtualSchemaSnapshot existing = requireSchema(payload, request);
        String name = normalizeIdentifier(firstText(payload, "newName", "schemaName", "name")
                .orElseThrow(() -> invalid("New schema name is required.")));
        ensureUniqueSchemaName(current, name, existing.id());
        VirtualSchemaSnapshot updated = new VirtualSchemaSnapshot(
                existing.id(),
                name,
                firstText(payload, "displayName", "newDisplayName").map(String::trim).filter(s -> !s.isBlank()).orElse(existing.displayName()),
                firstText(payload, "description").map(String::trim).filter(s -> !s.isBlank()).orElse(existing.description()),
                existing.ordinalPosition(),
                existing.objects());
        saveWithSchemas(current, safeSchemas(current).stream().map(schema -> schema.id().equals(existing.id()) ? updated : schema).toList());
        return updated;
    }

    VirtualSchemaSnapshot deleteSchema(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        VirtualDatabaseSnapshot current = requireDatabase(payload, request);
        VirtualSchemaSnapshot existing = requireSchema(payload, request);
        if (!existing.objects().isEmpty()) {
            throw invalid("Only empty schemas can be deleted.");
        }
        saveWithSchemas(current, safeSchemas(current).stream().filter(schema -> !schema.id().equals(existing.id())).toList());
        return existing;
    }

    List<ValidationIssue> validateSchema(JsonNode payload, LeumitDbCommandRequestEnvelope request) {
        VirtualDatabaseSnapshot database = requireDatabase(payload, request);
        VirtualSchemaSnapshot schema = requireSchema(payload, request);
        List<ValidationIssue> issues = new ArrayList<>();
        if (schema.name() == null || schema.name().isBlank()) {
            issues.add(issue("leumitdb.schema.requiredName", "Schema name is required.", "schema.name"));
        }
        long duplicateCount = safeSchemas(database).stream().filter(candidate -> schema.name().equals(candidate.name())).count();
        if (duplicateCount > 1) {
            issues.add(issue("leumitdb.schema.duplicateName", "Schema name is duplicated.", "schema.name"));
        }
        return issues;
    }

    private List<VirtualDatabaseSnapshot> databaseScope(Optional<UUID> databaseId) {
        if (databaseId.isPresent()) {
            return List.of(records.find(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, databaseId.get(), VirtualDatabaseSnapshot.class)
                    .orElseThrow(() -> invalid("Virtual database not found: " + databaseId.get())));
        }
        return records.list(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, VirtualDatabaseSnapshot.class);
    }

    private static List<VirtualSchemaSnapshot> safeSchemas(VirtualDatabaseSnapshot database) {
        return database.schemas() == null ? List.of() : database.schemas();
    }

    private static List<VirtualObjectSnapshot> safeObjects(VirtualSchemaSnapshot schema) {
        return schema.objects() == null ? List.of() : schema.objects();
    }

    private static List<VirtualFieldSnapshot> safeFields(VirtualObjectSnapshot object) {
        return object.fields() == null ? List.of() : object.fields();
    }

    private void saveWithSchemas(VirtualDatabaseSnapshot current, List<VirtualSchemaSnapshot> schemas) {
        VirtualDatabaseSnapshot updated = new VirtualDatabaseSnapshot(
                current.id(), current.name(), current.displayName(), current.description(), current.modelVersion() + 1,
                current.createdAt(), Instant.now(), schemas);
        records.save(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, current.id(), updated);
    }

    private void ensureUniqueDatabaseName(UUID currentId, String name) {
        boolean duplicate = records.list(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, VirtualDatabaseSnapshot.class).stream()
                .anyMatch(database -> !database.id().equals(currentId) && name.equalsIgnoreCase(database.name()));
        if (duplicate) {
            throw invalid("Virtual database name is already in use: " + name);
        }
    }

    private void ensureUniqueSchemaName(VirtualDatabaseSnapshot database, String name, UUID currentSchemaId) {
        boolean duplicate = safeSchemas(database).stream()
                .anyMatch(schema -> !schema.id().equals(currentSchemaId) && name.equalsIgnoreCase(schema.name()));
        if (duplicate) {
            throw invalid("Schema name is already in use: " + name);
        }
    }

    private static Optional<UUID> firstUuid(JsonNode payload, LeumitDbCommandRequestEnvelope request, String... fields) {
        for (String field : fields) {
            Optional<String> text = firstText(payload, field);
            if (text.isPresent()) {
                try {
                    return Optional.of(UUID.fromString(text.get()));
                } catch (IllegalArgumentException exception) {
                    throw invalid(field + " must be a UUID.");
                }
            }
        }
        if (request != null && request.primarySelection() != null && request.primarySelection().nodeId() != null) {
            try {
                return Optional.of(UUID.fromString(request.primarySelection().nodeId()));
            } catch (IllegalArgumentException ignored) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private static Optional<String> firstText(JsonNode payload, String... fields) {
        if (payload == null || payload.isNull() || !payload.isObject()) {
            return Optional.empty();
        }
        for (String field : fields) {
            JsonNode value = payload.get(field);
            if (value != null && !value.isNull() && value.isValueNode()) {
                String text = value.asText().trim();
                if (!text.isBlank()) {
                    return Optional.of(text);
                }
            }
        }
        return Optional.empty();
    }

    private static String normalizeIdentifier(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (normalized.isBlank()) {
            throw invalid("SQL identifier is required.");
        }
        if (!normalized.matches("[A-Z_][A-Z0-9_]*")) {
            throw invalid("SQL identifier contains unsupported characters: " + value);
        }
        return normalized;
    }

    private static ValidationIssue issue(String code, String message, String field) {
        return new ValidationIssue("error", code, message, Map.of("field", field), "command-runtime", null);
    }

    private static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
