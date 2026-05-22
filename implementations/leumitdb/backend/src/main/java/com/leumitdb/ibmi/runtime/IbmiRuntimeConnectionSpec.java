package com.leumitdb.ibmi.runtime;

import java.util.UUID;

public record IbmiRuntimeConnectionSpec(
        UUID ownerUserId,
        UUID connectionProfileId,
        String connectionProfileName,
        String host,
        int port,
        String defaultSchema,
        boolean tlsEnabled,
        String ibmiUsername,
        String ibmiPassword) {

    @Override
    public String toString() {
        return "IbmiRuntimeConnectionSpec[ownerUserId=%s, connectionProfileId=%s, connectionProfileName=%s, host=%s, port=%d, defaultSchema=%s, tlsEnabled=%s, ibmiUsername=%s, ibmiPassword=[REDACTED]]"
                .formatted(
                        ownerUserId,
                        connectionProfileId,
                        connectionProfileName,
                        host,
                        port,
                        defaultSchema,
                        tlsEnabled,
                        ibmiUsername);
    }
}
