package com.leumitdb.api.connections;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.leumitdb.ibmi.runtime.ConnectionCheckResult;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConnectConnectionProfileResponse(
        ApiActiveRuntimeConnectionView activeRuntimeConnection,
        ConnectionCheckResult operation) {}
