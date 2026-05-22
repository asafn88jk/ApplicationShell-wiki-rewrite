package com.leumitdb.operations;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leumitdb/operations")
public class OperationController {

    private final OperationService operationService;

    public OperationController(OperationService operationService) {
        this.operationService = operationService;
    }

    @GetMapping("/{operationId}")
    public OperationState get(@PathVariable String operationId) {
        return operationService.get(operationId);
    }

    @GetMapping("/{operationId}/events")
    public List<OperationEvent> events(@PathVariable String operationId) {
        return operationService.events(operationId);
    }
}
