package com.leumitdb.vdb.l1.sql;

import com.leumitdb.vdb.l1.model.L1FieldSourceRef;
import com.leumitdb.vdb.l1.model.L1ProjectionDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionFieldDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionSourceRef;
import com.leumitdb.vdb.l1.model.L1SqlArtifact;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class L1ProjectionSqlEmitter {
    private static final Pattern PUBLICATION_IDENTIFIER = Pattern.compile("^[A-Z][A-Z0-9_]{0,29}$");
    private static final Set<String> RESERVED = Set.of(
            "SELECT", "FROM", "WHERE", "GROUP", "ORDER", "BY", "JOIN", "TABLE", "SCHEMA", "VIEW", "INDEX");
    private final L1ExpressionSqlEmitter expressionEmitter = new L1ExpressionSqlEmitter();

    public L1SqlArtifact emit(L1ProjectionDefinition definition, Clock clock) {
        if (definition == null) {
            throw new IllegalArgumentException("L1 projection definition is required.");
        }
        String viewName = requirePublicationIdentifier(definition.publicationName(), "publicationName");
        if (definition.sourceRefs().isEmpty()) {
            throw new IllegalArgumentException("L1 projection must define at least one sourceRef.");
        }
        if (definition.fields().isEmpty()) {
            throw new IllegalArgumentException("L1 projection must define at least one field.");
        }
        String selectList = definition.fields().stream()
                .map(field -> "    " + expression(definition, field) + " AS "
                        + requirePublicationIdentifier(field.publicationColumnName(), "publicationColumnName"))
                .collect(Collectors.joining(",\n"));
        String from = sourceName(definition.sourceRefs().getFirst());
        String sql = "CREATE VIEW " + viewName + " AS\nSELECT\n" + selectList + "\nFROM " + from;
        return new L1SqlArtifact(
                definition.projectionId(),
                definition.sourceRefs().getFirst().libraryName(),
                viewName,
                sql,
                clock.instant().toString(),
                List.of());
    }

    private String expression(L1ProjectionDefinition definition, L1ProjectionFieldDefinition field) {
        if ("UNSUPPORTED".equalsIgnoreCase(field.calciteType())) {
            throw new IllegalArgumentException("unsupported L1 projection field type: " + field.publicationColumnName());
        }
        if (field.transformExpression() != null && !field.transformExpression().isBlank()) {
            return expressionEmitter.emit(field.transformExpression());
        }
        L1FieldSourceRef sourceField = field.sourceFieldRefs().isEmpty() ? null : field.sourceFieldRefs().getFirst();
        if (sourceField == null) {
            throw new IllegalArgumentException("L1 source-backed field must define a sourceFieldRef: " + field.fieldId());
        }
        Map<String, L1ProjectionSourceRef> sources = definition.sourceRefs().stream()
                .collect(Collectors.toMap(L1ProjectionSourceRef::sourceRefId, Function.identity(), (left, right) -> left));
        L1ProjectionSourceRef source = sources.get(sourceField.sourceRefId());
        if (source == null) {
            throw new IllegalArgumentException("L1 field sourceRefId is not defined on projection: " + sourceField.sourceRefId());
        }
        String qualifier = normalizeSqlIdentifier(source.objectName());
        String fieldName = normalizeSqlIdentifier(sourceField.systemFieldName() == null
                ? sourceField.fieldName()
                : sourceField.systemFieldName());
        return qualifier == null || qualifier.isBlank() ? fieldName : qualifier + "." + fieldName;
    }

    private static String sourceName(L1ProjectionSourceRef sourceRef) {
        String objectName = normalizeSqlIdentifier(sourceRef.objectName());
        String libraryName = normalizeSqlIdentifier(sourceRef.libraryName());
        if (libraryName == null || libraryName.isBlank()) {
            return objectName;
        }
        return libraryName + "." + objectName;
    }

    private static String requirePublicationIdentifier(String value, String fieldName) {
        String normalized = normalizeSqlIdentifier(value);
        if (normalized == null || !PUBLICATION_IDENTIFIER.matcher(normalized).matches() || RESERVED.contains(normalized)) {
            throw new IllegalArgumentException("Invalid L1 projection " + fieldName + ": " + value);
        }
        return normalized;
    }

    private static String normalizeSqlIdentifier(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
