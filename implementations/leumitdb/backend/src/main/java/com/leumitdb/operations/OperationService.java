package com.leumitdb.operations;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class OperationService {

    private static final String RUNNING = "running";
    private static final String SUCCEEDED = "succeeded";
    private static final String FAILED = "failed";
    private static final String DEFAULT_CLOSE_POLICY = "blocked-while-running";
    private static final List<String> DEFAULT_ALLOWED_ELEMENTS =
            List.of("description", "progress", "output-log", "error-message", "actions");
    private static final Pattern SECRET_ASSIGNMENT = Pattern.compile(
            "(?i)(password|pwd|secret|token|api[_-]?key)\\s*[:=]\\s*[^\\s,;]+");

    private final ConcurrentMap<String, OperationRecord> operations = new ConcurrentHashMap<>();
    private final Clock clock;

    public OperationService() {
        this(Clock.systemUTC());
    }

    OperationService(Clock clock) {
        this.clock = clock;
    }

    public OperationState start(StartOperationRequest request) {
        String operationId = UUID.randomUUID().toString();
        OperationRecord record = new OperationRecord(
                operationId,
                sanitize(request.commandId()),
                sanitize(request.activityId()),
                sanitize(request.title()),
                sanitize(request.description()),
                sanitize(request.progress()));
        synchronized (record) {
            OperationState state = record.snapshot();
            record.append(new OperationEvent(
                    record.nextSequence(),
                    "operation.started",
                    operationId,
                    state,
                    null,
                    null,
                    null,
                    null,
                    null));
        }
        operations.put(operationId, record);
        return record.snapshot();
    }

    public OperationState get(String operationId) {
        return requireOperation(operationId).snapshot();
    }

    public List<OperationEvent> events(String operationId) {
        OperationRecord record = requireOperation(operationId);
        synchronized (record) {
            return List.copyOf(record.events);
        }
    }

    public OperationEvent progress(String operationId, OperationProgress progress) {
        OperationRecord record = requireRunningOperation(operationId);
        synchronized (record) {
            OperationEvent event = new OperationEvent(
                    record.nextSequence(),
                    "operation.progress",
                    operationId,
                    null,
                    sanitize(progress),
                    null,
                    null,
                    null,
                    null);
            record.progress = event.progress();
            record.append(event);
            return event;
        }
    }

    public OperationEvent log(String operationId, OperationLogRequest request) {
        OperationRecord record = requireRunningOperation(operationId);
        synchronized (record) {
            String level = request.level() == null ? "info" : request.level();
            OperationLogEntry entry = new OperationLogEntry(
                    "log-" + record.nextLogId(),
                    Instant.now(clock),
                    sanitize(request.message()),
                    level);
            record.logs.add(entry);
            OperationEvent event = new OperationEvent(
                    record.nextSequence(),
                    "operation.log",
                    operationId,
                    null,
                    null,
                    entry,
                    null,
                    null,
                    null);
            record.append(event);
            return event;
        }
    }

    public OperationEvent succeeded(String operationId, CompleteOperationRequest request) {
        OperationRecord record = requireRunningOperation(operationId);
        synchronized (record) {
            Map<String, Object> result = resultFrom(request);
            record.status = SUCCEEDED;
            record.running = false;
            record.result = result;
            OperationEvent event = new OperationEvent(
                    record.nextSequence(),
                    "operation.succeeded",
                    operationId,
                    null,
                    null,
                    null,
                    result,
                    null,
                    sanitize(request.finalLog()));
            record.append(event);
            return event;
        }
    }

    public OperationEvent failed(String operationId, FailOperationRequest request) {
        OperationRecord record = requireRunningOperation(operationId);
        synchronized (record) {
            String errorMessage = sanitize(request.errorMessage());
            record.status = FAILED;
            record.running = false;
            record.errorMessage = errorMessage;
            OperationEvent event = new OperationEvent(
                    record.nextSequence(),
                    "operation.failed",
                    operationId,
                    null,
                    null,
                    null,
                    null,
                    errorMessage,
                    sanitize(request.finalLog()));
            record.append(event);
            return event;
        }
    }

    private OperationRecord requireRunningOperation(String operationId) {
        OperationRecord record = requireOperation(operationId);
        synchronized (record) {
            if (!record.running) {
                throw new OperationApiException(
                        HttpStatus.CONFLICT, "OPERATION_ALREADY_COMPLETED", "Operation already completed");
            }
            return record;
        }
    }

    private OperationRecord requireOperation(String operationId) {
        OperationRecord record = operations.get(operationId);
        if (record == null) {
            throw new OperationApiException(HttpStatus.NOT_FOUND, "OPERATION_NOT_FOUND", "Operation not found");
        }
        return record;
    }

    private Map<String, Object> resultFrom(CompleteOperationRequest request) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", sanitize(request.status()));
        putIfPresent(result, "message", sanitize(request.message()));
        putIfPresent(result, "changed", request.changed());
        putIfPresent(result, "focus", request.focus());
        putIfPresent(result, "panel", request.panel());
        putIfPresent(result, "toast", sanitize(request.toast()));
        putIfPresent(result, "operationOverlay", request.operationOverlay());
        return Map.copyOf(result);
    }

    private static void putIfPresent(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }

    private static OperationProgress sanitize(OperationProgress progress) {
        if (progress == null) {
            return null;
        }
        return new OperationProgress(progress.value(), progress.max(), sanitize(progress.label()));
    }

    private static String sanitize(String value) {
        if (value == null) {
            return null;
        }
        return SECRET_ASSIGNMENT.matcher(value).replaceAll("$1=<redacted>");
    }

    private static final class OperationRecord {
        private final String operationId;
        private final String commandId;
        private final String activityId;
        private final String title;
        private final String description;
        private final List<OperationLogEntry> logs = new ArrayList<>();
        private final List<OperationEvent> events = new ArrayList<>();
        private long sequence;
        private long logId;
        private String status = RUNNING;
        private boolean running = true;
        private OperationProgress progress;
        private String errorMessage;
        private Map<String, Object> result;

        private OperationRecord(
                String operationId,
                String commandId,
                String activityId,
                String title,
                String description,
                OperationProgress progress) {
            this.operationId = operationId;
            this.commandId = commandId;
            this.activityId = activityId;
            this.title = title;
            this.description = description;
            this.progress = progress;
        }

        private long nextSequence() {
            return ++sequence;
        }

        private long nextLogId() {
            return ++logId;
        }

        private void append(OperationEvent event) {
            events.add(event);
        }

        private synchronized OperationState snapshot() {
            return new OperationState(
                    operationId,
                    commandId,
                    activityId,
                    title,
                    description,
                    status,
                    running,
                    DEFAULT_CLOSE_POLICY,
                    progress,
                    List.copyOf(logs),
                    errorMessage,
                    result,
                    DEFAULT_ALLOWED_ELEMENTS,
                    List.of());
        }
    }
}
