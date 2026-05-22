package com.leumitdb.semantic.store;

import org.apache.jena.query.Dataset;
import org.apache.jena.query.DatasetFactory;

public final class InMemoryDatasetProvider implements DatasetProvider {
    private final Dataset dataset = DatasetFactory.createTxnMem();

    @Override
    public Dataset dataset() {
        return dataset;
    }
}
