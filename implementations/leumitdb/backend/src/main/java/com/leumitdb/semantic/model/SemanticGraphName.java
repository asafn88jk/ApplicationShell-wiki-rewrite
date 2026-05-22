package com.leumitdb.semantic.model;

public enum SemanticGraphName {
    ONTOLOGY("graph:ontology"),
    CANONICAL("graph:canonical"),
    CANDIDATES("graph:candidates"),
    PROVENANCE("graph:provenance"),
    CONTRADICTIONS("graph:contradictions"),
    DEPENDENCIES("graph:dependencies"),
    IBMI("graph:ibmi"),
    TESTING("graph:testing"),
    AUTOMATION("graph:automation");

    private final String graphIri;

    SemanticGraphName(String graphIri) {
        this.graphIri = graphIri;
    }

    public String graphIri() {
        return graphIri;
    }

    public String graphUri() {
        return graphIri;
    }
}
