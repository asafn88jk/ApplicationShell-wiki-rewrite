package com.leumitdb.catalog.commands;

import java.util.List;

public record CreateMetadataSetCommandPayload(
        String name,
        String displayName,
        String description,
        List<MetadataSetInputCommandPayload> inputs) {}
