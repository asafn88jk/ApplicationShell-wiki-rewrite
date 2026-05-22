package com.leumitdb.ibmi.jdbc;

/**
 * Builds safe, password-free JT400 JDBC URLs from LeumitDB connection profile fields.
 */
public final class IbmiJdbcUrlBuilder {

    private IbmiJdbcUrlBuilder() {}

    public static String effectiveAs400Url(String host, int port, String defaultSchema) {
        String normalizedHost = host == null ? "" : host.trim();
        String base = "jdbc:as400://%s:%d".formatted(bracketIpv6(normalizedHost), port);
        String normalizedSchema = normalizeOptionalSchema(defaultSchema);
        return normalizedSchema.isBlank() ? base : base + "/" + normalizedSchema;
    }

    public static String normalizeOptionalSchema(String defaultSchema) {
        return defaultSchema == null ? "" : defaultSchema.trim();
    }

    private static String bracketIpv6(String host) {
        if (host.indexOf(':') >= 0 && !host.startsWith("[") && !host.endsWith("]")) {
            return "[" + host + "]";
        }
        return host;
    }
}
