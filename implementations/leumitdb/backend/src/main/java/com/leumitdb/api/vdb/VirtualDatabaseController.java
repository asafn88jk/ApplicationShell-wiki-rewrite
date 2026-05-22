package com.leumitdb.api.vdb;

import com.leumitdb.vdb.VirtualDatabaseService;
import com.leumitdb.vdb.VirtualDatabaseSnapshot;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leumitdb/vdb")
public class VirtualDatabaseController {

    private final VirtualDatabaseService service;

    public VirtualDatabaseController(VirtualDatabaseService service) {
        this.service = service;
    }

    @GetMapping("/databases")
    public List<VirtualDatabaseSnapshot> listDatabases() {
        return service.listDatabases();
    }

    @GetMapping("/databases/{databaseId}")
    public VirtualDatabaseSnapshot getDatabase(@PathVariable UUID databaseId) {
        return service.getDatabase(databaseId);
    }
}
