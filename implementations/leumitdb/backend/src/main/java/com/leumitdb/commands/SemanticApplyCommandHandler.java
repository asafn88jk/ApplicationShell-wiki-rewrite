package com.leumitdb.commands;

/**
 * Marker interface for backend-mutating commands.
 *
 * <p>Implementations must build a candidate Jena graph, run declared SHACL validation, and commit/promote only after
 * the semantic validation report conforms.
 */
public interface SemanticApplyCommandHandler<P> extends LeumitDbCommandHandler<P> {
    SemanticValidationPlan semanticValidationPlan();
}
