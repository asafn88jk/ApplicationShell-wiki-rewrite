package com.leumitdb.calcite.runtime;

import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.calcite.validate.QuerySafetyPolicy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.calcite.DataContext;
import org.apache.calcite.linq4j.Enumerable;
import org.apache.calcite.linq4j.Linq4j;
import org.apache.calcite.rel.type.RelDataType;
import org.apache.calcite.rel.type.RelDataTypeFactory;
import org.apache.calcite.schema.ScannableTable;
import org.apache.calcite.schema.impl.AbstractTable;
import org.apache.calcite.sql.type.SqlTypeName;

final class PublishedVdbTable extends AbstractTable implements ScannableTable {

    private final CompiledVirtualDatabase.CompiledVirtualTable table;
    private final PublishedVdbJdbcConnectionFactory connectionFactory;
    private final QuerySafetyPolicy querySafetyPolicy;

    PublishedVdbTable(CompiledVirtualDatabase.CompiledVirtualTable table,
            PublishedVdbJdbcConnectionFactory connectionFactory,
            QuerySafetyPolicy querySafetyPolicy) {
        this.table = table;
        this.connectionFactory = connectionFactory;
        this.querySafetyPolicy = querySafetyPolicy;
    }

    @Override
    public RelDataType getRowType(RelDataTypeFactory typeFactory) {
        RelDataTypeFactory.Builder builder = typeFactory.builder();
        for (CompiledVirtualDatabase.CompiledVirtualColumn column : table.columns()) {
            builder.add(column.name(), columnType(typeFactory, column.type()));
        }
        return builder.build();
    }

    @Override
    public Enumerable<Object[]> scan(DataContext root) {
        QuerySafetyPolicy.SafeQuery safeQuery = querySafetyPolicy.enforce(sourceSql(), null, null);
        List<Object[]> rows = new ArrayList<>();
        try (Connection connection = connectionFactory.open();
                PreparedStatement statement = connection.prepareStatement(safeQuery.sql())) {
            statement.setMaxRows(safeQuery.maxRows());
            statement.setQueryTimeout(safeQuery.timeoutSeconds());
            try (ResultSet resultSet = statement.executeQuery()) {
                int columnCount = table.columns().size();
                while (resultSet.next()) {
                    Object[] row = new Object[columnCount];
                    for (int index = 0; index < columnCount; index += 1) {
                        row[index] = resultSet.getObject(index + 1);
                    }
                    rows.add(row);
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Published VDB table scan failed for " + table.name() + ": "
                    + querySafetyPolicy.sanitizeError(exception), exception);
        }
        return Linq4j.asEnumerable(rows);
    }

    private String sourceSql() {
        if (table.calciteSql() != null && !table.calciteSql().isBlank()) {
            return table.calciteSql();
        }
        if (table.sourceSqlSchema() == null || table.sourceSqlSchema().isBlank()
                || table.sourceSqlName() == null || table.sourceSqlName().isBlank()) {
            throw new IllegalStateException("Published VDB table " + table.name() + " has no executable source SQL");
        }
        String selectList = table.columns().stream()
                .map(column -> quoteIdentifier(column.sourceColumnName() == null || column.sourceColumnName().isBlank()
                        ? column.name()
                        : column.sourceColumnName()) + " AS " + quoteIdentifier(column.name()))
                .reduce((left, right) -> left + ", " + right)
                .orElseThrow(() -> new IllegalStateException("Published VDB table " + table.name() + " has no columns"));
        return "SELECT " + selectList + " FROM "
                + quoteIdentifier(table.sourceSqlSchema()) + "." + quoteIdentifier(table.sourceSqlName());
    }

    private static String quoteIdentifier(String identifier) {
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }

    private static RelDataType columnType(
            RelDataTypeFactory typeFactory,
            CompiledVirtualDatabase.CompiledColumnType columnType) {
        RelDataType type = switch (normalize(columnType.typeName())) {
            case "BIGINT" -> typeFactory.createSqlType(SqlTypeName.BIGINT);
            case "DECIMAL", "NUMERIC" -> decimalType(typeFactory, columnType);
            case "DOUBLE", "FLOAT", "REAL" -> typeFactory.createSqlType(SqlTypeName.DOUBLE);
            case "DATE" -> typeFactory.createSqlType(SqlTypeName.DATE);
            case "TIME" -> typeFactory.createSqlType(SqlTypeName.TIME);
            case "TIMESTAMP" -> typeFactory.createSqlType(SqlTypeName.TIMESTAMP);
            case "BOOLEAN" -> typeFactory.createSqlType(SqlTypeName.BOOLEAN);
            case "CHAR" -> typeFactory.createSqlType(SqlTypeName.CHAR, length(columnType));
            case "VARCHAR", "VARCHAR2", "GRAPHIC", "VARGRAPHIC" ->
                    typeFactory.createSqlType(SqlTypeName.VARCHAR, length(columnType));
            default -> typeFactory.createSqlType(SqlTypeName.INTEGER);
        };
        return typeFactory.createTypeWithNullability(type, columnType.nullable());
    }

    private static RelDataType decimalType(
            RelDataTypeFactory typeFactory,
            CompiledVirtualDatabase.CompiledColumnType columnType) {
        int precision = columnType.precision() == null ? 31 : columnType.precision();
        int scale = columnType.scale() == null ? 0 : columnType.scale();
        return typeFactory.createSqlType(SqlTypeName.DECIMAL, precision, scale);
    }

    private static int length(CompiledVirtualDatabase.CompiledColumnType columnType) {
        return columnType.length() == null ? 255 : columnType.length();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
