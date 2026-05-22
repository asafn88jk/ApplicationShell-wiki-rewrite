package com.leumitdb.commands;

import com.leumitdb.semantic.model.SemanticValidationIssue;
import com.leumitdb.semantic.model.SemanticValidationReport;
import com.leumitdb.semantic.store.DatasetProvider;
import com.leumitdb.semantic.validation.ShaclValidationService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.apache.jena.query.Dataset;
import org.apache.jena.query.ReadWrite;
import org.apache.jena.rdf.model.Model;
import org.springframework.stereotype.Component;

/**
 * Runs declared SHACL/Jena command validation before command handlers can mutate durable state.
 */
@Component
public class SemanticCommandValidationService {
    private final DatasetProvider datasetProvider;
    private final ShaclValidationService shaclValidationService;

    public SemanticCommandValidationService(DatasetProvider datasetProvider, ShaclValidationService shaclValidationService) {
        this.datasetProvider = Objects.requireNonNull(datasetProvider, "datasetProvider is required");
        this.shaclValidationService = Objects.requireNonNull(shaclValidationService, "shaclValidationService is required");
    }

    public List<ValidationIssue> validate(SemanticValidationPlan plan) {
        List<ValidationIssue> planIssues = validatePlan(plan);
        if (!planIssues.isEmpty() || plan == null || !plan.required()) {
            return planIssues;
        }
        Dataset dataset = datasetProvider.dataset();
        dataset.begin(ReadWrite.READ);
        try {
            return validate(dataset, plan);
        } catch (RuntimeException exception) {
            return List.of(ValidationIssue.semanticValidation(
                    "leumitdb.command.semanticValidationFailed",
                    exception.getMessage() == null ? "Semantic validation failed." : exception.getMessage(),
                    Map.of("candidateGraph", plan.candidateGraph())));
        } finally {
            dataset.end();
        }
    }

    public List<ValidationIssue> validate(Dataset dataset, SemanticValidationPlan plan) {
        List<ValidationIssue> planIssues = validatePlan(plan);
        if (!planIssues.isEmpty() || plan == null || !plan.required()) {
            return planIssues;
        }
        Model candidate = dataset.getNamedModel(plan.candidateGraph());
        SemanticValidationReport report = shaclValidationService.validate(candidate, plan.shapeResources());
        if (report.conforms()) {
            return List.of();
        }
        return report.issues().stream().map(this::mapIssue).toList();
    }

    private List<ValidationIssue> validatePlan(SemanticValidationPlan plan) {
        if (plan == null || !plan.required()) {
            return List.of();
        }
        if (plan.candidateGraph() == null || plan.candidateGraph().isBlank()) {
            return List.of(ValidationIssue.semanticValidation(
                    "leumitdb.command.semanticValidationPlanMissingGraph",
                    "Semantic validation plan must declare a candidate graph.",
                    Map.of("field", "candidateGraph")));
        }
        if (plan.shapeResources().isEmpty()) {
            return List.of(ValidationIssue.semanticValidation(
                    "leumitdb.command.semanticValidationPlanMissingShapes",
                    "Semantic validation plan must declare at least one SHACL shape resource.",
                    Map.of("field", "shapeResources")));
        }
        return List.of();
    }

    private ValidationIssue mapIssue(SemanticValidationIssue issue) {
        return ValidationIssue.semanticValidation(
                "leumitdb.command.shaclViolation",
                issue.message() == null ? "SHACL validation failed." : issue.message(),
                Map.of(
                        "focusNode", nullToBlank(issue.focusNode()),
                        "path", nullToBlank(issue.path()),
                        "severity", nullToBlank(issue.severity()),
                        "sourceShape", nullToBlank(issue.sourceShape())));
    }

    private static String nullToBlank(String value) {
        return value == null ? "" : value;
    }
}
