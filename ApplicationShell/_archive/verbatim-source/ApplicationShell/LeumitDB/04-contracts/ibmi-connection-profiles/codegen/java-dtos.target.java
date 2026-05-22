// Target DTO shape for backend/src/main/java/com/leumitdb/connections/dto/*.java
// Generated from schemas in this contract pack.
package com.leumitdb.connections.dto;

import java.util.UUID;

record CreateConnectionProfileRequest(
    String name,
    String host,
    String defaultSchema,
    boolean tlsEnabled,
    String ibmiUsername,
    String ibmiPassword
) {}

record UpdateConnectionProfileRequest(
    String host,
    String defaultSchema,
    Boolean tlsEnabled,
    String ibmiUsername,
    String ibmiPassword
) {}

record ConnectionProfileView(
    UUID id,
    UUID ownerUserId,
    String ownerUsername,
    String name,
    String host,
    String defaultSchema,
    boolean tlsEnabled,
    String ibmiUsername,
    boolean passwordSet,
    boolean activeRuntimeConnection
) {}

record ConnectProfileRequest() {}

record ActiveRuntimeConnectionView(
    UUID userId,
    String username,
    UUID connectionProfileId,
    String connectionProfileName
) {}
