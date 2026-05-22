package com.leumitdb.api.vdb;

import com.leumitdb.access.UserApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackages = {"com.leumitdb.api.vdb", "com.leumitdb.vdb"})
public class VirtualDatabaseExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<VirtualDatabaseErrorResponse> handleResponseStatus(ResponseStatusException exception) {
        String reason = exception.getReason() == null ? "Virtual database request failed" : exception.getReason();
        return ResponseEntity.status(exception.getStatusCode())
                .body(new VirtualDatabaseErrorResponse("VIRTUAL_DATABASE_REQUEST_FAILED", reason));
    }

    @ExceptionHandler(UserApiException.class)
    ResponseEntity<VirtualDatabaseErrorResponse> handleUserApiException(UserApiException exception) {
        if (exception.status() == HttpStatus.UNAUTHORIZED) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new VirtualDatabaseErrorResponse(
                            "LEUMITDB_UNAUTHORIZED",
                            "Missing, invalid, or disabled LeumitDB session"));
        }
        return ResponseEntity.status(exception.status())
                .body(new VirtualDatabaseErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<VirtualDatabaseErrorResponse> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest()
                .body(new VirtualDatabaseErrorResponse("VIRTUAL_DATABASE_VALIDATION_FAILED", exception.getMessage()));
    }
}
