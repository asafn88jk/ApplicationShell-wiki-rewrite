package com.leumitdb.ibmi.profile;

import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class IbmiConnectionProfileRepository {
    public static final String TYPE = SemanticRecordStore.NS + "IbmiConnectionProfile";

    private final SemanticRecordStore records;

    public IbmiConnectionProfileRepository(SemanticRecordStore records) {
        this.records = records;
    }

    public IbmiConnectionProfile save(IbmiConnectionProfile profile) {
        profile.touchForSave();
        return records.save(SemanticGraphs.CONNECTION_PROFILES, TYPE, profile.getId(), profile);
    }

    public List<IbmiConnectionProfile> findByOwnerUserIdOrderByNameAsc(UUID ownerUserId) {
        return records.list(SemanticGraphs.CONNECTION_PROFILES, TYPE, IbmiConnectionProfile.class).stream()
                .filter(profile -> ownerUserId != null && ownerUserId.equals(profile.getOwnerUserId()))
                .sorted(Comparator.comparing(IbmiConnectionProfile::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<IbmiConnectionProfile> findByIdAndOwnerUserId(UUID id, UUID ownerUserId) {
        return records.find(SemanticGraphs.CONNECTION_PROFILES, TYPE, id, IbmiConnectionProfile.class)
                .filter(profile -> ownerUserId != null && ownerUserId.equals(profile.getOwnerUserId()));
    }

    public boolean existsByOwnerUserIdAndName(UUID ownerUserId, String name) {
        String normalized = normalize(name);
        return records.exists(SemanticGraphs.CONNECTION_PROFILES, TYPE, IbmiConnectionProfile.class,
                profile -> ownerUserId != null
                        && ownerUserId.equals(profile.getOwnerUserId())
                        && normalize(profile.getName()).equals(normalized));
    }

    public void delete(IbmiConnectionProfile profile) {
        if (profile != null) {
            records.delete(SemanticGraphs.CONNECTION_PROFILES, TYPE, profile.getId());
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}
