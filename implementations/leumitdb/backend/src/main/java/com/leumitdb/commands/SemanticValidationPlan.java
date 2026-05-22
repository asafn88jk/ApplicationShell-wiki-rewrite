package com.leumitdb.commands;

import java.util.List;

/**
 * Static command contract for semantic validation.
 *
 * <p>Apply commands must declare the candidate graph and SHACL shapes they require before any canonical write.
 */
public record SemanticValidationPlan(
        String candidateGraph,
        List<String> shapeResources,
        boolean required) {

    public SemanticValidationPlan {
        shapeResources = shapeResources == null ? List.of() : List.copyOf(shapeResources);
    }

    public static SemanticValidationPlan required(String candidateGraph, List<String> shapeResources) {
        return new SemanticValidationPlan(candidateGraph, shapeResources, true);
    }

    public SemanticValidationPlan withCandidateGraph(String candidateGraph) {
        return new SemanticValidationPlan(candidateGraph, shapeResources, required);
    }

    public static SemanticValidationPlan notRequired() {
        return new SemanticValidationPlan(null, List.of(), false);
    }
}
