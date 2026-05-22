package com.leumitdb.commands;

import java.util.List;
import java.util.Map;

public final class CommandResultFactory {

    private CommandResultFactory() {}

    public static Builder previewed(List<String> changed) {
        return new Builder(CommandStatus.previewed).changed(changed);
    }

    public static Builder applied(List<String> changed) {
        return new Builder(CommandStatus.applied).changed(changed);
    }

    public static LeumitDbCommandResultEnvelope rejected(List<ValidationIssue> issues) {
        return new Builder(CommandStatus.rejected).issues(issues).build();
    }

    public static final class Builder {
        private final CommandStatus status;
        private String message;
        private List<ValidationIssue> issues = List.of();
        private List<String> changed = List.of();
        private List<String> changedResources = List.of();
        private String operationId;
        private String jobId;
        private String snapshotId;
        private Map<String, Object> focus;
        private Map<String, Object> panel;
        private Map<String, Object> dialog;
        private Object toast;
        private Map<String, Object> operationOverlay;

        private Builder(CommandStatus status) {
            this.status = status;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder issues(List<ValidationIssue> issues) {
            this.issues = copyList(issues);
            return this;
        }

        public Builder changed(List<String> changed) {
            this.changed = copyList(changed);
            return this;
        }

        public Builder changedResources(List<String> changedResources) {
            this.changedResources = copyList(changedResources);
            return this;
        }

        public Builder operationId(String operationId) {
            this.operationId = operationId;
            return this;
        }

        public Builder jobId(String jobId) {
            this.jobId = jobId;
            return this;
        }

        public Builder snapshotId(String snapshotId) {
            this.snapshotId = snapshotId;
            return this;
        }

        public Builder focus(Map<String, Object> focus) {
            this.focus = copyMap(focus);
            return this;
        }

        public Builder panel(Map<String, Object> panel) {
            this.panel = copyMap(panel);
            return this;
        }

        public Builder dialog(Map<String, Object> dialog) {
            this.dialog = copyMap(dialog);
            return this;
        }

        public Builder toast(String toast) {
            this.toast = toast;
            return this;
        }

        public Builder toast(Map<String, Object> toast) {
            this.toast = copyMap(toast);
            return this;
        }

        public Builder operationOverlay(Map<String, Object> operationOverlay) {
            this.operationOverlay = copyMap(operationOverlay);
            return this;
        }

        public LeumitDbCommandResultEnvelope build() {
            return new LeumitDbCommandResultEnvelope(
                    status,
                    message,
                    issues,
                    changed,
                    changedResources,
                    operationId,
                    jobId,
                    snapshotId,
                    focus,
                    panel,
                    dialog,
                    toast,
                    operationOverlay);
        }

        private static <T> List<T> copyList(List<T> values) {
            if (values == null || values.isEmpty()) {
                return List.of();
            }
            return List.copyOf(values);
        }

        private static Map<String, Object> copyMap(Map<String, Object> values) {
            if (values == null || values.isEmpty()) {
                return null;
            }
            return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(values));
        }
    }
}
