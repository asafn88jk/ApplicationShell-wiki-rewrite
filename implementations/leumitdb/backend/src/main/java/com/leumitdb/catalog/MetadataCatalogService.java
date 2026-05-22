package com.leumitdb.catalog;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionState;
import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionStore;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MetadataCatalogService {

    private static final String BLOCKED_STATUS = "BLOCKED";
    private static final String IMPORTED_STATUS = "IMPORTED";
    private static final String MISSING_ACTIVE_RUNTIME_CONNECTION = "MISSING_ACTIVE_RUNTIME_CONNECTION";

    private final MetadataCatalogRepository repository;
    private final CurrentUserResolver currentUserResolver;
    private final ActiveRuntimeConnectionStore activeRuntimeConnections;
    private final MetadataImportSource importSource;

    public MetadataCatalogService(
            MetadataCatalogRepository repository,
            CurrentUserResolver currentUserResolver,
            ActiveRuntimeConnectionStore activeRuntimeConnections,
            MetadataImportSource importSource) {
        this.repository = repository;
        this.currentUserResolver = currentUserResolver;
        this.activeRuntimeConnections = activeRuntimeConnections;
        this.importSource = importSource;
    }
    public List<MetadataSetRow> listSets() {
        currentUserResolver.requireCurrentUser();
        return repository.listSets();
    }
    public MetadataSetRow createSet(String name, String displayName, String description) {
        if (name == null && displayName == null && description == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Metadata set request is required");
        }
        currentUserResolver.requireCurrentUser();
        String normalizedName = normalizeLogicalName(name);
        String normalizedDisplayName = normalizeRequired(
                displayName == null || displayName.isBlank() ? normalizedName : displayName,
                "Display name is required");
        return repository.createNamedSet(normalizedName, normalizedDisplayName, blankToNull(description));
    }
    public MetadataSetSnapshot getSet(UUID setId) {
        currentUserResolver.requireCurrentUser();
        MetadataSetRow set = requireSet(setId);
        return snapshot(set);
    }
    public MetadataSetSnapshot replaceInputs(UUID setId, List<MetadataSetInputDraft> drafts) {
        currentUserResolver.requireCurrentUser();
        MetadataSetRow set = requireNamedSet(setId);
        List<MetadataSetInputDraft> normalized = drafts == null ? List.of() : drafts.stream()
                .map(draft -> new MetadataSetInputDraft(
                        MetadataCatalogRepository.normalizeSqlIdentifier(draft.sqlSchema(), "SQL schema is required"),
                        MetadataCatalogRepository.normalizeSqlIdentifier(draft.sqlName(), "SQL name is required"),
                        draft.includeRelatedAccessPaths(),
                        draft.includeRelatedDerivedRelations()))
                .toList();
        repository.replaceInputs(set.id(), normalized);
        return snapshot(set);
    }
    public MetadataCatalogImportResult importSet(UUID setId) {
        LeumitUser user = currentUserResolver.requireCurrentUser();
        MetadataSetRow set = requireNamedSet(setId);
        ActiveRuntimeConnectionState activeRuntime = activeRuntimeConnections.get(user.getId()).orElse(null);
        if (activeRuntime == null) {
            return new MetadataCatalogImportResult(
                    set.id(),
                    BLOCKED_STATUS,
                    0,
                    MISSING_ACTIVE_RUNTIME_CONNECTION,
                    "Import requires an active runtime connection",
                    null);
        }

        MetadataSetRow global = repository.ensureGlobalSet();
        long generation = repository.nextImportGeneration();
        int imported = 0;
        for (MetadataSetInputRow input : repository.listInputs(set.id())) {
            DiscoveredRelation discovered = importSource.discoverRelation(activeRuntime, input);
            UUID relationId = repository.upsertRelation(discovered, generation);
            repository.ensureRelationMembership(global.id(), relationId, input.id());
            repository.ensureRelationMembership(set.id(), relationId, input.id());
            repository.markInputImported(input.id(), relationId);
            imported++;
        }

        return new MetadataCatalogImportResult(
                set.id(),
                IMPORTED_STATUS,
                imported,
                null,
                "Imported metadata set inputs",
                activeRuntime.connectionProfileName());
    }

    private MetadataSetSnapshot snapshot(MetadataSetRow set) {
        return new MetadataSetSnapshot(set, repository.listInputs(set.id()), repository.listMembers(set.id()));
    }

    private MetadataSetRow requireSet(UUID setId) {
        return repository.findById(setId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Metadata set not found"));
    }

    private MetadataSetRow requireNamedSet(UUID setId) {
        MetadataSetRow set = requireSet(setId);
        if (set.setKind() != MetadataSetKind.NAMED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Operation requires a named metadata set");
        }
        return set;
    }

    private static String normalizeLogicalName(String value) {
        String normalized = normalizeRequired(value, "Metadata set name is required").trim();
        if (normalized.equalsIgnoreCase("GLOBAL")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "GLOBAL is reserved for the singleton metadata set");
        }
        return normalized;
    }

    private static String normalizeRequired(String value, String message) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return normalized;
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record MetadataSetSnapshot(
            MetadataSetRow set,
            List<MetadataSetInputRow> inputs,
            List<MetadataSetMemberRow> members) {}
}
