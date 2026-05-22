package com.leumitdb.ibmi.metadata;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class L0MetadataImportService {

    private static final String TARGET_NOT_FOUND = "TARGET_NOT_FOUND";
    private static final String QSYS2_DISCOVERY_FAILED = "QSYS2_DISCOVERY_FAILED";

    private final L0MetadataCatalogStore store;
    private final Qsys2MetadataClient metadataClient;

    public L0MetadataImportService(L0MetadataCatalogStore store, Qsys2MetadataClient metadataClient) {
        this.store = store;
        this.metadataClient = metadataClient;
    }

    public L0ImportResult importInput(Connection connection, MetadataInput input, ImportOptions options) {
        long generation = store.nextGeneration();
        try {
            ImportPlan plan = discover(connection, input.sqlNameRef(), options, new HashSet<>(), generation);
            if (plan == null) {
                String message = "Target was not found: " + input.sqlNameRef().qualifiedName();
                store.markMissing(input, TARGET_NOT_FOUND, message);
                return L0ImportResult.missing(TARGET_NOT_FOUND, message);
            }
            PersistedPlan persisted = persistPlan(input, plan, generation);
            return L0ImportResult.imported(
                    plan.branch(),
                    persisted.targetRelationId(),
                    persisted.targetAccessPathId(),
                    plan.discoveredMetadata());
        } catch (SQLException exception) {
            String message = "IBM i metadata discovery failed";
            store.markFailed(input, QSYS2_DISCOVERY_FAILED, message);
            return L0ImportResult.failed(QSYS2_DISCOVERY_FAILED, message);
        }
    }

    private PersistedPlan persistPlan(MetadataInput input, ImportPlan plan, long generation) {
        if (plan.branch() == ImportBranch.ACCESS_PATH_PROVIDER) {
            UUID baseId = persistPlan(input, plan.related().getFirst(), generation).targetRelationId();
            UUID accessPathId = store.upsertAccessPath(baseId, plan.accessPath(), plan.keys(), generation);
            store.ensureMembership(input.setId(), baseId, accessPathId, input.id());
            store.markImported(input.id(), baseId, accessPathId);
            return new PersistedPlan(baseId, accessPathId);
        }

        String relationKind = plan.branch() == ImportBranch.BASE_RELATION ? "BASE" : "DERIVED";
        UUID relationId = store.upsertRelation(plan.resolved(), relationKind, plan.sourceKind(), generation);
        store.replaceColumns(relationId, plan.columns());
        store.ensureGlobalSet();
        store.ensureMembership(input.setId(), relationId, null, input.id());

        for (ImportPlan related : plan.related()) {
            UUID relatedId = persistPlan(input, related, generation).targetRelationId();
            if (relatedId == null) {
                throw new IllegalStateException("Related relation import did not return a relation id");
            }
        }
        if (plan.branch() == ImportBranch.DERIVED_RELATION) {
            store.replaceDependencies(relationId, plan.dependencies());
        }

        for (AccessPathPlan accessPath : plan.accessPaths()) {
            UUID baseRelationId = store.relationId(accessPath.index().baseRelationName()).orElse(relationId);
            UUID accessPathId = store.upsertAccessPath(baseRelationId, accessPath.index(), accessPath.keys(), generation);
            store.ensureMembership(input.setId(), baseRelationId, accessPathId, input.id());
        }

        store.markImported(input.id(), relationId, null);
        return new PersistedPlan(relationId, null);
    }

    private ImportPlan discover(
            Connection connection,
            SqlName name,
            ImportOptions options,
            Set<String> visited,
            long generation)
            throws SQLException {
        String visitKey = name.qualifiedName();
        if (!visited.add(visitKey)) {
            return null;
        }
        Optional<ResolvedSqlObject> resolvedMaybe = metadataClient.resolveTarget(connection, name);
        if (resolvedMaybe.isEmpty()) {
            Optional<IndexMetadata> index = metadataClient.loadSqlIndexByName(connection, name);
            if (index.isEmpty()) {
                return null;
            }
            return accessPathProviderPlan(connection, index.get(), options, visited, generation);
        }

        ResolvedSqlObject resolved = resolvedMaybe.get();
        ImportBranch branch = classify(resolved);
        if (branch == ImportBranch.ACCESS_PATH_PROVIDER) {
            IndexMetadata index = metadataClient.loadSqlIndexByName(connection, name)
                    .orElseGet(() -> new IndexMetadata(
                            resolved.name(),
                            resolved.systemSchema(),
                            resolved.baseRelationName(),
                            resolved.systemName(),
                            "SQL_INDEX",
                            Boolean.TRUE.equals(resolved.uniqueIndex())));
            return accessPathProviderPlan(connection, index, options, visited, generation);
        }

        List<ColumnMetadata> columns = metadataClient.loadColumns(connection, resolved.name());
        List<ImportPlan> related = new ArrayList<>();
        List<DependencyMetadata> dependencies = List.of();
        List<AccessPathPlan> accessPaths = new ArrayList<>();
        if (branch == ImportBranch.BASE_RELATION && options.includeRelatedAccessPaths()) {
            for (IndexMetadata index : metadataClient.loadSqlIndexesForBase(connection, resolved.name())) {
                accessPaths.add(new AccessPathPlan(index, metadataClient.loadIndexKeys(connection, index.providerName())));
            }
        }
        if (branch == ImportBranch.DERIVED_RELATION) {
            dependencies = dependenciesFor(connection, resolved);
            for (DependencyMetadata dependency : dependencies) {
                ImportPlan dependent = discover(connection, dependency.targetName(), options, visited, generation);
                if (dependent != null) {
                    related.add(dependent);
                }
            }
            if (resolved.basedOnRelations().size() == 1 && resolved.numberKeyFields() > 0) {
                List<KeyMetadata> keys = metadataClient.loadIndexKeys(connection, resolved.name());
                if (!keys.isEmpty()) {
                    SqlName baseName = resolved.basedOnRelations().getFirst();
                    ImportPlan base = discover(connection, baseName, options, visited, generation);
                    if (base != null && related.stream().noneMatch(plan -> plan.resolved().name().equals(base.resolved().name()))) {
                        related.add(base);
                    }
                    accessPaths.add(new AccessPathPlan(
                            new IndexMetadata(resolved.name(), resolved.systemSchema(), baseName, resolved.systemName(), "DDS_LF", false),
                            keys));
                }
            }
        }
        return new ImportPlan(
                branch,
                resolved,
                sourceKind(resolved, branch),
                columns,
                related,
                dependencies,
                accessPaths,
                null,
                List.of(),
                discoveredMetadata(resolved, branch));
    }

    private ImportPlan accessPathProviderPlan(
            Connection connection,
            IndexMetadata index,
            ImportOptions options,
            Set<String> visited,
            long generation)
            throws SQLException {
        ImportPlan base = discover(connection, index.baseRelationName(), options, visited, generation);
        if (base == null) {
            return null;
        }
        return new ImportPlan(
                ImportBranch.ACCESS_PATH_PROVIDER,
                ResolvedSqlObject.index(index.providerName(), index.baseRelationName(), index.uniqueTuple()),
                "SQL_INDEX",
                List.of(),
                List.of(base),
                List.of(),
                List.of(),
                index,
                metadataClient.loadIndexKeys(connection, index.providerName()),
                base.discoveredMetadata());
    }

    private List<DependencyMetadata> dependenciesFor(Connection connection, ResolvedSqlObject resolved) throws SQLException {
        List<DependencyMetadata> dependencies = new ArrayList<>(metadataClient.loadViewDependencies(connection, resolved.name()));
        for (SqlName basedOn : resolved.basedOnRelations()) {
            if (dependencies.stream().noneMatch(existing -> existing.targetName().equals(basedOn))) {
                dependencies.add(new DependencyMetadata(basedOn, "VIEW"));
            }
        }
        return dependencies;
    }

    private static ImportBranch classify(ResolvedSqlObject resolved) {
        if (matches(resolved.sqlObjectType(), "INDEX")) {
            return ImportBranch.ACCESS_PATH_PROVIDER;
        }
        if (matches(resolved.sqlObjectType(), "VIEW") || matches(resolved.tableType(), "VIEW") || matches(resolved.nativeType(), "LOGICAL")) {
            return ImportBranch.DERIVED_RELATION;
        }
        return ImportBranch.BASE_RELATION;
    }

    private static String sourceKind(ResolvedSqlObject resolved, ImportBranch branch) {
        if (branch == ImportBranch.ACCESS_PATH_PROVIDER) {
            return "SQL_INDEX";
        }
        if (matches(resolved.nativeType(), "PHYSICAL")) {
            return "DDS_PF";
        }
        if (matches(resolved.nativeType(), "LOGICAL")) {
            return resolved.basedOnRelations().size() > 1 ? "DDS_JLF" : "DDS_LF";
        }
        if (branch == ImportBranch.DERIVED_RELATION) {
            return "SQL_VIEW";
        }
        return "SQL_TABLE";
    }

    private static DiscoveredMetadata discoveredMetadata(ResolvedSqlObject resolved, ImportBranch branch) {
        String relationKind = branch == ImportBranch.DERIVED_RELATION ? "DERIVED" : "BASE";
        String sourceKind = sourceKind(resolved, branch);
        String fingerprint = resolved.name().qualifiedName() + "|" + relationKind + "|" + sourceKind;
        return new DiscoveredMetadata(
                resolved.name(),
                relationKind,
                sourceKind,
                resolved.nativeType(),
                resolved.sqlObjectType(),
                resolved.tableType(),
                fingerprint);
    }

    private static boolean matches(String value, String expected) {
        return value != null && value.toUpperCase().contains(expected);
    }

    private record ImportPlan(
            ImportBranch branch,
            ResolvedSqlObject resolved,
            String sourceKind,
            List<ColumnMetadata> columns,
            List<ImportPlan> related,
            List<DependencyMetadata> dependencies,
            List<AccessPathPlan> accessPaths,
            IndexMetadata accessPath,
            List<KeyMetadata> keys,
            DiscoveredMetadata discoveredMetadata) {}

    private record AccessPathPlan(IndexMetadata index, List<KeyMetadata> keys) {}

    private record PersistedPlan(UUID targetRelationId, UUID targetAccessPathId) {}
}
