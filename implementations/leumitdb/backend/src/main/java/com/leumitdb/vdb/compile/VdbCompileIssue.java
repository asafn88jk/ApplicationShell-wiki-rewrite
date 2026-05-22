package com.leumitdb.vdb.compile;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record VdbCompileIssue(
        String severity,
        String code,
        String message,
        Map<String, Object> target,
        String source) {

    static VdbCompileIssue error(String code, String message, Map<String, Object> target) {
        return new VdbCompileIssue("error", code, message, target, "vdb-model-compile");
    }
}
