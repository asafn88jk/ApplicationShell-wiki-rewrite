package com.leumitdb.commands;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SelectionRef(
        String activityId,
        String nodeKind,
        String nodeId,
        String surfaceId,
        String fieldId) {}
