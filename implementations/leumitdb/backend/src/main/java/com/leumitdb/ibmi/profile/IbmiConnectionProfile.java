package com.leumitdb.ibmi.profile;

import java.time.Instant;
import java.util.UUID;

public class IbmiConnectionProfile {

    public static final int NON_TLS_PORT = 8471;
    public static final int TLS_PORT = 9471;

    private UUID id;
    private UUID ownerUserId;
    private String name;
    private String host;
    private String defaultSchema;
    private boolean tlsEnabled;
    private String ibmiUsername;
    private String ibmiPasswordEncrypted;
    private Instant createdAt;
    private Instant updatedAt;

    public IbmiConnectionProfile() {}

    public IbmiConnectionProfile(
            UUID id,
            UUID ownerUserId,
            String name,
            String host,
            String defaultSchema,
            boolean tlsEnabled,
            String ibmiUsername,
            String ibmiPasswordEncrypted) {
        this.id = id;
        this.ownerUserId = ownerUserId;
        this.name = name;
        this.host = host;
        this.defaultSchema = defaultSchema;
        this.tlsEnabled = tlsEnabled;
        this.ibmiUsername = ibmiUsername;
        this.ibmiPasswordEncrypted = ibmiPasswordEncrypted;
    }

    void touchForSave() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    public int derivedPort() { return tlsEnabled ? TLS_PORT : NON_TLS_PORT; }
    public UUID getId() { return id; }
    public UUID getOwnerUserId() { return ownerUserId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getDefaultSchema() { return defaultSchema; }
    public void setDefaultSchema(String defaultSchema) { this.defaultSchema = defaultSchema; }
    public boolean isTlsEnabled() { return tlsEnabled; }
    public void setTlsEnabled(boolean tlsEnabled) { this.tlsEnabled = tlsEnabled; }
    public String getIbmiUsername() { return ibmiUsername; }
    public void setIbmiUsername(String ibmiUsername) { this.ibmiUsername = ibmiUsername; }
    public String getIbmiPasswordEncrypted() { return ibmiPasswordEncrypted; }
    public void setIbmiPasswordEncrypted(String ibmiPasswordEncrypted) { this.ibmiPasswordEncrypted = ibmiPasswordEncrypted; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
