package com.leumitdb.calcite.runtime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.calcite.validate.QuerySafetyPolicy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PublishedVdbTableTest {

    @Test
    void scansSourceBackedTableWithReadOnlySafeSqlAndMaterializesRows() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(connection.prepareStatement("SELECT \"SRC_ID\" AS \"ID\", \"NAME\" AS \"NAME\" FROM \"LIB\".\"CUSTOMER\""))
                .thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1)).thenReturn(7);
        when(resultSet.getObject(2)).thenReturn("Ada");

        PublishedVdbTable table = new PublishedVdbTable(sourceBackedTable(), () -> connection, new QuerySafetyPolicy());

        List<Object[]> rows = table.scan(null).toList();

        assertThat(rows).hasSize(1);
        assertThat(rows.getFirst()).containsExactly(7, "Ada");
        verify(statement).setMaxRows(QuerySafetyPolicy.DEFAULT_MAX_ROWS);
        verify(statement).setQueryTimeout(QuerySafetyPolicy.DEFAULT_TIMEOUT_SECONDS);
        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void rejectsNonReadOnlyCompiledSqlBeforeOpeningConnection() {
        PublishedVdbTable table = new PublishedVdbTable(
                new CompiledVirtualDatabase.CompiledVirtualTable(
                        UUID.randomUUID(),
                        "BAD",
                        "L2",
                        "VIEW",
                        true,
                        null,
                        null,
                        null,
                        "delete from SOME_TABLE",
                        List.of(column("ID", "ID")),
                        List.of(),
                        List.of(),
                        List.of()),
                () -> {
                    throw new AssertionError("connection must not be opened for unsafe SQL");
                },
                new QuerySafetyPolicy());

        assertThatThrownBy(() -> table.scan(null).toList())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Only read-only SELECT");
    }

    private static CompiledVirtualDatabase.CompiledVirtualTable sourceBackedTable() {
        return new CompiledVirtualDatabase.CompiledVirtualTable(
                UUID.randomUUID(),
                "CUSTOMERS",
                "L1",
                "TABLE",
                true,
                UUID.randomUUID(),
                "LIB",
                "CUSTOMER",
                null,
                List.of(column("ID", "SRC_ID"), column("NAME", "NAME")),
                List.of(),
                List.of(),
                List.of());
    }

    private static CompiledVirtualDatabase.CompiledVirtualColumn column(String name, String sourceColumnName) {
        return new CompiledVirtualDatabase.CompiledVirtualColumn(
                UUID.randomUUID(),
                name,
                0,
                UUID.randomUUID(),
                sourceColumnName,
                null,
                new CompiledVirtualDatabase.CompiledColumnType("VARCHAR", 128, null, null, true, false, false));
    }
}
