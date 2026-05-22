package com.leumitdb.semantic.store;

import org.apache.jena.query.Dataset;

public interface DatasetProvider {
    Dataset dataset();
}
