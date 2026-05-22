package com.leumitdb.commands;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.access.UserApiException;
import com.leumitdb.catalog.MetadataCatalogException;
import com.leumitdb.ibmi.profile.IbmiProfileException;
import com.leumitdb.ibmi.runtime.IbmiRuntimeConnectionException;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class LeumitDbCommandDispatcher {

    private static final Set<String> ENVELOPE_FIELDS = Set.of(
            "commandId",
            "source",
            "primarySelection",
            "secondarySelection",
            "payload",
            "kind",
            "requestId");

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final CommandContractRegistry registry;
    private final SemanticCommandValidationService semanticValidation;
    private final DatasetTransactionTemplate transactions;
    private final Map<String, LeumitDbCommandHandler<?>> handlers;

    public LeumitDbCommandDispatcher(
            ObjectMapper objectMapper,
            Validator validator,
            CommandContractRegistry registry,
            SemanticCommandValidationService semanticValidation,
            DatasetTransactionTemplate transactions,
            List<LeumitDbCommandHandler<?>> handlers) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.registry = registry;
        this.semanticValidation = semanticValidation;
        this.transactions = transactions;
        this.handlers = indexHandlers(handlers);
    }

    public CommandDispatchResult dispatch(LeumitUser user, JsonNode envelopeNode) {
        return dispatch(user, envelopeNode, null, null);
    }

    public CommandDispatchResult dispatch(
            LeumitUser user,
            JsonNode envelopeNode,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        LeumitDbCommandRequestEnvelope request = decodeEnvelope(envelopeNode);
        List<ValidationIssue> envelopeIssues = validateEnvelope(envelopeNode, request);
        if (!envelopeIssues.isEmpty()) {
            return rejected(HttpStatus.BAD_REQUEST, envelopeIssues);
        }

        if (!registry.contains(request.commandId())) {
            return rejected(
                    HttpStatus.BAD_REQUEST,
                    List.of(ValidationIssue.commandRuntime(
                            "leumitdb.command.unknownCommand",
                            "Unknown command id: " + request.commandId())));
        }

        LeumitDbCommandHandler<?> handler = handlers.get(request.commandId());
        if (handler == null) {
            return rejected(
                    HttpStatus.OK,
                    List.of(ValidationIssue.commandRuntime(
                            "leumitdb.command.handlerUnavailable",
                            "Command handler is not registered yet: " + request.commandId())));
        }

        return dispatchToHandler(new LeumitDbCommandContext(user, servletRequest, servletResponse), request, handler);
    }

    private LeumitDbCommandRequestEnvelope decodeEnvelope(JsonNode envelopeNode) {
        if (envelopeNode == null || envelopeNode.isNull() || !envelopeNode.isObject()) {
            return new LeumitDbCommandRequestEnvelope(null, null, null, null, null, null, null);
        }
        try {
            return objectMapper.treeToValue(envelopeNode, LeumitDbCommandRequestEnvelope.class);
        } catch (JsonProcessingException exception) {
            return new LeumitDbCommandRequestEnvelope(null, null, null, null, null, null, null);
        }
    }

    private List<ValidationIssue> validateEnvelope(JsonNode envelopeNode, LeumitDbCommandRequestEnvelope request) {
        List<ValidationIssue> issues = new ArrayList<>();
        if (envelopeNode == null || envelopeNode.isNull() || !envelopeNode.isObject()) {
            issues.add(ValidationIssue.invalidPayload("Command request body must be a JSON object", null));
            return issues;
        }

        Set<String> unknownFields = new HashSet<>();
        envelopeNode.fieldNames().forEachRemaining(field -> {
            if (!ENVELOPE_FIELDS.contains(field)) {
                unknownFields.add(field);
            }
        });
        if (!unknownFields.isEmpty()) {
            issues.add(ValidationIssue.invalidPayload(
                    "Command request contains unsupported fields: " + String.join(", ", unknownFields),
                    Map.of("field", String.join(",", unknownFields))));
        }

        if (isBlank(request.commandId())) {
            issues.add(ValidationIssue.invalidPayload("commandId is required", Map.of("field", "commandId")));
        }
        if (isBlank(request.source())) {
            issues.add(ValidationIssue.invalidPayload("source is required", Map.of("field", "source")));
        }
        if (request.primarySelection() != null) {
            validateSelectionRef(request.primarySelection(), issues);
        }
        return issues;
    }

    private void validateSelectionRef(SelectionRef selection, List<ValidationIssue> issues) {
        if (isBlank(selection.activityId())) {
            issues.add(ValidationIssue.invalidPayload(
                    "primarySelection.activityId is required",
                    Map.of("field", "primarySelection.activityId")));
        }
        if (isBlank(selection.nodeKind())) {
            issues.add(ValidationIssue.invalidPayload(
                    "primarySelection.nodeKind is required",
                    Map.of("field", "primarySelection.nodeKind")));
        }
        if (isBlank(selection.nodeId())) {
            issues.add(ValidationIssue.invalidPayload(
                    "primarySelection.nodeId is required",
                    Map.of("field", "primarySelection.nodeId")));
        }
    }

    private <P> CommandDispatchResult dispatchToHandler(
            LeumitDbCommandContext context,
            LeumitDbCommandRequestEnvelope request,
            LeumitDbCommandHandler<P> handler) {
        P payload;
        try {
            payload = decodePayload(request.payload(), handler.payloadType());
        } catch (JsonProcessingException | IllegalArgumentException exception) {
            return rejected(
                    HttpStatus.BAD_REQUEST,
                    List.of(ValidationIssue.invalidPayload(
                            "Payload does not match command shape",
                            Map.of("field", "payload"))));
        }

        List<ValidationIssue> payloadIssues = validatePayload(payload);
        if (!payloadIssues.isEmpty()) {
            return rejected(HttpStatus.BAD_REQUEST, payloadIssues);
        }

        try {
            LeumitDbCommandResultEnvelope result = handleWithSemanticCandidateValidation(context, request, handler, payload);
            return new CommandDispatchResult(HttpStatus.OK, result);
        } catch (SemanticValidationRejection exception) {
            return rejected(HttpStatus.BAD_REQUEST, exception.issues());
        } catch (UserApiException exception) {
            return rejected(
                    exception.status(),
                    List.of(ValidationIssue.commandRuntime(exception.errorCode().name(), exception.getMessage())));
        } catch (IbmiProfileException exception) {
            return rejected(
                    exception.status(),
                    List.of(ValidationIssue.commandRuntime(
                            exception.errorCode().name(),
                            exception.getMessage(),
                            exception.target())));
        } catch (IbmiRuntimeConnectionException exception) {
            return rejected(
                    exception.status(),
                    List.of(ValidationIssue.commandRuntime(exception.errorCode().name(), exception.getMessage())));
        } catch (MetadataCatalogException exception) {
            return rejected(
                    exception.status(),
                    List.of(ValidationIssue.commandRuntime(exception.errorCode(), exception.getMessage())));
        } catch (ResponseStatusException exception) {
            String reason = exception.getReason() == null ? "Command request failed" : exception.getReason();
            return rejected(
                    HttpStatus.valueOf(exception.getStatusCode().value()),
                    List.of(ValidationIssue.commandRuntime("leumitdb.command.requestFailed", reason)));
        } catch (RuntimeException exception) {
            return rejected(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    List.of(ValidationIssue.commandRuntime(
                            "leumitdb.command.unexpectedFailure",
                            "Command failed unexpectedly")));
        }
    }

    private <P> LeumitDbCommandResultEnvelope handleWithSemanticCandidateValidation(
            LeumitDbCommandContext context,
            LeumitDbCommandRequestEnvelope request,
            LeumitDbCommandHandler<P> handler,
            P payload) {
        if (!(handler instanceof SemanticApplyCommandHandler<?> semanticHandler)) {
            return handler.handle(context, request, payload);
        }
        SemanticValidationPlan plan = semanticHandler.semanticValidationPlan();
        if (plan == null || !plan.required()) {
            return handler.handle(context, request, payload);
        }
        return transactions.writeWithIsolatedNamedGraph(plan.candidateGraph(), isolated -> {
            LeumitDbCommandResultEnvelope result = handler.handle(context, request, payload);
            SemanticValidationPlan candidatePlan = plan.withCandidateGraph(isolated.candidateGraphUri());
            List<ValidationIssue> semanticIssues = semanticValidation.validate(isolated.dataset(), candidatePlan);
            if (!semanticIssues.isEmpty()) {
                throw new SemanticValidationRejection(semanticIssues);
            }
            return result;
        });
    }

    private <P> P decodePayload(JsonNode payloadNode, Class<P> payloadType) throws JsonProcessingException {
        if (payloadType == Void.class) {
            return null;
        }
        if (payloadType == JsonNode.class) {
            return payloadType.cast(payloadNode == null ? objectMapper.createObjectNode() : payloadNode);
        }
        JsonNode effectivePayload = payloadNode == null || payloadNode.isNull()
                ? objectMapper.createObjectNode()
                : payloadNode;
        return objectMapper.treeToValue(effectivePayload, payloadType);
    }

    private List<ValidationIssue> validatePayload(Object payload) {
        if (payload == null) {
            return List.of();
        }
        Set<ConstraintViolation<Object>> violations = validator.validate(payload);
        if (violations.isEmpty()) {
            return List.of();
        }
        List<ValidationIssue> issues = new ArrayList<>();
        for (ConstraintViolation<Object> violation : violations) {
            Map<String, Object> target = new HashMap<>();
            target.put("field", "payload." + violation.getPropertyPath());
            issues.add(ValidationIssue.invalidPayload(violation.getMessage(), target));
        }
        return issues;
    }

    private static Map<String, LeumitDbCommandHandler<?>> indexHandlers(List<LeumitDbCommandHandler<?>> handlers) {
        Map<String, LeumitDbCommandHandler<?>> indexed = new HashMap<>();
        for (LeumitDbCommandHandler<?> handler : handlers) {
            LeumitDbCommandHandler<?> existing = indexed.putIfAbsent(handler.commandId(), handler);
            if (existing != null) {
                throw new IllegalStateException("Duplicate command handler for " + handler.commandId());
            }
        }
        return Map.copyOf(indexed);
    }

    private static CommandDispatchResult rejected(HttpStatus status, List<ValidationIssue> issues) {
        return new CommandDispatchResult(status, CommandResultFactory.rejected(issues));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static final class SemanticValidationRejection extends RuntimeException {
        private final List<ValidationIssue> issues;

        private SemanticValidationRejection(List<ValidationIssue> issues) {
            super("Semantic candidate validation failed");
            this.issues = List.copyOf(issues);
        }

        private List<ValidationIssue> issues() {
            return issues;
        }
    }
}
