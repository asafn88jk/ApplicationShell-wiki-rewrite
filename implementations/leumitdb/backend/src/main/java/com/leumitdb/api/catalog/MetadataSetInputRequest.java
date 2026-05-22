package com.leumitdb.api.catalog;

public record MetadataSetInputRequest(
        String sqlSchema,
        String sqlName,
        Boolean includeRelatedAccessPaths,
        Boolean includeRelatedDerivedRelations) {}
