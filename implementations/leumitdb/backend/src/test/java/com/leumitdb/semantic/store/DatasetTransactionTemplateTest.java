package com.leumitdb.semantic.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.apache.jena.rdf.model.ResourceFactory;
import org.junit.jupiter.api.Test;

class DatasetTransactionTemplateTest {
    private static final String CANONICAL_GRAPH = "urn:test:graph:canonical";
    private static final String SUBJECT = "urn:test:subject";
    private static final String PROPERTY = "urn:test:property";

    @Test
    void promotesIsolatedCandidateGraphOnlyAfterCallbackSucceeds() {
        DatasetTransactionTemplate transactions = new DatasetTransactionTemplate(new InMemoryDatasetProvider());
        transactions.writeVoid(dataset -> dataset.getNamedModel(CANONICAL_GRAPH)
                .add(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "before"));

        String candidateGraph = transactions.writeWithIsolatedNamedGraph(CANONICAL_GRAPH, isolated -> {
            assertThat(isolated.candidateGraphUri()).isNotEqualTo(CANONICAL_GRAPH);
            isolated.dataset().getNamedModel(CANONICAL_GRAPH).removeAll();
            isolated.dataset().getNamedModel(CANONICAL_GRAPH)
                    .add(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "after");

            assertThat(isolated.dataset().getNamedModel(CANONICAL_GRAPH)
                    .contains(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "after"))
                    .isTrue();
            return isolated.candidateGraphUri();
        });

        transactions.read(dataset -> {
            assertThat(dataset.getNamedModel(CANONICAL_GRAPH)
                    .contains(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "after"))
                    .isTrue();
            assertThat(dataset.getNamedModel(CANONICAL_GRAPH)
                    .contains(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "before"))
                    .isFalse();
            assertThat(dataset.containsNamedModel(candidateGraph)).isFalse();
            return null;
        });
    }

    @Test
    void abortsIsolatedCandidateGraphWithoutChangingCanonicalGraph() {
        DatasetTransactionTemplate transactions = new DatasetTransactionTemplate(new InMemoryDatasetProvider());
        transactions.writeVoid(dataset -> dataset.getNamedModel(CANONICAL_GRAPH)
                .add(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "before"));

        assertThatThrownBy(() -> transactions.writeWithIsolatedNamedGraph(CANONICAL_GRAPH, isolated -> {
            isolated.dataset().getNamedModel(CANONICAL_GRAPH).removeAll();
            isolated.dataset().getNamedModel(CANONICAL_GRAPH)
                    .add(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "after");
            throw new IllegalStateException("candidate rejected");
        })).isInstanceOf(IllegalStateException.class)
                .hasMessage("candidate rejected");

        transactions.read(dataset -> {
            assertThat(dataset.getNamedModel(CANONICAL_GRAPH)
                    .contains(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "before"))
                    .isTrue();
            assertThat(dataset.getNamedModel(CANONICAL_GRAPH)
                    .contains(ResourceFactory.createResource(SUBJECT), ResourceFactory.createProperty(PROPERTY), "after"))
                    .isFalse();
            return null;
        });
    }
}
