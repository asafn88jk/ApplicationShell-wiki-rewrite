package com.leumitdb.api.catalog;

import java.util.UUID;

public record MetadataImportResponse(
        UUID setId,
        String status,
        int importedCount,
        String diagnosticCode,
        String message,
        String activeRuntimeConnectionName) {}
