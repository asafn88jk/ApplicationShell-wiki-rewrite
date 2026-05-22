package com.leumitdb.access.dto;

import java.util.List;

public record ErrorResponse(String errorCode, String message, List<FieldError> fieldErrors) {

    public ErrorResponse(String errorCode, String message) {
        this(errorCode, message, null);
    }

    public record FieldError(String field, String message) {}
}
