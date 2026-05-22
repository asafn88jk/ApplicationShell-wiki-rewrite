package com.leumitdb.vdb.l1.validate;

import com.leumitdb.vdb.l1.model.L1FieldSourceRef;
import com.leumitdb.vdb.l1.model.L1ProjectionDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionFieldDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionSourceRef;
import com.leumitdb.vdb.l1.model.L1SourceUsage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class L1ProjectionValidator {
    private static final Pattern PUBLICATION_IDENTIFIER = Pattern.compile("^[A-Z][A-Z0-9_]{0,29}$");
    private static final Set<String> RESERVED = Set.of(
            "SELECT", "FROM", "WHERE", "GROUP", "ORDER", "BY", "JOIN", "TABLE", "SCHEMA", "VIEW", "INDEX");

    public L1ValidationReport validate(L1ProjectionDefinition projection) {
        List<L1ValidationIssue> issues = new ArrayList<>();
        String projectionId = projection == null ? null : projection.projectionId();
        if (projection == null) {
            issues.add(issue("PROJECTION_REQUIRED", "projection is required.", null, null, null));
            return L1ValidationReport.fromIssues(issues);
        }

        if (!hasText(projection.projectionId())) {
            issues.add(issue("PROJECTION_ID_REQUIRED", "projectionId is required.", projectionId, null, null));
        }
        if (!hasText(projection.publicationName())) {
            issues.add(issue("PROJECTION_PUBLICATION_NAME_REQUIRED", "publicationName is required.", projectionId, null, null));
        } else if (!isPublicationIdentifier(projection.publicationName())) {
            issues.add(issue("PROJECTION_PUBLICATION_NAME_INVALID", "publicationName must be a valid publication identifier.", projectionId, null, null));
        }
        if (projection.sourceRefs().isEmpty()) {
            issues.add(issue("PROJECTION_SOURCE_REFS_REQUIRED", "sourceRefs is required.", projectionId, null, null));
        }
        if (projection.fields().isEmpty()) {
            issues.add(issue("PROJECTION_FIELD_REQUIRED", "fields is required.", projectionId, null, null));
        }

        validateSourceRefs(projection, issues);
        validateFields(projection, issues);
        return L1ValidationReport.fromIssues(issues);
    }

    private static void validateSourceRefs(L1ProjectionDefinition projection, List<L1ValidationIssue> issues) {
        boolean hasPrimary = false;
        Set<String> sourceRefIds = new HashSet<>();
        for (L1ProjectionSourceRef sourceRef : projection.sourceRefs()) {
            if (sourceRef == null) {
                issues.add(issue("PROJECTION_SOURCE_REF_REQUIRED", "sourceRef must not be null.", projection.projectionId(), null, null));
                continue;
            }
            if (!hasText(sourceRef.sourceRefId())) {
                issues.add(issue("PROJECTION_SOURCE_REF_ID_REQUIRED", "sourceRefId is required.", projection.projectionId(), null, null));
            } else if (!sourceRefIds.add(sourceRef.sourceRefId())) {
                issues.add(issue("PROJECTION_DUPLICATE_SOURCE_REF_ID", "Duplicate sourceRefId.", projection.projectionId(), sourceRef.sourceRefId(), null));
            }
            if (!hasText(sourceRef.sourceKey())) {
                issues.add(issue("PROJECTION_SOURCE_KEY_REQUIRED", "sourceKey is required.", projection.projectionId(), sourceRef.sourceRefId(), null));
            }
            if (!hasText(sourceRef.objectName())) {
                issues.add(issue("PROJECTION_SOURCE_OBJECT_NAME_REQUIRED", "objectName is required.", projection.projectionId(), sourceRef.sourceRefId(), null));
            }
            if (sourceRef.sourceUsage() == L1SourceUsage.PRIMARY_PF) {
                hasPrimary = true;
            }
        }
        if (!projection.sourceRefs().isEmpty() && !hasPrimary) {
            issues.add(issue("PROJECTION_PRIMARY_PF_REQUIRED", "A PRIMARY_PF sourceRef is required.", projection.projectionId(), null, null));
        }
    }

    private static void validateFields(L1ProjectionDefinition projection, List<L1ValidationIssue> issues) {
        Set<String> sourceRefIds = new HashSet<>();
        for (L1ProjectionSourceRef sourceRef : projection.sourceRefs()) {
            if (sourceRef != null && hasText(sourceRef.sourceRefId())) {
                sourceRefIds.add(sourceRef.sourceRefId());
            }
        }

        Set<String> publicationNames = new HashSet<>();
        for (L1ProjectionFieldDefinition field : projection.fields()) {
            if (field == null) {
                issues.add(issue("PROJECTION_FIELD_REQUIRED", "field must not be null.", projection.projectionId(), null, null));
                continue;
            }
            if (!hasText(field.fieldId())) {
                issues.add(issue("PROJECTION_FIELD_ID_REQUIRED", "fieldId is required.", projection.projectionId(), null, null));
            }
            if (!hasText(field.publicationColumnName())) {
                issues.add(issue("PROJECTION_PUBLICATION_COLUMN_NAME_REQUIRED", "publicationColumnName is required.", projection.projectionId(), null, field.fieldId()));
            } else if (!isPublicationIdentifier(field.publicationColumnName())) {
                issues.add(issue("PROJECTION_PUBLICATION_COLUMN_NAME_INVALID", "publicationColumnName must be a valid publication identifier.", projection.projectionId(), null, field.fieldId()));
            }
            String normalized = normalizeIdentifier(field.publicationColumnName());
            if (hasText(normalized) && !publicationNames.add(normalized)) {
                issues.add(issue("PROJECTION_DUPLICATE_PUBLICATION_COLUMN_NAME", "Duplicate publication column name.", projection.projectionId(), null, field.fieldId()));
            }
            if (!hasText(field.transformExpression()) && field.sourceFieldRefs().isEmpty()) {
                issues.add(issue("PROJECTION_FIELD_SOURCE_REQUIRED", "sourceFieldRefs or transformExpression is required.", projection.projectionId(), null, field.fieldId()));
            }
            for (L1FieldSourceRef sourceFieldRef : field.sourceFieldRefs()) {
                if (!sourceRefIds.contains(sourceFieldRef.sourceRefId())) {
                    issues.add(issue("PROJECTION_FIELD_SOURCE_NOT_FOUND", "Field sourceRefId is not defined on projection.", projection.projectionId(), sourceFieldRef.sourceRefId(), field.fieldId()));
                }
                if (!hasText(sourceFieldRef.fieldName()) && !hasText(sourceFieldRef.systemFieldName())) {
                    issues.add(issue("PROJECTION_FIELD_NOT_FOUND_IN_L0", "Field source fieldName/systemFieldName is required.", projection.projectionId(), sourceFieldRef.sourceRefId(), field.fieldId()));
                }
            }
        }
    }

    private static boolean isPublicationIdentifier(String value) {
        String normalized = normalizeIdentifier(value);
        return PUBLICATION_IDENTIFIER.matcher(normalized).matches() && !RESERVED.contains(normalized);
    }

    private static String normalizeIdentifier(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static L1ValidationIssue issue(
            String code,
            String message,
            String projectionId,
            String sourceRefId,
            String fieldId) {
        return L1ValidationIssue.error(code, message, projectionId, sourceRefId, fieldId);
    }
}
