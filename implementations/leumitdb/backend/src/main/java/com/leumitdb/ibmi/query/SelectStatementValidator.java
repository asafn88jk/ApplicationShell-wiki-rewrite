package com.leumitdb.ibmi.query;

import java.util.Locale;
import java.util.Set;

public final class SelectStatementValidator {
    private static final Set<String> REJECTED_KEYWORDS = Set.of(
            "INSERT", "UPDATE", "DELETE", "MERGE", "CREATE", "ALTER", "DROP", "CALL", "RUNSQL",
            "TRUNCATE", "GRANT", "REVOKE", "BEGIN", "DECLARE", "VALUES", "EXPLAIN", "DESCRIBE",
            "SHOW", "SET", "RESET", "USE", "COMMENT", "RENAME", "ANALYZE", "REFRESH");

    private SelectStatementValidator() {
    }

    public static void validate(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL must not be blank");
        }

        String trimmed = stripLeadingComments(sql).trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("SQL must not be blank");
        }

        if (containsTopLevelSemicolon(trimmed)) {
            throw new IllegalArgumentException("Multiple statements are not allowed");
        }

        if (!startsWithSelectOrWith(trimmed)) {
            throw new IllegalArgumentException("Only SELECT statements are allowed");
        }

        if (containsRejectedKeyword(stripCommentsAndStringLiterals(trimmed))) {
            throw new IllegalArgumentException("Only read-only SELECT statements are allowed");
        }
    }

    private static String stripLeadingComments(String sql) {
        String remaining = sql;
        boolean changed;
        do {
            changed = false;
            String trimmed = remaining.stripLeading();
            if (trimmed.startsWith("--")) {
                int newlineIndex = trimmed.indexOf('\n');
                remaining = newlineIndex >= 0 ? trimmed.substring(newlineIndex + 1) : "";
                changed = true;
            } else if (trimmed.startsWith("/*")) {
                int closingIndex = trimmed.indexOf("*/");
                if (closingIndex < 0) {
                    throw new IllegalArgumentException("Unterminated SQL comment");
                }
                remaining = trimmed.substring(closingIndex + 2);
                changed = true;
            } else {
                remaining = trimmed;
            }
        } while (changed);
        return remaining;
    }

    private static boolean startsWithSelectOrWith(String sql) {
        String lower = sql.toLowerCase(Locale.ROOT);
        return startsWithKeyword(lower, "select") || startsWithKeyword(lower, "with");
    }

    private static boolean startsWithKeyword(String sql, String keyword) {
        if (!sql.startsWith(keyword)) {
            return false;
        }
        return sql.length() == keyword.length() || !isIdentifierPart(sql.charAt(keyword.length()));
    }

    private static boolean containsTopLevelSemicolon(String sql) {
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int index = 0; index < sql.length(); index += 1) {
            char current = sql.charAt(index);
            char next = index + 1 < sql.length() ? sql.charAt(index + 1) : '\0';

            if (inLineComment) {
                if (current == '\n' || current == '\r') {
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
            if (inSingleQuote) {
                if (current == '\'' && next == '\'') {
                    index += 1;
                } else if (current == '\'') {
                    inSingleQuote = false;
                }
                continue;
            }
            if (inDoubleQuote) {
                if (current == '"' && next == '"') {
                    index += 1;
                } else if (current == '"') {
                    inDoubleQuote = false;
                }
                continue;
            }

            if (current == '-' && next == '-') {
                inLineComment = true;
                index += 1;
            } else if (current == '/' && next == '*') {
                inBlockComment = true;
                index += 1;
            } else if (current == '\'') {
                inSingleQuote = true;
            } else if (current == '"') {
                inDoubleQuote = true;
            } else if (current == ';') {
                return hasNonCommentContent(sql.substring(index + 1));
            }
        }

        return false;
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
                if (current == '\n' || current == '\r') {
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
                    output.append(' ');
                    index += 1;
                } else {
                    inSingleQuote = !inSingleQuote;
                }
                continue;
            }
            if (current == '"' && !inSingleQuote) {
                output.append(' ');
                if (inDoubleQuote && next == '"') {
                    output.append(' ');
                    index += 1;
                } else {
                    inDoubleQuote = !inDoubleQuote;
                }
                continue;
            }
            output.append(inSingleQuote || inDoubleQuote ? ' ' : current);
        }
        return output.toString();
    }

    private static boolean hasNonCommentContent(String sql) {
        return !stripLeadingComments(sql).trim().isEmpty();
    }

    private static boolean isIdentifierPart(char value) {
        return Character.isLetterOrDigit(value) || value == '_' || value == '$' || value == '#';
    }
}
