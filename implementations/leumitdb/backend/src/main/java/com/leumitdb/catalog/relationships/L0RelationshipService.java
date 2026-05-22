package com.leumitdb.catalog.relationships;

import com.leumitdb.catalog.relationships.L0RelationshipDraft.ColumnPairDraft;
import com.leumitdb.catalog.relationships.L0RelationshipRepository.EndpointColumn;
import com.leumitdb.catalog.relationships.L0RelationshipSnapshot.ColumnPairSnapshot;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class L0RelationshipService {

    private static final Set<String> CARDINALITIES = Set.of("ONE_TO_ONE", "ONE_TO_MANY", "MANY_TO_ONE", "MANY_TO_MANY");
    private static final Set<String> STATUSES = Set.of("draft", "valid", "invalid");

    private final L0RelationshipRepository repository;

    public L0RelationshipService(L0RelationshipRepository repository) {
        this.repository = repository;
    }
    public L0RelationshipSaveResult createRelationship(L0RelationshipDraft draft) {
        List<L0RelationshipValidationIssue> issues = validate(draft);
        if (!issues.isEmpty()) {
            return L0RelationshipSaveResult.rejected(issues);
        }
        return L0RelationshipSaveResult.saved(repository.insert(normalizedDraft(draft)));
    }


    public L0RelationshipSaveResult validateRelationship(L0RelationshipDraft draft) {
        List<L0RelationshipValidationIssue> issues = validate(draft);
        if (!issues.isEmpty()) {
            return L0RelationshipSaveResult.rejected(issues);
        }
        return L0RelationshipSaveResult.saved(new L0RelationshipSnapshot(
                null,
                normalizedDraft(draft).kind(),
                normalizedDraft(draft).sourceObjectId(),
                normalizedDraft(draft).targetObjectId(),
                normalizedDraft(draft).columnPairs().stream()
                        .map(pair -> new ColumnPairSnapshot(pair.ordinal(), pair.sourceColumnId(), pair.targetColumnId()))
                        .toList(),
                normalizedDraft(draft).cardinality(),
                normalizedDraft(draft).status()));
    }

    public L0RelationshipSaveResult updateRelationship(UUID relationshipId, L0RelationshipDraft draft) {
        if (relationshipId == null || repository.findRelationship(relationshipId).isEmpty()) {
            return L0RelationshipSaveResult.rejected(List.of(issue("leumitdb.l0Relationship.notFound", "Relationship was not found", "$.relationshipId")));
        }
        List<L0RelationshipValidationIssue> issues = validate(draft);
        if (!issues.isEmpty()) {
            return L0RelationshipSaveResult.rejected(issues);
        }
        return L0RelationshipSaveResult.saved(repository.update(relationshipId, normalizedDraft(draft)));
    }

    public L0RelationshipDeleteImpact deleteRelationship(UUID relationshipId) {
        if (relationshipId == null || repository.findRelationship(relationshipId).isEmpty()) {
            return L0RelationshipDeleteImpact.of(null, List.of());
        }
        repository.deleteRelationship(relationshipId);
        return L0RelationshipDeleteImpact.of(relationshipId, List.of(relationshipId));
    }

    public L0RelationshipSnapshot getRelationship(UUID relationshipId) {
        return repository.findRelationship(relationshipId).orElse(null);
    }
    public L0RelationshipDeleteImpact prepareDeleteObject(UUID objectId) {
        if (objectId == null) {
            return L0RelationshipDeleteImpact.of(null, List.of());
        }
        return L0RelationshipDeleteImpact.of(objectId, repository.relationshipIdsForObject(objectId));
    }
    public L0RelationshipDeleteImpact deleteRelationshipsForObject(UUID objectId) {
        L0RelationshipDeleteImpact impact = prepareDeleteObject(objectId);
        repository.deleteRelationships(impact.affectedRelationshipIds());
        return impact;
    }

    private List<L0RelationshipValidationIssue> validate(L0RelationshipDraft draft) {
        List<L0RelationshipValidationIssue> issues = new ArrayList<>();
        if (draft == null) {
            issues.add(issue("leumitdb.l0Relationship.invalidPayload", "Relationship request is required", "$"));
            return issues;
        }

        String kind = normalizeKind(draft.kind());
        if (!"FOREIGN_KEY".equals(kind)) {
            issues.add(issue("leumitdb.l0Relationship.invalidKind", "Relationship kind must be FOREIGN_KEY", "$.kind"));
        }

        if (draft.sourceObjectId() == null || !repository.relationExists(draft.sourceObjectId())) {
            issues.add(issue("leumitdb.l0Relationship.missingSourceObject", "Source object must exist", "$.sourceObjectId"));
        }
        if (draft.targetObjectId() == null || !repository.relationExists(draft.targetObjectId())) {
            issues.add(issue("leumitdb.l0Relationship.missingTargetObject", "Target object must exist", "$.targetObjectId"));
        }
        if (draft.sourceObjectId() != null && draft.sourceObjectId().equals(draft.targetObjectId())) {
            issues.add(issue("leumitdb.l0Relationship.selfRelationship", "Source and target objects must differ", "$.targetObjectId"));
        }

        List<ColumnPairDraft> pairs = normalizedPairs(draft.columnPairs());
        if (pairs.isEmpty()) {
            issues.add(issue("leumitdb.l0Relationship.requiredColumnPairs", "Relationship requires at least one column pair", "$.columnPairs"));
        }

        validateCardinality(draft.cardinality(), issues);
        validateStatus(draft.status(), issues);
        validatePairs(draft, pairs, issues);

        if (issues.isEmpty()) {
            validateDuplicates(normalizedDraft(draft), issues);
        }
        return issues;
    }

    private void validatePairs(
            L0RelationshipDraft draft,
            List<ColumnPairDraft> pairs,
            List<L0RelationshipValidationIssue> issues) {
        Set<Integer> ordinals = new HashSet<>();
        Set<UUID> sourceColumns = new HashSet<>();
        Set<UUID> targetColumns = new HashSet<>();
        for (int pairIndex = 0; pairIndex < pairs.size(); pairIndex++) {
            ColumnPairDraft pair = pairs.get(pairIndex);
            String pairPath = "$.columnPairs[" + pairIndex + "]";
            if (pair.ordinal() < 1 || !ordinals.add(pair.ordinal())) {
                issues.add(issue("leumitdb.l0Relationship.invalidColumnPairOrdinal", "Column pair ordinal must be unique and positive", pairPath + ".ordinal"));
            }
            EndpointColumn source = resolveColumn(pair.sourceColumnId(), "source", pairPath + ".sourceColumnId", issues);
            EndpointColumn target = resolveColumn(pair.targetColumnId(), "target", pairPath + ".targetColumnId", issues);
            if (source != null) {
                if (!sourceColumns.add(source.id())) {
                    issues.add(issue("leumitdb.l0Relationship.duplicateSourceColumn", "Source column appears more than once", pairPath + ".sourceColumnId"));
                }
                if (draft.sourceObjectId() != null && !source.relationId().equals(draft.sourceObjectId())) {
                    issues.add(issue("leumitdb.l0Relationship.sourceColumnObjectMismatch", "Source column must belong to source object", pairPath + ".sourceColumnId"));
                }
            }
            if (target != null) {
                if (!targetColumns.add(target.id())) {
                    issues.add(issue("leumitdb.l0Relationship.duplicateTargetColumn", "Target column appears more than once", pairPath + ".targetColumnId"));
                }
                if (draft.targetObjectId() != null && !target.relationId().equals(draft.targetObjectId())) {
                    issues.add(issue("leumitdb.l0Relationship.targetColumnObjectMismatch", "Target column must belong to target object", pairPath + ".targetColumnId"));
                }
            }
            if (source != null && target != null && !compatible(source, target)) {
                issues.add(L0RelationshipValidationIssue.error(
                        "leumitdb.l0Relationship.incompatibleColumnTypes",
                        "Source and target column types are not compatible",
                        Map.of(
                                "path", pairPath,
                                "sourceColumnId", source.id(),
                                "sourceCalciteTypeName", source.calciteTypeName(),
                                "targetColumnId", target.id(),
                                "targetCalciteTypeName", target.calciteTypeName())));
            }
        }
    }

    private EndpointColumn resolveColumn(
            UUID columnId,
            String side,
            String path,
            List<L0RelationshipValidationIssue> issues) {
        if (columnId == null) {
            issues.add(issue("leumitdb.l0Relationship.missingColumn", "Column id is required", path));
            return null;
        }
        return repository.findEndpointColumn(columnId).orElseGet(() -> {
            issues.add(L0RelationshipValidationIssue.error(
                    "leumitdb.l0Relationship.missingColumn",
                    side + " column must exist",
                    Map.of("path", path, "columnId", columnId)));
            return null;
        });
    }

    private void validateDuplicates(L0RelationshipDraft draft, List<L0RelationshipValidationIssue> issues) {
        RelationshipKey candidate = RelationshipKey.from(draft);
        RelationshipKey converse = candidate.converse();
        for (L0RelationshipSnapshot existing : repository.listRelationships()) {
            RelationshipKey existingKey = RelationshipKey.from(existing);
            if (candidate.equals(existingKey)) {
                issues.add(issue("leumitdb.l0Relationship.duplicate", "Relationship duplicates an existing relationship", "$"));
                return;
            }
            if (converse.equals(existingKey)) {
                issues.add(issue("leumitdb.l0Relationship.converseDuplicate", "Relationship duplicates an existing relationship in reverse", "$"));
                return;
            }
        }
    }

    private static boolean compatible(EndpointColumn source, EndpointColumn target) {
        String sourceFamily = typeFamily(source);
        String targetFamily = typeFamily(target);
        return sourceFamily != null && sourceFamily.equals(targetFamily);
    }

    private static String typeFamily(EndpointColumn column) {
        if (column.largeObject() || column.specialType()) {
            return null;
        }
        String type = normalizeUpper(column.calciteTypeName());
        if (type == null) {
            type = normalizeUpper(column.sourceSqlTypeName());
        }
        if (type == null) {
            return null;
        }
        if (type.startsWith("DEC") || type.equals("INTEGER") || type.equals("BIGINT")
                || type.equals("SMALLINT") || type.equals("TINYINT") || type.equals("DOUBLE")
                || type.equals("FLOAT") || type.equals("REAL")) {
            return "NUMERIC";
        }
        if (type.contains("CHAR") || type.equals("VARCHAR")) {
            return "CHARACTER";
        }
        if (type.equals("DATE")) {
            return "DATE";
        }
        if (type.equals("TIME")) {
            return "TIME";
        }
        if (type.contains("TIMESTAMP")) {
            return "TIMESTAMP";
        }
        return type;
    }

    private static void validateCardinality(String cardinality, List<L0RelationshipValidationIssue> issues) {
        String normalized = normalizeUpper(cardinality);
        if (normalized == null || !CARDINALITIES.contains(normalized)) {
            issues.add(issue("leumitdb.l0Relationship.invalidCardinality", "Cardinality is invalid", "$.cardinality"));
        }
    }

    private static void validateStatus(String status, List<L0RelationshipValidationIssue> issues) {
        String normalized = normalizeStatus(status);
        if (normalized == null || !STATUSES.contains(normalized)) {
            issues.add(issue("leumitdb.l0Relationship.invalidStatus", "Status is invalid", "$.status"));
        }
    }

    private static L0RelationshipDraft normalizedDraft(L0RelationshipDraft draft) {
        return new L0RelationshipDraft(
                normalizeKind(draft.kind()),
                draft.sourceObjectId(),
                draft.targetObjectId(),
                normalizedPairs(draft.columnPairs()),
                normalizeUpper(draft.cardinality()),
                normalizeStatus(draft.status()));
    }

    private static List<ColumnPairDraft> normalizedPairs(List<ColumnPairDraft> pairs) {
        if (pairs == null) {
            return List.of();
        }
        return pairs.stream()
                .sorted(Comparator.comparingInt(ColumnPairDraft::ordinal))
                .toList();
    }

    private static String normalizeKind(String value) {
        String normalized = normalizeUpper(value);
        return normalized == null ? "" : normalized;
    }

    private static String normalizeStatus(String value) {
        if (value == null || value.isBlank()) {
            return "draft";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizeUpper(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private static L0RelationshipValidationIssue issue(String code, String message, String path) {
        return L0RelationshipValidationIssue.error(code, message, Map.of("path", path));
    }

    private record RelationshipKey(
            UUID sourceObjectId,
            UUID targetObjectId,
            List<RelationshipPairKey> pairs) {

        static RelationshipKey from(L0RelationshipDraft relationship) {
            return new RelationshipKey(
                    relationship.sourceObjectId(),
                    relationship.targetObjectId(),
                    relationship.columnPairs().stream()
                            .map(pair -> new RelationshipPairKey(pair.sourceColumnId(), pair.targetColumnId()))
                            .toList());
        }

        static RelationshipKey from(L0RelationshipSnapshot relationship) {
            return new RelationshipKey(
                    relationship.sourceObjectId(),
                    relationship.targetObjectId(),
                    relationship.columnPairs().stream()
                            .map(pair -> new RelationshipPairKey(pair.sourceColumnId(), pair.targetColumnId()))
                            .toList());
        }

        RelationshipKey converse() {
            return new RelationshipKey(
                    targetObjectId,
                    sourceObjectId,
                    pairs.stream()
                            .map(RelationshipPairKey::converse)
                            .toList());
        }
    }

    private record RelationshipPairKey(UUID sourceColumnId, UUID targetColumnId) {
        RelationshipPairKey converse() {
            return new RelationshipPairKey(targetColumnId, sourceColumnId);
        }
    }
}
