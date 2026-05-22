package com.leumitdb.catalog.commands;

public record MetadataSetInputCommandPayload(
        String sqlSchema,
        String sqlName,
        Boolean includeRelatedAccessPaths,
        Boolean includeRelatedDerivedRelations) {}
