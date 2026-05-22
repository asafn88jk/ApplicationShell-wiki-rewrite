package com.leumitdb.api.catalog;

import com.leumitdb.catalog.MetadataCatalogService;
import com.leumitdb.catalog.MetadataSetInputRow;
import com.leumitdb.catalog.MetadataSetMemberRow;
import com.leumitdb.catalog.MetadataSetRow;
import java.util.List;

public final class MetadataCatalogViews {
    private MetadataCatalogViews() {}

    public static MetadataSetView toView(MetadataCatalogService.MetadataSetSnapshot snapshot) {
        return toView(snapshot.set(), snapshot.inputs(), snapshot.members());
    }

    public static MetadataSetView toView(MetadataSetRow set, List<MetadataSetInputRow> inputs, List<MetadataSetMemberRow> members) {
        return new MetadataSetView(
                set.id(),
                set.setKind().name(),
                set.name(),
                set.displayName(),
                set.description(),
                set.createdAt(),
                set.updatedAt(),
                inputs.stream().map(MetadataCatalogViews::toInputView).toList(),
                members.stream().map(MetadataCatalogViews::toMemberView).toList());
    }

    private static MetadataSetInputView toInputView(MetadataSetInputRow input) {
        return new MetadataSetInputView(
                input.id(), input.ordinalPosition(), input.sqlSchema(), input.sqlName(),
                input.includeRelatedAccessPaths(), input.includeRelatedDerivedRelations(),
                input.lastStatus(), input.lastDiagnosticCode(), input.lastTargetRelationId(),
                input.lastTargetAccessPathId(), input.lastImportedAt());
    }

    private static MetadataSetMemberView toMemberView(MetadataSetMemberRow member) {
        return new MetadataSetMemberView(
                member.id(), member.relationId(), member.accessPathId(), member.memberRole(),
                member.memberTargetKey(), member.stableKey(), member.sqlSchema(), member.sqlName(),
                member.relationKind(), member.sourceKind());
    }
}
