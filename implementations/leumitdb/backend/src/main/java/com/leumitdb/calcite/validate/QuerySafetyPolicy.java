package com.leumitdb.calcite.validate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.SqlKind;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlWith;
import org.apache.calcite.sql.SqlWithItem;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.calcite.sql.parser.SqlParser;

public final class QuerySafetyPolicy {
    public static final int DEFAULT_MAX_ROWS = 500;
    public static final int MAX_MAX_ROWS = 5000;
    public static final int DEFAULT_TIMEOUT_SECONDS = 30;
    public static final int MAX_TIMEOUT_SECONDS = 120;

    private static final Set<String> REJECTED_KEYWORDS = Set.of(
            "INSERT", "UPDATE", "DELETE", "MERGE", "CREATE", "ALTER", "DROP", "CALL", "RUNSQL",
            "TRUNCATE", "GRANT", "REVOKE", "BEGIN", "DECLARE", "VALUES", "EXPLAIN", "DESCRIBE",
            "SHOW", "SET", "RESET", "USE", "COMMENT", "RENAME", "ANALYZE", "REFRESH");

    public SafeQuery enforce(String sql, Integer maxRows, Integer timeoutSeconds) {
        List<Diagnostic> diagnostics = validateSql(sql);
        if (!diagnostics.isEmpty()) {
            throw new QuerySafetyException(diagnostics);
        }
        return normalize(sql, maxRows, timeoutSeconds);
    }

    public SafeQuery normalize(String sql, Integer maxRows, Integer timeoutSeconds) {
        return new SafeQuery(
                trimTrailingStatementTerminator(sql),
                clamp(maxRows, DEFAULT_MAX_ROWS, MAX_MAX_ROWS),
                clamp(timeoutSeconds, DEFAULT_TIMEOUT_SECONDS, MAX_TIMEOUT_SECONDS));
    }

    public List<Diagnostic> validateSql(String sql) {
        List<Diagnostic> diagnostics = new ArrayList<>();
        String raw = sql == null ? "" : sql.trim();
        if (raw.isBlank()) {
            diagnostics.add(Diagnostic.error("SQL_EMPTY", "SQL text is required."));
            return diagnostics;
        }
        if (containsStatementSeparator(raw)) {
            diagnostics.add(Diagnostic.error("SQL_MULTIPLE_STATEMENTS", "Only one SQL statement is allowed."));
        }
        String normalized = trimTrailingStatementTerminator(raw);
        if (containsRejectedKeyword(stripCommentsAndStringLiterals(normalized))) {
            diagnostics.add(Diagnostic.error("SQL_NOT_READ_ONLY", "Only read-only SELECT statements are allowed."));
        }
        try {
            SqlNode parsed = SqlParser.create(normalized).parseStmt();
            if (!isReadOnlyQuery(parsed)) {
                diagnostics.add(Diagnostic.error("SQL_NOT_READ_ONLY", "Only read-only SELECT statements are allowed."));
            }
        } catch (SqlParseException exception) {
            if (containsRejectedKeyword(stripCommentsAndStringLiterals(normalized))) {
                diagnostics.add(Diagnostic.error("SQL_NOT_READ_ONLY", "Only read-only SELECT statements are allowed."));
            } else {
                diagnostics.add(Diagnostic.error("SQL_PARSE_ERROR", sanitizeParserError(exception)));
            }
        }
        return List.copyOf(diagnostics);
    }

    public String sanitizeError(Throwable throwable) {
        if (throwable == null || throwable.getMessage() == null || throwable.getMessage().isBlank()) {
            return "Query failed.";
        }
        return throwable.getMessage()
                .replaceAll("(?i)password=[^\\s;]+", "password=****")
                .replaceAll("(?i)user=[^\\s;]+", "user=****")
                .replaceAll("(?i)jdbc:[^\\s;]+", "jdbc:****");
    }

    private static int clamp(Integer requested, int fallback, int max) {
        if (requested == null || requested <= 0) {
            return fallback;
        }
        return Math.min(requested, max);
    }

    private static String trimTrailingStatementTerminator(String sql) {
        String value = sql == null ? "" : sql.trim();
        if (value.endsWith(";")) {
            return value.substring(0, value.length() - 1).trim();
        }
        return value;
    }

    private static boolean isReadOnlyQuery(SqlNode node) {
        if (node == null) {
            return false;
        }
        SqlKind kind = node.getKind();
        if (kind == SqlKind.SELECT) {
            return true;
        }
        if (kind == SqlKind.WITH && node instanceof SqlWith with) {
            return isReadOnlyWith(with);
        }
        if (kind == SqlKind.WITH_ITEM && node instanceof SqlWithItem withItem) {
            return isReadOnlyQuery(withItem.query);
        }
        if (kind == SqlKind.ORDER_BY && node instanceof SqlCall call && call.operandCount() > 0) {
            return isReadOnlyQuery(call.operand(0));
        }
        return false;
    }

    private static boolean isReadOnlyWith(SqlWith with) {
        for (SqlNode withItem : with.withList) {
            if (!isReadOnlyQuery(withItem)) {
                return false;
            }
        }
        return isReadOnlyQuery(with.body);
    }

    private static boolean containsRejectedKeyword(String sql) {
        String upper = sql.toUpperCase(Locale.ROOT);
        return REJECTED_KEYWORDS.stream().anyMatch(keyword -> upper.matches("(?s).*\\b" + keyword + "\\b.*"));
    }

    private static String stripCommentsAndStringLiterals(String sql) {
        StringBuilder output = new StringBuilder(sql.length());
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        for (int index = 0; index < sql.length(); index += 1) {
            char current = sql.charAt(index);
            char next = index + 1 < sql.length() ? sql.charAt(index + 1) : '\0';
            if (inLineComment) {
                if (current == '\n') {
                    inLineComment = false;
                    output.append(' ');
                }
                continue;
            }
            if (inBlockComment) {
                if (current == '*' && next == '/') {
                    inBlockComment = false;
                    index += 1;
                }
                continue;
            }
            if (!inSingleQuote && !inDoubleQuote && current == '-' && next == '-') {
                inLineComment = true;
                index += 1;
                continue;
            }
            if (!inSingleQuote && !inDoubleQuote && current == '/' && next == '*') {
                inBlockComment = true;
                index += 1;
                continue;
            }
            if (current == '\'' && !inDoubleQuote) {
                output.append(' ');
                if (inSingleQuote && next == '\'') {
                    index += 1;
                    output.append(' ');
                } else {
                    inSingleQuote = !inSingleQuote;
                }
                continue;
            }
            if (current == '"' && !inSingleQuote) {
                output.append(' ');
                if (inDoubleQuote && next == '"') {
                    index += 1;
                    output.append(' ');
                } else {
                    inDoubleQuote = !inDoubleQuote;
                }
                continue;
            }
            output.append(inSingleQuote || inDoubleQuote ? ' ' : current);
        }
        return output.toString();
    }

    private static String sanitizeParserError(SqlParseException exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank()
                ? "SQL parse failed."
                : message.lines().findFirst().orElse("SQL parse failed.");
    }

    private static boolean containsStatementSeparator(String sql) {
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        for (int index = 0; index < sql.length(); index += 1) {
            char current = sql.charAt(index);
            char next = index + 1 < sql.length() ? sql.charAt(index + 1) : '\0';
            if (inLineComment) {
                if (current == '\n') {
                    inLineComment = false;
                }
                continue;
            }
            if (inBlockComment) {
                if (current == '*' && next == '/') {
                    inBlockComment = false;
                    index += 1;
                }
                continue;
            }
            if (!inSingleQuote && !inDoubleQuote && current == '-' && next == '-') {
                inLineComment = true;
                index += 1;
                continue;
            }
            if (!inSingleQuote && !inDoubleQuote && current == '/' && next == '*') {
                inBlockComment = true;
                index += 1;
                continue;
            }
            if (current == '\'' && !inDoubleQuote) {
                if (inSingleQuote && next == '\'') {
                    index += 1;
                } else {
                    inSingleQuote = !inSingleQuote;
                }
            } else if (current == '"' && !inSingleQuote) {
                if (inDoubleQuote && next == '"') {
                    index += 1;
                } else {
                    inDoubleQuote = !inDoubleQuote;
                }
            } else if (current == ';' && !inSingleQuote && !inDoubleQuote) {
                return hasNonCommentContent(sql.substring(index + 1));
            }
        }
        return false;
    }

    private static boolean hasNonCommentContent(String sql) {
        return !stripCommentsAndStringLiterals(sql).trim().isEmpty();
    }

    public record SafeQuery(String sql, int maxRows, int timeoutSeconds) {}

    public record Diagnostic(String severity, String code, String message) {
        static Diagnostic error(String code, String message) {
            return new Diagnostic("error", code, message);
        }
    }
}
