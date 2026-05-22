package com.leumitdb.access;

import com.leumitdb.access.dto.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice(basePackages = "com.leumitdb.access")
public class UserApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(UserApiException.class)
    ResponseEntity<ErrorResponse> handleUserApiException(UserApiException exception) {
        return ResponseEntity.status(exception.status())
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(UserErrorCode.USER_VALIDATION_FAILED.name(), "Invalid request"));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<ErrorResponse.FieldError> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorResponse.FieldError(error.getField(), "Invalid value"))
                .toList();
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(UserErrorCode.USER_VALIDATION_FAILED.name(), "Invalid request", fieldErrors));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {
        if (statusCode.is4xxClientError()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(UserErrorCode.USER_VALIDATION_FAILED.name(), "Invalid request"));
        }
        return super.handleExceptionInternal(exception, body, headers, statusCode, request);
    }
}
