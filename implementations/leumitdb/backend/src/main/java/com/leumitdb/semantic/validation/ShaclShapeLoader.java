package com.leumitdb.semantic.validation;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFDataMgr;

public final class ShaclShapeLoader {
    private final ClassLoader classLoader;

    public ShaclShapeLoader() {
        this(Thread.currentThread().getContextClassLoader());
    }

    public ShaclShapeLoader(ClassLoader classLoader) {
        this.classLoader = classLoader == null ? ShaclShapeLoader.class.getClassLoader() : classLoader;
    }

    public Model loadDefaultShapes() {
        return load("shacl/semantic-shapes.ttl");
    }

    public Model load(String resourcePath) {
        try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Missing SHACL resource " + resourcePath);
            }
            Model model = ModelFactory.createDefaultModel();
            RDFDataMgr.read(model, inputStream, Lang.TTL);
            return model;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
