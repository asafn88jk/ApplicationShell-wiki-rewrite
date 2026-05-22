package com.leumitdb.semantic.validation;

import com.leumitdb.semantic.model.SemanticGraphName;
import com.leumitdb.semantic.model.SemanticValidationReport;
import java.util.List;
import java.util.Objects;
import org.apache.jena.query.Dataset;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.shacl.ShaclValidator;

/**
 * Validates named graph content against packaged SHACL shapes.
 */
public final class ShaclValidationService {

    public static final String DEFAULT_SHAPES = "shacl/semantic-shapes.ttl";
    public static final List<String> CANONICAL_SHAPE_RESOURCES = List.of(DEFAULT_SHAPES);
    public static final List<String> CANDIDATE_SHAPE_RESOURCES = List.of(DEFAULT_SHAPES);

    private final ShaclShapeLoader shapeLoader;
    private final SemanticValidationReportMapper reportMapper;

    public ShaclValidationService() {
        this(new ShaclShapeLoader(), new SemanticValidationReportMapper());
    }

    public ShaclValidationService(ShaclShapeLoader shapeLoader, SemanticValidationReportMapper reportMapper) {
        this.shapeLoader = Objects.requireNonNull(shapeLoader, "shapeLoader is required");
        this.reportMapper = Objects.requireNonNull(reportMapper, "reportMapper is required");
    }

    public SemanticValidationReport validateCanonicalGraph(Dataset dataset) {
        Objects.requireNonNull(dataset, "dataset is required");
        return validate(dataset.getNamedModel(SemanticGraphName.CANONICAL.graphUri()), CANONICAL_SHAPE_RESOURCES);
    }

    public SemanticValidationReport validateCandidateGraph(Dataset dataset) {
        Objects.requireNonNull(dataset, "dataset is required");
        Model candidateModel = dataset.getNamedModel(SemanticGraphName.CANDIDATES.graphUri());
        Model provenanceModel = dataset.getNamedModel(SemanticGraphName.PROVENANCE.graphUri());
        return validate(candidateModel.union(provenanceModel), CANDIDATE_SHAPE_RESOURCES);
    }

    public SemanticValidationReport validate(Model dataModel) {
        return validate(dataModel, DEFAULT_SHAPES);
    }

    public SemanticValidationReport validate(Model dataModel, String resourcePath) {
        Objects.requireNonNull(dataModel, "dataModel is required");
        Model shapes = shapeLoader.load(resourcePath);
        return reportMapper.map(ShaclValidator.get().validate(shapes.getGraph(), dataModel.getGraph()));
    }

    public SemanticValidationReport validate(Model dataModel, List<String> resourcePaths) {
        Objects.requireNonNull(dataModel, "dataModel is required");
        Objects.requireNonNull(resourcePaths, "resourcePaths are required");
        if (resourcePaths.isEmpty()) {
            throw new IllegalArgumentException("At least one SHACL resource path is required");
        }
        Model shapes = ModelFactory.createDefaultModel();
        resourcePaths.forEach(resourcePath -> shapes.add(shapeLoader.load(resourcePath)));
        return reportMapper.map(ShaclValidator.get().validate(shapes.getGraph(), dataModel.getGraph()));
    }
}
