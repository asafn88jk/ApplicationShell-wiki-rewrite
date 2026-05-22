package com.leumitdb.testsupport;

import com.leumitdb.semantic.store.DatasetProvider;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import org.apache.jena.query.DatasetFactory;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class SemanticTestConfiguration {
    @Bean(name = "datasetProvider")
    @Primary
    DatasetProvider datasetProvider() {
        var dataset = DatasetFactory.createTxnMem();
        return () -> dataset;
    }

    @Bean
    SemanticTestStoreReset semanticTestStoreReset(DatasetTransactionTemplate transactions) {
        return new SemanticTestStoreReset(transactions);
    }
}
