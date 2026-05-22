package com.leumitdb.operations;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OperationLogEntry(String id, Instant timestamp, String message, String level) {}
