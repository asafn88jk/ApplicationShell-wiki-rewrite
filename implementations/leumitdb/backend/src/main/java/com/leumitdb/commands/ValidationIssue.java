package com.leumitdb.commands;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidationIssue(
        String severity,
        String code,
        String message,
        Map<String, Object> target,
        String source,
        String proposalId) {

    public static ValidationIssue commandRuntime(String code, String message) {
        return new ValidationIssue("error", code, message, null, "command-runtime", null);
    }

    public static ValidationIssue commandRuntime(String code, String message, Map<String, Object> target) {
        return new ValidationIssue("error", code, message, target, "command-runtime", null);
    }

    public static ValidationIssue invalidPayload(String message, Map<String, Object> target) {
        return new ValidationIssue(
                "error",
                "leumitdb.command.invalidPayload",
                message,
                target,
                "command-runtime",
                null);
    }

    public static ValidationIssue semanticValidation(String code, String message, Map<String, Object> target) {
        return new ValidationIssue("error", code, message, target, "jena-shacl", null);
    }
}
