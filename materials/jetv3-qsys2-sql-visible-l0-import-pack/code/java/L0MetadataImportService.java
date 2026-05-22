package com.jet.v3.ibmi.calcite.l0.importer;

import java.util.HashSet;
import java.util.Set;

public final class L0MetadataImportService {
    private final L0RelationClassifier classifier;
    private final L0AccessPathCollector accessPathCollector;
    private final CalciteTypeMapper typeMapper;

    public L0MetadataImportService(
            L0RelationClassifier classifier,
            L0AccessPathCollector accessPathCollector,
            CalciteTypeMapper typeMapper
    ) {
        this.classifier = classifier;
        this.accessPathCollector = accessPathCollector;
        this.typeMapper = typeMapper;
    }

    public L0ImportResult importTarget(L0ImportRequest request) {
        ImportState state = new ImportState();
        importTargetInternal(request.targetSqlName(), request, state);
        return state.toResult(request);
    }

    private void importTargetInternal(SqlName target, L0ImportRequest request, ImportState state) {
        String stableId = target.schema() + "." + target.name();
        if (!state.visited.add(stableId)) {
            state.addDiagnostic("INFO", "IMPORT_RECURSION_GUARD", "Already imported " + stableId, target);
            return;
        }

        ClassifiedRelation classified = classifier.classify(target);
        switch (classified.kind()) {
            case BASE_RELATION -> importBaseRelation(classified, request, state);
            case DERIVED_RELATION -> importDerivedRelation(classified, request, state);
            case ACCESS_PATH_PROVIDER -> importAccessPathProvider(classified, request, state);
            case NON_IMPORTABLE -> state.addDiagnostic("WARN", "NON_IMPORTABLE", "Target is not importable", target);
        }
    }

    private void importBaseRelation(ClassifiedRelation classified, L0ImportRequest request, ImportState state) {
        L0Relation relation = classifier.loadRelation(classified, typeMapper);
        state.addRelation(relation);
        state.addConstraints(classifier.loadConstraints(relation.id()));

        if (request.includeRelatedAccessPaths()) {
            state.addAccessPaths(accessPathCollector.collectForBaseRelation(relation));
        }
    }

    private void importDerivedRelation(ClassifiedRelation classified, L0ImportRequest request, ImportState state) {
        L0Relation relation = classifier.loadRelation(classified, typeMapper);
        state.addRelation(relation);

        for (SqlName dependency : classifier.loadDependencyTargets(relation.id())) {
            importTargetInternal(dependency, request, state);
            state.addDependency(relation.id(), dependency);
        }
    }

    private void importAccessPathProvider(ClassifiedRelation classified, L0ImportRequest request, ImportState state) {
        SqlName baseRelation = classifier.resolveAccessPathBaseRelation(classified);
        importTargetInternal(baseRelation, request, state);
        state.addAccessPath(accessPathCollector.collectDirectProvider(classified));
    }

    private static final class ImportState {
        private final Set<String> visited = new HashSet<>();

        void addRelation(L0Relation relation) {}
        void addConstraints(java.util.List<L0Constraint> constraints) {}
        void addAccessPaths(java.util.List<L0AccessPath> accessPaths) {}
        void addAccessPath(L0AccessPath accessPath) {}
        void addDependency(String fromRelationId, SqlName dependency) {}
        void addDiagnostic(String severity, String code, String message, SqlName sqlName) {}
        L0ImportResult toResult(L0ImportRequest request) { return new L0ImportResult(); }
    }

    public record SqlName(String schema, String name) {}
    public record L0ImportRequest(SqlName targetSqlName, boolean includeRelatedAccessPaths, boolean includeRelatedDerivedRelations) {}
    public static final class L0ImportResult {}
    public static final class L0Relation { public String id() { return ""; } }
    public static final class L0AccessPath {}
    public static final class L0Constraint {}
}
