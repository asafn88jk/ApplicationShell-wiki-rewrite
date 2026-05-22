package com.leumitdb.catalog.commands;

import com.leumitdb.catalog.MetadataCatalogService;
import com.leumitdb.catalog.MetadataSetInputRow;
import com.leumitdb.catalog.MetadataSetMemberRow;
import com.leumitdb.catalog.MetadataSetRow;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

record MetadataSetCommandView(
        UUID id,
        String setKind,
        String name,
        String displayName,
        String description,
        Instant createdAt,
        Instant updatedAt,
        List<InputView> inputs,
        List<MemberView> members) {

    static MetadataSetCommandView from(MetadataCatalogService.MetadataSetSnapshot snapshot) {
        return from(snapshot.set(), snapshot.inputs(), snapshot.members());
    }

    static MetadataSetCommandView from(MetadataSetRow set, List<MetadataSetInputRow> inputs, List<MetadataSetMemberRow> members) {
        return new MetadataSetCommandView(
                set.id(),
                set.setKind().name(),
                set.name(),
                set.displayName(),
                set.description(),
                set.createdAt(),
                set.updatedAt(),
                inputs.stream().map(InputView::from).toList(),
                members.stream().map(MemberView::from).toList());
    }

    record InputView(
            UUID id,
            int ordinalPosition,
            String sqlSchema,
            String sqlName,
            boolean includeRelatedAccessPaths,
            boolean includeRelatedDerivedRelations,
            String lastStatus,
            String lastDiagnosticCode,
            UUID lastTargetRelationId,
            UUID lastTargetAccessPathId,
            Instant lastImportedAt) {
        static InputView from(MetadataSetInputRow input) {
            return new InputView(
                    input.id(), input.ordinalPosition(), input.sqlSchema(), input.sqlName(),
                    input.includeRelatedAccessPaths(), input.includeRelatedDerivedRelations(),
                    input.lastStatus(), input.lastDiagnosticCode(), input.lastTargetRelationId(),
                    input.lastTargetAccessPathId(), input.lastImportedAt());
        }
    }

    record MemberView(
            UUID id,
            UUID relationId,
            UUID accessPathId,
            String memberRole,
            String memberTargetKey,
            String stableKey,
            String sqlSchema,
            String sqlName,
            String relationKind,
            String sourceKind) {
        static MemberView from(MetadataSetMemberRow member) {
            return new MemberView(
                    member.id(), member.relationId(), member.accessPathId(), member.memberRole(),
                    member.memberTargetKey(), member.stableKey(), member.sqlSchema(), member.sqlName(),
                    member.relationKind(), member.sourceKind());
        }
    }
}
