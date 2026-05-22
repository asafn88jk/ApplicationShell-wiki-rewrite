package com.leumitdb.access;

import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class LeumitUserRepository {
    public static final String TYPE = SemanticRecordStore.NS + "LeumitUser";

    private final SemanticRecordStore records;

    public LeumitUserRepository(SemanticRecordStore records) {
        this.records = records;
    }

    public LeumitUser save(LeumitUser user) {
        user.touchForSave();
        return records.save(SemanticGraphs.USERS, TYPE, user.getId(), user);
    }

    public List<LeumitUser> findAll() {
        return records.list(SemanticGraphs.USERS, TYPE, LeumitUser.class);
    }

    public Optional<LeumitUser> findById(UUID userId) {
        return records.find(SemanticGraphs.USERS, TYPE, userId, LeumitUser.class);
    }

    public Optional<LeumitUser> findByUsernameIgnoreCase(String username) {
        String normalized = normalize(username);
        return records.findFirst(SemanticGraphs.USERS, TYPE, LeumitUser.class,
                user -> normalize(user.getUsername()).equals(normalized));
    }

    public boolean existsByUsernameIgnoreCase(String username) {
        return findByUsernameIgnoreCase(username).isPresent();
    }

    public boolean existsById(UUID userId) {
        return records.existsById(SemanticGraphs.USERS, TYPE, userId);
    }

    public void deleteById(UUID userId) {
        records.delete(SemanticGraphs.USERS, TYPE, userId);
    }

    public long count() {
        return records.count(SemanticGraphs.USERS, TYPE);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}
