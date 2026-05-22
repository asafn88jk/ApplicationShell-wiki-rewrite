package com.leumitdb.ibmi.runtime;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RuntimeConnectionResponse(ActiveRuntimeConnectionView activeRuntimeConnection, ConnectionCheckResult operation) {
    public RuntimeConnectionResponse(ActiveRuntimeConnectionView activeRuntimeConnection) {
        this(activeRuntimeConnection, null);
    }
}
