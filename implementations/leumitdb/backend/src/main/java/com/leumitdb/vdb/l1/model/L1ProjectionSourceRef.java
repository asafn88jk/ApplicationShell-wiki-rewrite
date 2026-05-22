package com.leumitdb.vdb.l1.model;

public record L1ProjectionSourceRef(
        String sourceRefId,
        String sourceKey,
        L1SourceKind sourceKind,
        L1SourceUsage sourceUsage,
        String connectionId,
        String catalogSetId,
        String snapshotId,
        String libraryName,
        String objectName,
        String systemLibraryName,
        String systemObjectName,
        String memberName,
        String recordFormatName,
        String formatLevelIdentifier) {}
