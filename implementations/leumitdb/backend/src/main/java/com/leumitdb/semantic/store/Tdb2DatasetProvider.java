package com.leumitdb.semantic.store;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.apache.jena.query.Dataset;
import org.apache.jena.tdb2.TDB2Factory;

public final class Tdb2DatasetProvider implements DatasetProvider, AutoCloseable {
    private final Dataset dataset;
    private final FileChannel lockChannel;
    private final FileLock lock;

    public Tdb2DatasetProvider(SemanticStoreProperties properties) {
        try {
            Path datasetPath = properties.datasetPath();
            Path lockPath = properties.lockPath();
            Files.createDirectories(datasetPath);
            if (lockPath.getParent() != null) {
                Files.createDirectories(lockPath.getParent());
            }
            this.lockChannel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            this.lock = lockChannel.tryLock();
            if (lock == null) {
                throw new IllegalStateException("Semantic store is already locked by another process: " + lockPath);
            }
            this.dataset = TDB2Factory.connectDataset(datasetPath.toString());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to open Semantic Shell dataset", exception);
        }
    }

    @Override
    public Dataset dataset() {
        return dataset;
    }

    @Override
    public void close() throws IOException {
        dataset.close();
        lock.release();
        lockChannel.close();
    }
}
