package com.leumitdb.api.connections;

import com.leumitdb.access.dto.ErrorResponse;
import java.util.List;

class ConnectionsApiValidationException extends RuntimeException {

    private final List<ErrorResponse.FieldError> fieldErrors;

    ConnectionsApiValidationException(List<ErrorResponse.FieldError> fieldErrors) {
        super("Invalid request");
        this.fieldErrors = List.copyOf(fieldErrors);
    }

    List<ErrorResponse.FieldError> fieldErrors() {
        return fieldErrors;
    }

    static ConnectionsApiValidationException field(String field, String message) {
        return new ConnectionsApiValidationException(List.of(new ErrorResponse.FieldError(field, message)));
    }
}
