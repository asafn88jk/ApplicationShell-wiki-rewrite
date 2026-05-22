package com.leumitdb.ibmi.runtime;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leumitdb/runtime")
public class RuntimeConnectionController {

    private final RuntimeConnectionService runtimeConnections;

    public RuntimeConnectionController(RuntimeConnectionService runtimeConnections) {
        this.runtimeConnections = runtimeConnections;
    }

    @GetMapping("/active-runtime-connection")
    public RuntimeConnectionResponse getActiveRuntimeConnection() {
        return runtimeConnections.getActiveRuntimeConnection();
    }
}
