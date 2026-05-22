package com.leumitdb.api.catalog;

import com.leumitdb.access.UserApiException;
import com.leumitdb.catalog.MetadataCatalogException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackages = {"com.leumitdb.api.catalog", "com.leumitdb.catalog"})
public class MetadataCatalogExceptionHandler {

    @ExceptionHandler(MetadataCatalogException.class)
    ResponseEntity<CatalogErrorResponse> handleCatalogException(MetadataCatalogException exception) {
        return ResponseEntity.status(exception.status())
                .body(new CatalogErrorResponse(exception.errorCode(), exception.getMessage()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<CatalogErrorResponse> handleResponseStatus(ResponseStatusException exception) {
        String reason = exception.getReason() == null ? "Catalog request failed" : exception.getReason();
        return ResponseEntity.status(exception.getStatusCode())
                .body(new CatalogErrorResponse("METADATA_CATALOG_REQUEST_FAILED", reason));
    }

    @ExceptionHandler(UserApiException.class)
    ResponseEntity<CatalogErrorResponse> handleUserApiException(UserApiException exception) {
        if (exception.status() == HttpStatus.UNAUTHORIZED) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new CatalogErrorResponse(
                            "LEUMITDB_UNAUTHORIZED",
                            "Missing, invalid, or disabled LeumitDB session"));
        }
        return ResponseEntity.status(exception.status())
                .body(new CatalogErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<CatalogErrorResponse> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest()
                .body(new CatalogErrorResponse("METADATA_CATALOG_VALIDATION_FAILED", exception.getMessage()));
    }
}
