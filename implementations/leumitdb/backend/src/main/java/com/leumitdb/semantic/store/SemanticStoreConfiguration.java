package com.leumitdb.semantic.store;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.leumitdb.semantic.validation.ShaclValidationService;

@Configuration
@EnableConfigurationProperties(SemanticStoreProperties.class)
public class SemanticStoreConfiguration {

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean(DatasetProvider.class)
    public DatasetProvider datasetProvider(SemanticStoreProperties properties) {
        return new Tdb2DatasetProvider(properties);
    }

    @Bean
    public DatasetTransactionTemplate datasetTransactionTemplate(DatasetProvider datasetProvider) {
        return new DatasetTransactionTemplate(datasetProvider);
    }

    @Bean
    public SemanticRecordStore semanticRecordStore(DatasetTransactionTemplate transactions, ObjectMapper objectMapper) {
        return new SemanticRecordStore(transactions, objectMapper);
    }

    @Bean
    public ShaclValidationService shaclValidationService() {
        return new ShaclValidationService();
    }
}
