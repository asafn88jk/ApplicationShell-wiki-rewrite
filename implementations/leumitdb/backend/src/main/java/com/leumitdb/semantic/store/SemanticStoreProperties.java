package com.leumitdb.semantic.store;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "leumitdb.semantic.store")
public record SemanticStoreProperties(
        Path datasetPath,
        Path lockPath) {

    public SemanticStoreProperties {
        datasetPath = datasetPath == null ? Path.of("data/semantic-shell/jena-dataset") : datasetPath;
        lockPath = lockPath == null ? datasetPath.resolve("semantic-store.lock") : lockPath;
    }
}
