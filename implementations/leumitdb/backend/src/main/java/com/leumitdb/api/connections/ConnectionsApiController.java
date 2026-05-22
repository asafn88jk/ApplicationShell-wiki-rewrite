package com.leumitdb.api.connections;

import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionView;
import com.leumitdb.ibmi.runtime.RuntimeConnectionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leumitdb/connection-profiles")
public class ConnectionsApiController {

    private final RuntimeConnectionService runtimeConnections;

    public ConnectionsApiController(RuntimeConnectionService runtimeConnections) {
        this.runtimeConnections = runtimeConnections;
    }

    @GetMapping("/current-active")
    public ActiveRuntimeConnectionView currentActiveConnection() {
        return runtimeConnections.getActiveRuntimeConnection().activeRuntimeConnection();
    }
}
