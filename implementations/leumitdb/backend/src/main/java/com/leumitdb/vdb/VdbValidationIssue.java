package com.leumitdb.vdb;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record VdbValidationIssue(
        String severity,
        String code,
        String message,
        Map<String, Object> target,
        String source) {

    static VdbValidationIssue error(String code, String message, Map<String, Object> target) {
        return new VdbValidationIssue("error", code, message, target, "virtual-database-model");
    }
}
