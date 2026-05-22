package com.leumitdb.vdb.l1.sql;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class L1ExpressionSqlEmitter {
    public String emit(String expression) {
        ParsedExpression parsed = parse(expression);
        return switch (parsed.functionName().toLowerCase(Locale.ROOT)) {
            case "datefromparts" -> dateFromParts(parsed);
            case "datefromyyyymmdd" -> dateFromYyyymmdd(parsed);
            case "timefromhhmmss" -> timeFromHhmmss(parsed);
            case "timestampfromdateandtime" -> timestampFromDateAndTime(parsed);
            case "signedamount" -> signedAmount(parsed);
            case "codemap" -> codeMap(parsed);
            case "booleanmap" -> booleanMap(parsed);
            default -> throw new IllegalArgumentException("Unsupported L1 expression function: " + parsed.functionName());
        };
    }

    private static String dateFromParts(ParsedExpression parsed) {
        parsed.requireArity(3);
        String year = parsed.argument(0);
        String month = parsed.argument(1);
        String day = parsed.argument(2);
        return "CASE\n"
                + "    WHEN " + year + " IS NULL OR " + month + " IS NULL OR " + day + " IS NULL THEN NULL\n"
                + "    WHEN " + year + " = 0 OR " + month + " = 0 OR " + day + " = 0 THEN NULL\n"
                + "    ELSE DATE_FROM_PARTS(" + year + ", " + month + ", " + day + ")\n"
                + "  END";
    }

    private static String dateFromYyyymmdd(ParsedExpression parsed) {
        parsed.requireArity(1);
        String value = parsed.argument(0);
        return "CASE\n"
                + "    WHEN " + value + " IS NULL OR " + value + " = 0 THEN NULL\n"
                + "    ELSE DATE_FROM_YYYYMMDD(" + value + ")\n"
                + "  END";
    }

    private static String timeFromHhmmss(ParsedExpression parsed) {
        parsed.requireArity(1);
        String value = parsed.argument(0);
        return "CASE\n"
                + "    WHEN " + value + " IS NULL OR " + value + " = 0 THEN NULL\n"
                + "    ELSE TIME_FROM_HHMMSS(" + value + ")\n"
                + "  END";
    }

    private static String timestampFromDateAndTime(ParsedExpression parsed) {
        parsed.requireArity(2);
        return "TIMESTAMP_FROM_DATE_AND_TIME(" + parsed.argument(0) + ", " + parsed.argument(1) + ")";
    }

    private static String signedAmount(ParsedExpression parsed) {
        parsed.requireArity(2);
        return "SIGNED_AMOUNT(" + parsed.argument(0) + ", " + parsed.argument(1) + ")";
    }

    private static String codeMap(ParsedExpression parsed) {
        parsed.requireArity(2);
        return "CODE_MAP(" + parsed.argument(0) + ", " + parsed.argument(1) + ")";
    }

    private static String booleanMap(ParsedExpression parsed) {
        parsed.requireArity(3);
        return "BOOLEAN_MAP(" + parsed.argument(0) + ", " + parsed.argument(1) + ", " + parsed.argument(2) + ")";
    }

    private static ParsedExpression parse(String expression) {
        String value = expression == null ? "" : expression.trim();
        int open = value.indexOf('(');
        int close = value.endsWith(")") ? value.length() - 1 : -1;
        if (open <= 0 || close <= open) {
            throw new IllegalArgumentException("L1 expression must be a supported function call.");
        }
        String functionName = value.substring(0, open).trim();
        if (functionName.isEmpty()) {
            throw new IllegalArgumentException("L1 expression function is required.");
        }
        return new ParsedExpression(functionName, splitArguments(value.substring(open + 1, close)));
    }

    private static List<String> splitArguments(String value) {
        List<String> arguments = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (current == '(') {
                depth++;
            } else if (current == ')') {
                depth--;
            } else if (current == ',' && depth == 0) {
                arguments.add(value.substring(start, index).trim());
                start = index + 1;
            }
        }
        String last = value.substring(start).trim();
        if (!last.isEmpty()) {
            arguments.add(last);
        }
        return arguments;
    }

    private record ParsedExpression(String functionName, List<String> arguments) {
        private String argument(int index) {
            return arguments.get(index);
        }

        private void requireArity(int expected) {
            if (arguments.size() != expected || arguments.stream().anyMatch(String::isBlank)) {
                throw new IllegalArgumentException(functionName + " requires " + expected + " arguments.");
            }
        }
    }
}
