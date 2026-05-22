package com.leumitdb.catalog;

import java.util.UUID;

public record MetadataCatalogImportResult(
        UUID setId,
        String status,
        int importedCount,
        String diagnosticCode,
        String message,
        String activeRuntimeConnectionName) {}
