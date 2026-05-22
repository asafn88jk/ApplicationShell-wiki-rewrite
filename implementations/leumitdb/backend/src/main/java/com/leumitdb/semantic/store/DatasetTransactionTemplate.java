package com.leumitdb.semantic.store;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import org.apache.jena.query.Dataset;
import org.apache.jena.query.ReadWrite;
import org.apache.jena.query.TxnType;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.shared.Lock;
import org.apache.jena.shared.PrefixMapping;
import org.apache.jena.sparql.core.DatasetGraph;
import org.apache.jena.sparql.core.Transactional;
import org.apache.jena.sparql.util.Context;

public final class DatasetTransactionTemplate {
    private static final String CANDIDATE_GRAPH_SUFFIX = ":candidate:";

    private final DatasetProvider datasetProvider;
    private final ThreadLocal<Dataset> current = new ThreadLocal<>();

    public DatasetTransactionTemplate(DatasetProvider datasetProvider) {
        this.datasetProvider = Objects.requireNonNull(datasetProvider, "datasetProvider is required");
    }

    public <T> T read(Function<Dataset, T> callback) {
        Objects.requireNonNull(callback, "callback is required");
        Dataset active = current.get();
        if (active != null) {
            return callback.apply(active);
        }
        Dataset dataset = datasetProvider.dataset();
        dataset.begin(ReadWrite.READ);
        try {
            return callback.apply(dataset);
        } finally {
            dataset.end();
        }
    }

    public void writeVoid(Consumer<Dataset> callback) {
        Objects.requireNonNull(callback, "callback is required");
        write(dataset -> {
            callback.accept(dataset);
            return null;
        });
    }

    public <T> T write(Function<Dataset, T> callback) {
        Objects.requireNonNull(callback, "callback is required");
        Dataset active = current.get();
        if (active != null) {
            return callback.apply(active);
        }
        Dataset dataset = datasetProvider.dataset();
        dataset.begin(ReadWrite.WRITE);
        current.set(dataset);
        try {
            T result = callback.apply(dataset);
            dataset.commit();
            return result;
        } catch (RuntimeException | Error exception) {
            dataset.abort();
            throw exception;
        } finally {
            current.remove();
            dataset.end();
        }
    }

    public <T> T writeWithIsolatedNamedGraph(String canonicalGraphUri, Function<IsolatedNamedGraphWrite, T> callback) {
        Objects.requireNonNull(callback, "callback is required");
        if (canonicalGraphUri == null || canonicalGraphUri.isBlank()) {
            throw new IllegalArgumentException("canonicalGraphUri is required");
        }
        if (current.get() != null) {
            throw new IllegalStateException("Isolated named graph writes must be started from a top-level transaction");
        }

        Dataset dataset = datasetProvider.dataset();
        dataset.begin(ReadWrite.WRITE);
        String candidateGraphUri = candidateGraphUri(canonicalGraphUri);
        try {
            dataset.removeNamedModel(candidateGraphUri);
            dataset.addNamedModel(candidateGraphUri, copyModel(dataset.getNamedModel(canonicalGraphUri)));
            Dataset isolatedDataset = new NamedGraphAliasDataset(dataset, Map.of(canonicalGraphUri, candidateGraphUri));
            current.set(isolatedDataset);

            T result = callback.apply(new IsolatedNamedGraphWrite(isolatedDataset, canonicalGraphUri, candidateGraphUri));

            dataset.replaceNamedModel(canonicalGraphUri, copyModel(dataset.getNamedModel(candidateGraphUri)));
            dataset.removeNamedModel(candidateGraphUri);
            dataset.commit();
            return result;
        } catch (RuntimeException | Error exception) {
            dataset.abort();
            throw exception;
        } finally {
            current.remove();
            dataset.end();
        }
    }

    private static Model copyModel(Model model) {
        return ModelFactory.createDefaultModel().add(model);
    }

    private static String candidateGraphUri(String canonicalGraphUri) {
        return canonicalGraphUri + CANDIDATE_GRAPH_SUFFIX + UUID.randomUUID();
    }

    public record IsolatedNamedGraphWrite(Dataset dataset, String canonicalGraphUri, String candidateGraphUri) {}

    private static final class NamedGraphAliasDataset implements Dataset {
        private final Dataset delegate;
        private final Map<String, String> aliases;

        private NamedGraphAliasDataset(Dataset delegate, Map<String, String> aliases) {
            this.delegate = Objects.requireNonNull(delegate, "delegate is required");
            this.aliases = Map.copyOf(aliases);
        }

        @Override
        public Model getDefaultModel() {
            return delegate.getDefaultModel();
        }

        @Override
        public Model getUnionModel() {
            return delegate.getUnionModel();
        }

        @Override
        public Dataset setDefaultModel(Model model) {
            delegate.setDefaultModel(model);
            return this;
        }

        @Override
        public Model getNamedModel(String uri) {
            return delegate.getNamedModel(resolve(uri));
        }

        @Override
        public Model getNamedModel(Resource resource) {
            return getNamedModel(resource.getURI());
        }

        @Override
        public boolean containsNamedModel(String uri) {
            return delegate.containsNamedModel(resolve(uri));
        }

        @Override
        public boolean containsNamedModel(Resource resource) {
            return containsNamedModel(resource.getURI());
        }

        @Override
        public Dataset addNamedModel(String uri, Model model) {
            delegate.addNamedModel(resolve(uri), model);
            return this;
        }

        @Override
        public Dataset addNamedModel(Resource resource, Model model) {
            return addNamedModel(resource.getURI(), model);
        }

        @Override
        public Dataset removeNamedModel(String uri) {
            delegate.removeNamedModel(resolve(uri));
            return this;
        }

        @Override
        public Dataset removeNamedModel(Resource resource) {
            return removeNamedModel(resource.getURI());
        }

        @Override
        public Dataset replaceNamedModel(String uri, Model model) {
            delegate.replaceNamedModel(resolve(uri), model);
            return this;
        }

        @Override
        public Dataset replaceNamedModel(Resource resource, Model model) {
            return replaceNamedModel(resource.getURI(), model);
        }

        @Override
        public Iterator<String> listNames() {
            return delegate.listNames();
        }

        @Override
        public Iterator<Resource> listModelNames() {
            return delegate.listModelNames();
        }

        @Override
        public Lock getLock() {
            return delegate.getLock();
        }

        @Override
        public Context getContext() {
            return delegate.getContext();
        }

        @Override
        public boolean supportsTransactions() {
            return delegate.supportsTransactions();
        }

        @Override
        public boolean supportsTransactionAbort() {
            return delegate.supportsTransactionAbort();
        }

        @Override
        public void begin(ReadWrite readWrite) {
            delegate.begin(readWrite);
        }

        @Override
        public void begin(TxnType txnType) {
            delegate.begin(txnType);
        }

        @Override
        public boolean promote(Promote promote) {
            return delegate.promote(promote);
        }

        @Override
        public void commit() {
            delegate.commit();
        }

        @Override
        public void abort() {
            delegate.abort();
        }

        @Override
        public boolean isInTransaction() {
            return delegate.isInTransaction();
        }

        @Override
        public void end() {
            delegate.end();
        }

        @Override
        public ReadWrite transactionMode() {
            return delegate.transactionMode();
        }

        @Override
        public TxnType transactionType() {
            return delegate.transactionType();
        }

        @Override
        public DatasetGraph asDatasetGraph() {
            return delegate.asDatasetGraph();
        }

        @Override
        public PrefixMapping getPrefixMapping() {
            return delegate.getPrefixMapping();
        }

        @Override
        public void close() {
            delegate.close();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        private String resolve(String uri) {
            return aliases.getOrDefault(uri, uri);
        }
    }
}
