package com.leumitdb.ibmi.query;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Time;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class QueryParamBinderTest {
    @Test
    void bindsPrimitiveJsonParameterTypesInOrder() throws Exception {
        PreparedStatement statement = mock(PreparedStatement.class);

        QueryParamBinder.bindAll(statement, List.of("abc", 7, 9L, 1.5d, 2.5f, true));

        verify(statement).setString(1, "abc");
        verify(statement).setInt(2, 7);
        verify(statement).setLong(3, 9L);
        verify(statement).setDouble(4, 1.5d);
        verify(statement).setFloat(5, 2.5f);
        verify(statement).setBoolean(6, true);
    }

    @Test
    void bindsNullAndTypedParameters() throws Exception {
        PreparedStatement statement = mock(PreparedStatement.class);
        String encodedBytes = Base64.getEncoder().encodeToString(new byte[] {1, 2, 3});

        QueryParamBinder.bindAll(statement, Arrays.asList(
                null,
                Map.of("type", "decimal", "value", "123.45"),
                Map.of("type", "bigint", "value", "9223372036854775807"),
                Map.of("type", "date", "value", "2026-05-21"),
                Map.of("type", "time", "value", "13:45:30"),
                Map.of("type", "timestamp", "value", "2026-05-21T13:45:30+03:00"),
                Map.of("type", "bytes", "value", encodedBytes)));

        verify(statement).setNull(1, Types.NULL);
        verify(statement).setBigDecimal(2, new BigDecimal("123.45"));
        verify(statement).setLong(3, 9223372036854775807L);
        verify(statement).setDate(4, java.sql.Date.valueOf("2026-05-21"));
        verify(statement).setTime(5, Time.valueOf("13:45:30"));
        verify(statement).setObject(6, OffsetDateTime.parse("2026-05-21T13:45:30+03:00"));
        verify(statement).setBytes(7, new byte[] {1, 2, 3});
    }

    @Test
    void rejectsUnsupportedParameterShapes() throws Exception {
        PreparedStatement statement = mock(PreparedStatement.class);

        assertThatThrownBy(() -> QueryParamBinder.bindAll(statement, List.of(Map.of("type", "cursor", "value", "x"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported typed parameter: cursor");
        assertThatThrownBy(() -> QueryParamBinder.bindAll(statement, List.of(new Object())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported parameter type");
    }
}
