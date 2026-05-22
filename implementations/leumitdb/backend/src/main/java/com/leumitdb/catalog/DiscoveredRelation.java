package com.leumitdb.catalog;

public record DiscoveredRelation(
        String sqlSchema,
        String sqlName,
        String relationKind,
        String sourceKind,
        String sourceNativeType,
        String sourceSqlObjectType,
        String sourceTableType,
        String sourceFingerprint) {}
