package com.leumitdb.graph.commands;

import com.leumitdb.commands.SemanticValidationPlan;
import com.leumitdb.semantic.store.SemanticGraphs;
import java.util.List;

final class GraphCommandSupport {
    private GraphCommandSupport() {}
    static SemanticValidationPlan plan() {
        return SemanticValidationPlan.required(SemanticGraphs.VDB_WORKING_STATE, List.of("shacl/semantic-shapes.ttl"));
    }
}
