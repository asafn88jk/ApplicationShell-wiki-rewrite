package com.leumitdb.ibmi.query;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class QueryParamBinder {
    private QueryParamBinder() {
    }

    public static void bindAll(PreparedStatement statement, List<Object> params) throws SQLException {
        if (statement == null) {
            throw new IllegalArgumentException("PreparedStatement is required");
        }
        if (params == null) {
            return;
        }
        for (int index = 0; index < params.size(); index += 1) {
            bind(statement, index + 1, params.get(index));
        }
    }

    @SuppressWarnings("unchecked")
    private static void bind(PreparedStatement statement, int parameterIndex, Object value) throws SQLException {
        if (value == null) {
            statement.setNull(parameterIndex, Types.NULL);
            return;
        }
        if (value instanceof String stringValue) {
            statement.setString(parameterIndex, stringValue);
            return;
        }
        if (value instanceof Integer integerValue) {
            statement.setInt(parameterIndex, integerValue);
            return;
        }
        if (value instanceof Long longValue) {
            statement.setLong(parameterIndex, longValue);
            return;
        }
        if (value instanceof Double doubleValue) {
            statement.setDouble(parameterIndex, doubleValue);
            return;
        }
        if (value instanceof Float floatValue) {
            statement.setFloat(parameterIndex, floatValue);
            return;
        }
        if (value instanceof Boolean booleanValue) {
            statement.setBoolean(parameterIndex, booleanValue);
            return;
        }
        if (value instanceof Map<?, ?> mapValue) {
            bindTyped(statement, parameterIndex, (Map<String, Object>) mapValue);
            return;
        }
        if (value instanceof Number numberValue) {
            statement.setObject(parameterIndex, numberValue);
            return;
        }

        throw new IllegalArgumentException("Unsupported parameter type: " + value.getClass().getName());
    }

    private static void bindTyped(PreparedStatement statement, int parameterIndex, Map<String, Object> typedValue)
            throws SQLException {
        Object rawType = typedValue.get("type");
        Object rawValue = typedValue.get("value");
        String type = rawType == null ? "" : String.valueOf(rawType).trim().toLowerCase(Locale.ROOT);
        String value = rawValue == null ? null : String.valueOf(rawValue);
        switch (type) {
            case "decimal" -> statement.setBigDecimal(parameterIndex, new BigDecimal(requiredValue(type, value)));
            case "bigint" -> statement.setLong(parameterIndex, Long.parseLong(requiredValue(type, value)));
            case "date" -> statement.setDate(parameterIndex, java.sql.Date.valueOf(LocalDate.parse(requiredValue(type, value))));
            case "time" -> statement.setTime(parameterIndex, Time.valueOf(LocalTime.parse(requiredValue(type, value))));
            case "timestamp" -> statement.setObject(parameterIndex, OffsetDateTime.parse(requiredValue(type, value)));
            case "bytes" -> statement.setBytes(parameterIndex, Base64.getDecoder().decode(requiredValue(type, value)));
            default -> throw new IllegalArgumentException("Unsupported typed parameter: " + type);
        }
    }

    private static String requiredValue(String type, String value) {
        if (value == null) {
            throw new IllegalArgumentException("Typed parameter value is required: " + type);
        }
        return value;
    }
}
