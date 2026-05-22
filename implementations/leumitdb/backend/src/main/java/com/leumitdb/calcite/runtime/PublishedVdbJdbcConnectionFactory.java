package com.leumitdb.calcite.runtime;

import com.leumitdb.avatica.AvaticaRuntimeConnectionContext;
import com.leumitdb.ibmi.jdbc.IbmiJdbcUrlBuilder;
import com.leumitdb.ibmi.jdbc.Jt400JdbcProperties;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@FunctionalInterface
interface PublishedVdbJdbcConnectionFactory {
    Connection open() throws SQLException;

    static PublishedVdbJdbcConnectionFactory directJt400(AvaticaRuntimeConnectionContext context) {
        return () -> {
            try {
                Class.forName("com.ibm.as400.access.AS400JDBCDriver");
            } catch (ClassNotFoundException exception) {
                throw new IllegalStateException("JT400 JDBC driver is unavailable", exception);
            }
            String url = IbmiJdbcUrlBuilder.effectiveAs400Url(
                    context.profile().getHost(),
                    context.profile().derivedPort(),
                    context.profile().getDefaultSchema());
            Connection connection = DriverManager.getConnection(url, Jt400JdbcProperties.readOnlySql(
                    context.profile().getIbmiUsername(),
                    context.ibmiPassword(),
                    context.profile().isTlsEnabled()));
            try {
                connection.setReadOnly(true);
            } catch (SQLException ignored) {
                // Some JT400/IBM i combinations reject this hint even for read-only properties.
            }
            return connection;
        };
    }
}
