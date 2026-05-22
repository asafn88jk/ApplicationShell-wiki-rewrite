package com.leumitdb.access;

import java.time.Instant;
import java.util.UUID;

public class LeumitUser {

    private UUID id;
    private String username;
    private String passwordHash;
    private boolean enabled;
    private boolean admin;
    private String displayName;
    private Instant createdAt;
    private Instant updatedAt;

    public LeumitUser() {}

    public LeumitUser(UUID id, String username, String passwordHash, boolean enabled, boolean admin) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.enabled = enabled;
        this.admin = admin;
    }

    void touchForSave() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
