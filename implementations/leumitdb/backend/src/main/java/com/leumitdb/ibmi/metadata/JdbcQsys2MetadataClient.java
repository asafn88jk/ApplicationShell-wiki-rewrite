package com.leumitdb.ibmi.metadata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class JdbcQsys2MetadataClient implements Qsys2MetadataClient {

    @Override
    public Optional<ResolvedSqlObject> resolveTarget(Connection connection, SqlName sqlName) throws SQLException {
        Optional<ResolvedSqlObject> sysfiles = queryOne(
                connection,
                """
                select f.table_schema, f.table_name, f.system_table_schema, f.system_table_name,
                       f.native_type, f.sql_object_type, f.file_type, f.number_based_on_files,
                       f.based_on_files, f.number_key_fields
                from qsys2.sysfiles f
                where f.table_schema = ? and f.table_name = ?
                """,
                statement -> bindName(statement, sqlName),
                rs -> new ResolvedSqlObject(
                        new SqlName(rs.getString("table_schema"), rs.getString("table_name")),
                        rs.getString("system_table_schema"),
                        rs.getString("system_table_name"),
                        rs.getString("native_type"),
                        rs.getString("sql_object_type"),
                        rs.getString("file_type"),
                        null,
                        parseBasedOnFiles(rs.getString("based_on_files"), sqlName.schema()),
                        rs.getInt("number_key_fields"),
                        null));
        if (sysfiles.isPresent()) {
            return sysfiles;
        }

        Optional<ResolvedSqlObject> systables = queryOne(
                connection,
                """
                select t.table_schema, t.table_name, t.system_table_schema, t.system_table_name, t.table_type
                from qsys2.systables t
                where t.table_schema = ? and t.table_name = ?
                """,
                statement -> bindName(statement, sqlName),
                rs -> new ResolvedSqlObject(
                        new SqlName(rs.getString("table_schema"), rs.getString("table_name")),
                        rs.getString("system_table_schema"),
                        rs.getString("system_table_name"),
                        null,
                        null,
                        rs.getString("table_type"),
                        null,
                        List.of(),
                        0,
                        null));
        if (systables.isPresent()) {
            return systables;
        }

        return loadSqlIndexByName(connection, sqlName).map(index -> ResolvedSqlObject.index(
                index.providerName(),
                index.baseRelationName(),
                index.uniqueTuple()));
    }

    @Override
    public List<ColumnMetadata> loadColumns(Connection connection, SqlName relationName) throws SQLException {
        return queryList(
                connection,
                """
                select c.column_name, c.system_column_name, c.ordinal_position, c.data_type,
                       c.length, c.numeric_precision, c.numeric_scale, c.is_nullable,
                       c.hidden, c.column_expression
                from qsys2.syscolumns c
                where c.table_schema = ? and c.table_name = ?
                order by c.ordinal_position
                """,
                statement -> bindName(statement, relationName),
                rs -> new ColumnMetadata(
                        rs.getString("column_name"),
                        rs.getString("system_column_name"),
                        rs.getInt("ordinal_position"),
                        rs.getString("data_type"),
                        null,
                        intOrNull(rs, "length"),
                        intOrNull(rs, "numeric_precision"),
                        intOrNull(rs, "numeric_scale"),
                        nullable(rs.getString("is_nullable")),
                        booleanValue(rs.getString("hidden")),
                        rs.getString("column_expression")));
    }

    @Override
    public List<IndexMetadata> loadSqlIndexesForBase(Connection connection, SqlName baseRelationName) throws SQLException {
        return queryList(
                connection,
                """
                select i.index_schema, i.index_name, i.system_index_schema, i.system_index_name,
                       i.table_schema, i.table_name, i.is_unique
                from qsys2.sysindexes i
                where i.table_schema = ? and i.table_name = ?
                """,
                statement -> bindName(statement, baseRelationName),
                JdbcQsys2MetadataClient::mapIndex);
    }

    @Override
    public Optional<IndexMetadata> loadSqlIndexByName(Connection connection, SqlName indexName) throws SQLException {
        return queryOne(
                connection,
                """
                select i.index_schema, i.index_name, i.system_index_schema, i.system_index_name,
                       i.table_schema, i.table_name, i.is_unique
                from qsys2.sysindexes i
                where i.index_schema = ? and i.index_name = ?
                """,
                statement -> bindName(statement, indexName),
                JdbcQsys2MetadataClient::mapIndex);
    }

    @Override
    public List<KeyMetadata> loadIndexKeys(Connection connection, SqlName indexName) throws SQLException {
        return queryList(
                connection,
                """
                select k.ordinal_position, k.column_name, k.system_column_name, k.ordering, k.key_expression
                from qsys2.syskeys k
                where k.index_schema = ? and k.index_name = ?
                order by k.ordinal_position
                """,
                statement -> bindName(statement, indexName),
                rs -> new KeyMetadata(
                        rs.getInt("ordinal_position"),
                        rs.getString("column_name"),
                        rs.getString("system_column_name"),
                        rs.getString("ordering"),
                        rs.getString("key_expression")));
    }

    @Override
    public List<DependencyMetadata> loadViewDependencies(Connection connection, SqlName relationName) throws SQLException {
        return queryList(
                connection,
                """
                select d.object_schema, d.object_name, d.object_type
                from qsys2.sysviewdep d
                where d.view_schema = ? and d.view_name = ?
                """,
                statement -> bindName(statement, relationName),
                rs -> new DependencyMetadata(
                        new SqlName(rs.getString("object_schema"), rs.getString("object_name")),
                        rs.getString("object_type") == null ? "VIEW" : rs.getString("object_type")));
    }

    private static IndexMetadata mapIndex(ResultSet rs) throws SQLException {
        return new IndexMetadata(
                new SqlName(rs.getString("index_schema"), rs.getString("index_name")),
                rs.getString("system_index_schema"),
                new SqlName(rs.getString("table_schema"), rs.getString("table_name")),
                rs.getString("system_index_name"),
                "SQL_INDEX",
                booleanValue(rs.getString("is_unique")));
    }

    private static void bindName(PreparedStatement statement, SqlName name) throws SQLException {
        statement.setString(1, name.schema());
        statement.setString(2, name.name());
    }

    private static <T> Optional<T> queryOne(
            Connection connection,
            String sql,
            StatementBinder binder,
            RowMapper<T> mapper)
            throws SQLException {
        List<T> rows = queryList(connection, sql, binder, mapper);
        return rows.stream().findFirst();
    }

    private static <T> List<T> queryList(
            Connection connection,
            String sql,
            StatementBinder binder,
            RowMapper<T> mapper)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet rs = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapper.map(rs));
                }
                return rows;
            }
        }
    }

    private static List<SqlName> parseBasedOnFiles(String basedOnFiles, String defaultSchema) {
        if (basedOnFiles == null || basedOnFiles.isBlank()) {
            return List.of();
        }
        List<SqlName> names = new ArrayList<>();
        for (String token : basedOnFiles.split("[, ]+")) {
            String trimmed = token.trim();
            if (trimmed.isBlank()) {
                continue;
            }
            String normalized = trimmed.replace('/', '.');
            int dot = normalized.indexOf('.');
            names.add(dot > 0
                    ? new SqlName(normalized.substring(0, dot), normalized.substring(dot + 1))
                    : new SqlName(defaultSchema, normalized));
        }
        return names;
    }

    private static Integer intOrNull(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private static boolean nullable(String value) {
        return value == null || value.equalsIgnoreCase("YES") || value.equalsIgnoreCase("Y") || value.equalsIgnoreCase("TRUE");
    }

    private static boolean booleanValue(String value) {
        return value != null
                && (value.equalsIgnoreCase("YES")
                        || value.equalsIgnoreCase("Y")
                        || value.equalsIgnoreCase("TRUE")
                        || value.equals("1"));
    }

    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    private interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }
}
