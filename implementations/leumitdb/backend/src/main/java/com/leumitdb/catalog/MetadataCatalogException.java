package com.leumitdb.catalog;

import org.springframework.http.HttpStatus;

public class MetadataCatalogException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public MetadataCatalogException(HttpStatus status, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus status() {
        return status;
    }

    public String errorCode() {
        return errorCode;
    }

    public static MetadataCatalogException ibmiDiscoveryFailed(String sqlSchema, String sqlName, Throwable cause) {
        return new MetadataCatalogException(
                HttpStatus.BAD_GATEWAY,
                "IBM_I_METADATA_DISCOVERY_FAILED",
                "IBM i metadata discovery failed for %s.%s".formatted(sqlSchema, sqlName),
                cause);
    }

    public static MetadataCatalogException ibmiImportRejected(String diagnosticCode, String message) {
        return new MetadataCatalogException(
                HttpStatus.BAD_GATEWAY,
                diagnosticCode == null || diagnosticCode.isBlank() ? "IBM_I_METADATA_IMPORT_FAILED" : diagnosticCode,
                message == null || message.isBlank() ? "IBM i metadata import failed" : message,
                null);
    }
}
