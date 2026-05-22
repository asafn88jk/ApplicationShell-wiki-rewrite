package com.leumitdb.ibmi.runtime;

import java.util.LinkedHashMap;
import java.util.Map;

final class RuntimeConnectionCheckRedaction {

    private RuntimeConnectionCheckRedaction() {}

    static Map<String, String> redactProperties(Map<String, String> properties) {
        Map<String, String> redacted = new LinkedHashMap<>();
        properties.forEach((key, value) -> {
            if (key == null) {
                return;
            }
            if (key.equalsIgnoreCase("password") || key.toLowerCase().contains("secret")) {
                redacted.put(key, "<redacted>");
            } else {
                redacted.put(key, redactSecrets(value));
            }
        });
        return redacted;
    }

    static String redactSecrets(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("(?i)(password=)[^;\\s]+", "$1<redacted>")
                .replaceAll("(?i)(pwd=)[^;\\s]+", "$1<redacted>");
    }
}
