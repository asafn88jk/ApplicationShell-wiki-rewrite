package com.leumitdb.semantic.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.leumitdb.semantic.model.SemanticGraphName;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.semantic.store.InMemoryDatasetProvider;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFParser;
import org.junit.jupiter.api.Test;

class ShaclValidationServiceTest {

    @Test
    void validatesTinyCanonicalTurtleDataAgainstClasspathShapes() {
        InMemoryDatasetProvider provider = new InMemoryDatasetProvider();
        DatasetTransactionTemplate transactions = new DatasetTransactionTemplate(provider);
        ShaclValidationService validationService = new ShaclValidationService();

        transactions.writeVoid(dataset -> RDFParser.fromString(validEntityTtl(), Lang.TTL)
                .parse(dataset.getNamedModel(SemanticGraphName.CANONICAL.graphUri())));

        assertThat(transactions.read(validationService::validateCanonicalGraph).conforms()).isTrue();

        transactions.writeVoid(dataset -> RDFParser.fromString(invalidEntityTtl(), Lang.TTL)
                .parse(dataset.getNamedModel(SemanticGraphName.CANONICAL.graphUri())));

        var invalidReport = transactions.read(validationService::validateCanonicalGraph);

        assertThat(invalidReport.conforms()).isFalse();
        assertThat(invalidReport.issues())
                .anySatisfy(issue -> {
                    assertThat(issue.focusNode()).contains("missing-context");
                    assertThat(issue.path()).contains("boundedContext");
                });
    }

    @Test
    void rejectsEmptyShapeResourceList() {
        ShaclValidationService validationService = new ShaclValidationService();

        assertThatThrownBy(() -> validationService.validate(
                        org.apache.jena.rdf.model.ModelFactory.createDefaultModel(), java.util.List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("At least one SHACL resource path");
    }

    private static String validEntityTtl() {
        return """
                @prefix jet: <https://jet.local/vocab/jet#> .
                @prefix ddd: <https://jet.local/vocab/ddd#> .
                @prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .

                <https://leumitdb.local/id/entity/referral> a ddd:Entity ;
                  jet:id "referral" ;
                  rdfs:label "Referral" ;
                  ddd:boundedContext "Laboratory" .
                """;
    }

    private static String invalidEntityTtl() {
        return """
                @prefix jet: <https://jet.local/vocab/jet#> .
                @prefix ddd: <https://jet.local/vocab/ddd#> .
                @prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .

                <https://leumitdb.local/id/entity/missing-context> a ddd:Entity ;
                  jet:id "missing-context" ;
                  rdfs:label "Missing Context" .
                """;
    }
}
