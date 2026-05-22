package com.leumitdb.semantic.store;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import org.apache.jena.rdf.model.Literal;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.rdf.model.Statement;
import org.apache.jena.vocabulary.RDF;

/**
 * Durable Semantic Shell record projection.
 *
 * <p>Each object is represented by a stable RDF subject in a named graph. Record fields are emitted as RDF
 * properties and nested arrays/objects are represented as owned RDF resources, not as a single opaque JSON payload.
 * This keeps legacy Java service APIs alive while making the persisted state inspectable by Jena/SHACL/Turtle.
 */
public class SemanticRecordStore {
    public static final String NS = "urn:leumitdb:semantic:";
    private static final String FIELD_NS = NS + "field/";
    private static final Resource ARRAY_TYPE = ResourceFactory.createResource(NS + "SemanticArray");
    private static final Resource OBJECT_TYPE = ResourceFactory.createResource(NS + "SemanticObject");
    private static final Property ITEM = ResourceFactory.createProperty(NS, "item");
    private static final Property INDEX = ResourceFactory.createProperty(NS, "index");
    private static final Property VALUE = ResourceFactory.createProperty(NS, "value");
    private static final Property UPDATED_AT = ResourceFactory.createProperty(NS, "updatedAt");

    private final DatasetTransactionTemplate transactions;
    private final ObjectMapper objectMapper;

    public SemanticRecordStore(DatasetTransactionTemplate transactions, ObjectMapper objectMapper) {
        this.transactions = Objects.requireNonNull(transactions, "transactions is required");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is required");
    }

    public <T> T save(String graphUri, String typeUri, UUID id, T value) {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(value, "value is required");
        transactions.writeVoid(dataset -> {
            Model graph = dataset.getNamedModel(graphUri);
            Resource subject = graph.createResource(resourceUri(typeUri, id));
            removeOwnedRecord(graph, subject);
            subject.addProperty(RDF.type, graph.createResource(typeUri));
            writeObjectFields(graph, subject, objectMapper.valueToTree(value), subject.getURI());
            subject.addLiteral(UPDATED_AT, Instant.now().toString());
        });
        return value;
    }

    public <T> Optional<T> find(String graphUri, String typeUri, UUID id, Class<T> type) {
        if (id == null) {
            return Optional.empty();
        }
        return transactions.read(dataset -> {
            Model graph = dataset.getNamedModel(graphUri);
            Resource subject = graph.createResource(resourceUri(typeUri, id));
            if (!graph.contains(subject, RDF.type, graph.createResource(typeUri))) {
                return Optional.empty();
            }
            return Optional.of(fromJson(readObject(graph, subject), type));
        });
    }

    public <T> List<T> list(String graphUri, String typeUri, Class<T> type) {
        return transactions.read(dataset -> dataset.getNamedModel(graphUri)
                .listSubjectsWithProperty(RDF.type, ResourceFactory.createResource(typeUri))
                .toList()
                .stream()
                .map(subject -> fromJson(readObject(subject.getModel(), subject), type))
                .toList());
    }

    public <T> Optional<T> findFirst(String graphUri, String typeUri, Class<T> type, Predicate<T> predicate) {
        return list(graphUri, typeUri, type).stream().filter(predicate).findFirst();
    }

    public <T> boolean exists(String graphUri, String typeUri, Class<T> type, Predicate<T> predicate) {
        return findFirst(graphUri, typeUri, type, predicate).isPresent();
    }

    public boolean existsById(String graphUri, String typeUri, UUID id) {
        if (id == null) {
            return false;
        }
        return transactions.read(dataset -> dataset.getNamedModel(graphUri)
                .contains(ResourceFactory.createResource(resourceUri(typeUri, id)), RDF.type, ResourceFactory.createResource(typeUri)));
    }

    public void delete(String graphUri, String typeUri, UUID id) {
        if (id == null) {
            return;
        }
        transactions.writeVoid(dataset -> removeOwnedRecord(
                dataset.getNamedModel(graphUri),
                ResourceFactory.createResource(resourceUri(typeUri, id))));
    }

    public long count(String graphUri, String typeUri) {
        return transactions.read(dataset -> dataset.getNamedModel(graphUri)
                .listSubjectsWithProperty(RDF.type, ResourceFactory.createResource(typeUri))
                .toList()
                .size());
    }

    public static String resourceUri(String typeUri, UUID id) {
        return typeUri + ":" + id;
    }

    private void writeObjectFields(Model graph, Resource subject, JsonNode node, String baseUri) {
        if (!node.isObject()) {
            throw new IllegalArgumentException("Semantic record root must be a JSON object projection");
        }
        node.fields().forEachRemaining(entry -> {
            if (entry.getValue() == null || entry.getValue().isNull()) {
                return;
            }
            Property property = fieldProperty(entry.getKey());
            RDFNode value = writeNode(graph, baseUri + "/" + safeName(entry.getKey()), entry.getValue());
            subject.addProperty(property, value);
        });
    }

    private RDFNode writeNode(Model graph, String nodeUri, JsonNode node) {
        if (node.isObject()) {
            Resource resource = graph.createResource(nodeUri);
            resource.addProperty(RDF.type, OBJECT_TYPE);
            writeObjectFields(graph, resource, node, nodeUri);
            return resource;
        }
        if (node.isArray()) {
            Resource array = graph.createResource(nodeUri);
            array.addProperty(RDF.type, ARRAY_TYPE);
            for (int i = 0; i < node.size(); i++) {
                Resource item = graph.createResource(nodeUri + "/item/" + i);
                item.addLiteral(INDEX, i);
                item.addProperty(VALUE, writeNode(graph, item.getURI() + "/value", node.get(i)));
                array.addProperty(ITEM, item);
            }
            return array;
        }
        if (node.isBoolean()) {
            return ResourceFactory.createTypedLiteral(node.booleanValue());
        }
        if (node.isIntegralNumber()) {
            if (node.canConvertToLong()) {
                return ResourceFactory.createTypedLiteral(node.longValue());
            }
            return ResourceFactory.createTypedLiteral(node.bigIntegerValue());
        }
        if (node.isFloatingPointNumber() || node.isBigDecimal()) {
            return ResourceFactory.createTypedLiteral(node.decimalValue());
        }
        return ResourceFactory.createPlainLiteral(node.asText());
    }

    private ObjectNode readObject(Model graph, Resource subject) {
        ObjectNode object = objectMapper.createObjectNode();
        graph.listStatements(subject, null, (RDFNode) null).forEachRemaining(statement -> {
            String propertyUri = statement.getPredicate().getURI();
            if (!propertyUri.startsWith(FIELD_NS)) {
                return;
            }
            object.set(propertyUri.substring(FIELD_NS.length()), readNode(graph, statement.getObject()));
        });
        return object;
    }

    private JsonNode readNode(Model graph, RDFNode node) {
        if (node.isLiteral()) {
            return literalToJson(node.asLiteral());
        }
        Resource resource = node.asResource();
        if (graph.contains(resource, RDF.type, ARRAY_TYPE)) {
            ArrayNode array = objectMapper.createArrayNode();
            List<Resource> items = graph.listStatements(resource, ITEM, (RDFNode) null)
                    .toList()
                    .stream()
                    .map(Statement::getObject)
                    .filter(RDFNode::isResource)
                    .map(RDFNode::asResource)
                    .sorted(Comparator.comparingInt(this::itemIndex))
                    .toList();
            for (Resource item : items) {
                Statement value = item.getProperty(VALUE);
                if (value != null) {
                    array.add(readNode(graph, value.getObject()));
                }
            }
            return array;
        }
        return readObject(graph, resource);
    }

    private JsonNode literalToJson(Literal literal) {
        Object value = literal.getValue();
        if (value instanceof Boolean bool) {
            return objectMapper.getNodeFactory().booleanNode(bool);
        }
        if (value instanceof Integer integer) {
            return objectMapper.getNodeFactory().numberNode(integer);
        }
        if (value instanceof Long longValue) {
            return objectMapper.getNodeFactory().numberNode(longValue);
        }
        if (value instanceof BigInteger bigInteger) {
            return objectMapper.getNodeFactory().numberNode(bigInteger);
        }
        if (value instanceof Float floatValue) {
            return objectMapper.getNodeFactory().numberNode(floatValue);
        }
        if (value instanceof Double doubleValue) {
            return objectMapper.getNodeFactory().numberNode(doubleValue);
        }
        if (value instanceof BigDecimal decimal) {
            return objectMapper.getNodeFactory().numberNode(decimal);
        }
        return objectMapper.getNodeFactory().textNode(literal.getString());
    }

    private int itemIndex(Resource item) {
        Statement index = item.getProperty(INDEX);
        return index == null ? 0 : index.getInt();
    }

    private void removeOwnedRecord(Model graph, Resource subject) {
        Set<Resource> owned = new HashSet<>();
        collectOwnedResources(graph, subject, owned);
        owned.forEach(resource -> graph.removeAll(resource, null, null));
    }

    private void collectOwnedResources(Model graph, Resource resource, Set<Resource> owned) {
        if (!owned.add(resource)) {
            return;
        }
        graph.listStatements(resource, null, (RDFNode) null).forEachRemaining(statement -> {
            if (statement.getPredicate().getURI().startsWith(FIELD_NS)
                    || ITEM.equals(statement.getPredicate())
                    || VALUE.equals(statement.getPredicate())) {
                RDFNode object = statement.getObject();
                if (object.isResource()) {
                    collectOwnedResources(graph, object.asResource(), owned);
                }
            }
        });
    }

    private Property fieldProperty(String fieldName) {
        return ResourceFactory.createProperty(FIELD_NS + fieldName);
    }

    private String safeName(String fieldName) {
        return fieldName.replaceAll("[^A-Za-z0-9_.-]", "_");
    }

    private <T> T fromJson(JsonNode json, Class<T> type) {
        try {
            return objectMapper.treeToValue(json, type);
        } catch (JsonProcessingException exception) {
            throw new UncheckedIOException(new java.io.IOException(exception));
        }
    }
}
