package com.leumitdb.testsupport;

import com.leumitdb.semantic.store.DatasetTransactionTemplate;

public class SemanticTestStoreReset {
    private final DatasetTransactionTemplate transactions;

    public SemanticTestStoreReset(DatasetTransactionTemplate transactions) {
        this.transactions = transactions;
    }

    public void clear() {
        transactions.writeVoid(dataset -> {
            java.util.List<String> names = new java.util.ArrayList<>();
            dataset.listNames().forEachRemaining(names::add);
            names.forEach(dataset::removeNamedModel);
        });
    }
}
