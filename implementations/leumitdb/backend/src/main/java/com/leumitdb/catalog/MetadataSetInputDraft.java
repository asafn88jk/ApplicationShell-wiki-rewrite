package com.leumitdb.catalog;

public record MetadataSetInputDraft(
        String sqlSchema,
        String sqlName,
        boolean includeRelatedAccessPaths,
        boolean includeRelatedDerivedRelations) {}
