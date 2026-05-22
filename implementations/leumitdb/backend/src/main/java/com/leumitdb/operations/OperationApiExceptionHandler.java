package com.leumitdb.operations;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.leumitdb.operations")
public class OperationApiExceptionHandler {

    @ExceptionHandler(OperationApiException.class)
    ResponseEntity<OperationErrorResponse> handleOperationApiException(OperationApiException exception) {
        return ResponseEntity.status(exception.status())
                .body(new OperationErrorResponse(exception.code(), exception.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    ResponseEntity<OperationErrorResponse> handleValidationException(Exception exception) {
        return ResponseEntity.badRequest()
                .body(new OperationErrorResponse("OPERATION_VALIDATION_FAILED", "Invalid operation request"));
    }
}
