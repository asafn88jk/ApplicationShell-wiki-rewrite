package com.leumitdb.vdb.compile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class CompiledVdbArtifactRepository {
    private static final String ARTIFACT_TYPE = SemanticRecordStore.NS + "CompiledVdbArtifact";
    private static final String PUBLISHED_TYPE = SemanticRecordStore.NS + "PublishedVdbArtifact";

    private final SemanticRecordStore records;
    private final ObjectMapper objectMapper;

    public CompiledVdbArtifactRepository(SemanticRecordStore records, ObjectMapper objectMapper) {
        this.records = records;
        this.objectMapper = objectMapper;
    }

    UUID save(CompiledVirtualDatabase model) {
        UUID artifactId = UUID.randomUUID();
        Instant now = Instant.now();
        CompiledVdbArtifactRow row = new CompiledVdbArtifactRow(
                artifactId,
                model.virtualDatabaseId(),
                model.virtualDatabaseVersion(),
                model.modelVersion(),
                model.globalMetadataRevisionId(),
                serialize(model),
                model.compiledByUserId(),
                model.compiledAt(),
                now);
        records.save(SemanticGraphs.VDB_SNAPSHOTS, ARTIFACT_TYPE, artifactId, row);
        return artifactId;
    }

    void publish(UUID virtualDatabaseId, UUID artifactId, UUID publishedByUserId) {
        records.save(SemanticGraphs.VDB_SNAPSHOTS, PUBLISHED_TYPE, virtualDatabaseId,
                new PublishedArtifactRow(virtualDatabaseId, artifactId, publishedByUserId, Instant.now()));
    }

    public Optional<UUID> findPublishedArtifactId(UUID virtualDatabaseId) {
        return records.find(SemanticGraphs.VDB_SNAPSHOTS, PUBLISHED_TYPE, virtualDatabaseId, PublishedArtifactRow.class)
                .map(PublishedArtifactRow::artifactId);
    }

    public Optional<CompiledVdbArtifactRow> findArtifact(UUID artifactId) {
        return records.find(SemanticGraphs.VDB_SNAPSHOTS, ARTIFACT_TYPE, artifactId, CompiledVdbArtifactRow.class);
    }

    private String serialize(CompiledVirtualDatabase model) {
        try {
            return objectMapper.writeValueAsString(model);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Compiled VDB artifact could not be serialized", exception);
        }
    }

    public record CompiledVdbArtifactRow(
            UUID id,
            UUID virtualDatabaseId,
            long virtualDatabaseVersion,
            String modelVersion,
            String globalMetadataRevisionId,
            String artifactJson,
            UUID compiledByUserId,
            Instant compiledAt,
            Instant createdAt) {}

    public record PublishedArtifactRow(UUID virtualDatabaseId, UUID artifactId, UUID publishedByUserId, Instant publishedAt) {}
}
