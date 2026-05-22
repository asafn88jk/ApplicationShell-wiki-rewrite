package com.leumitdb.api.connections;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.access.dto.ErrorResponse;
import com.leumitdb.ibmi.profile.ConnectionProfileController;
import com.leumitdb.ibmi.profile.dto.CreateConnectionProfileRequest;
import com.leumitdb.ibmi.profile.dto.UpdateConnectionProfileRequest;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

@ControllerAdvice(assignableTypes = ConnectionProfileController.class)
class ConnectionProfileContractRequestBodyAdvice extends RequestBodyAdviceAdapter {

    private static final Set<String> CREATE_FIELDS = Set.of(
            "name",
            "host",
            "defaultSchema",
            "tlsEnabled",
            "ibmiUsername",
            "ibmiPassword");
    private static final Set<String> UPDATE_FIELDS = Set.of(
            "name",
            "host",
            "defaultSchema",
            "tlsEnabled",
            "ibmiUsername",
            "ibmiPassword");

    private final ObjectMapper objectMapper;

    ConnectionProfileContractRequestBodyAdvice(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(
            MethodParameter methodParameter,
            Type targetType,
            Class<? extends HttpMessageConverter<?>> converterType) {
        Class<?> parameterType = methodParameter.getParameterType();
        return parameterType == CreateConnectionProfileRequest.class
                || parameterType == UpdateConnectionProfileRequest.class;
    }

    @Override
    public HttpInputMessage beforeBodyRead(
            HttpInputMessage inputMessage,
            MethodParameter parameter,
            Type targetType,
            Class<? extends HttpMessageConverter<?>> converterType)
            throws IOException {
        byte[] body = inputMessage.getBody().readAllBytes();
        validate(parameter.getParameterType(), body);
        return new CachedBodyHttpInputMessage(inputMessage.getHeaders(), body);
    }

    private void validate(Class<?> requestType, byte[] body) throws IOException {
        JsonNode root = objectMapper.readTree(body);
        List<ErrorResponse.FieldError> errors = new ArrayList<>();
        if (root == null || !root.isObject()) {
            errors.add(new ErrorResponse.FieldError("$", "Request body must be a JSON object"));
            throw new ConnectionsApiValidationException(errors);
        }
        if (requestType == CreateConnectionProfileRequest.class) {
            validateCreate(root, errors);
        } else if (requestType == UpdateConnectionProfileRequest.class) {
            validateUpdate(root, errors);
        }
        if (!errors.isEmpty()) {
            throw new ConnectionsApiValidationException(errors);
        }
    }

    private static void validateCreate(JsonNode root, List<ErrorResponse.FieldError> errors) {
        validateNoAdditionalProperties(root, CREATE_FIELDS, errors);
        for (String field : CREATE_FIELDS) {
            if (!"defaultSchema".equals(field) && !root.has(field)) {
                errors.add(new ErrorResponse.FieldError(field, "Field is required"));
            }
        }
        validateText(root, "name", errors);
        validateText(root, "host", errors);
        validateOptionalText(root, "defaultSchema", errors);
        validateBoolean(root, "tlsEnabled", errors);
        validateText(root, "ibmiUsername", errors);
        validateText(root, "ibmiPassword", errors);
    }

    private static void validateUpdate(JsonNode root, List<ErrorResponse.FieldError> errors) {
        validateNoAdditionalProperties(root, UPDATE_FIELDS, errors);
        if (!root.fieldNames().hasNext()) {
            errors.add(new ErrorResponse.FieldError("$", "At least one profile field is required"));
            return;
        }
        validateText(root, "name", errors);
        validateText(root, "host", errors);
        validateOptionalText(root, "defaultSchema", errors);
        validateBoolean(root, "tlsEnabled", errors);
        validateText(root, "ibmiUsername", errors);
        validateText(root, "ibmiPassword", errors);
    }

    private static void validateNoAdditionalProperties(
            JsonNode root,
            Set<String> allowedFields,
            List<ErrorResponse.FieldError> errors) {
        root.fieldNames().forEachRemaining(field -> {
            if (!allowedFields.contains(field)) {
                errors.add(new ErrorResponse.FieldError(field, "Field is not allowed"));
            }
        });
    }

    private static void validateText(JsonNode root, String field, List<ErrorResponse.FieldError> errors) {
        if (!root.has(field)) {
            return;
        }
        JsonNode value = root.get(field);
        if (!value.isTextual() || value.asText().trim().isBlank()) {
            errors.add(new ErrorResponse.FieldError(field, "Field must be a non-empty string"));
        }
    }

    private static void validateOptionalText(JsonNode root, String field, List<ErrorResponse.FieldError> errors) {
        if (!root.has(field) || root.get(field).isNull()) {
            return;
        }
        if (!root.get(field).isTextual()) {
            errors.add(new ErrorResponse.FieldError(field, "Field must be a string when supplied"));
        }
    }

    private static void validateBoolean(JsonNode root, String field, List<ErrorResponse.FieldError> errors) {
        if (!root.has(field)) {
            return;
        }
        if (!root.get(field).isBoolean()) {
            errors.add(new ErrorResponse.FieldError(field, "Field must be a boolean"));
        }
    }

    private record CachedBodyHttpInputMessage(HttpHeaders headers, byte[] body) implements HttpInputMessage {

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }

        @Override
        public InputStream getBody() {
            return new ByteArrayInputStream(body);
        }
    }
}
