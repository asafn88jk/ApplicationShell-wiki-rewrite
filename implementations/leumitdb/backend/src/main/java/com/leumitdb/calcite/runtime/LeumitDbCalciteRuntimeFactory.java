package com.leumitdb.calcite.runtime;

import com.leumitdb.avatica.AvaticaRuntimeConnectionContext;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.calcite.validate.QuerySafetyPolicy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.apache.calcite.jdbc.CalciteConnection;
import org.apache.calcite.schema.SchemaPlus;
import org.springframework.stereotype.Component;

@Component
public class LeumitDbCalciteRuntimeFactory {

    public Connection openConnection(AvaticaRuntimeConnectionContext context) throws SQLException {
        try {
            Class.forName("org.apache.calcite.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Calcite JDBC driver is unavailable", exception);
        }
        Connection connection = DriverManager.getConnection("jdbc:calcite:");
        CalciteConnection calcite = connection.unwrap(CalciteConnection.class);
        SchemaPlus root = calcite.getRootSchema();
        QuerySafetyPolicy querySafetyPolicy = new QuerySafetyPolicy();
        PublishedVdbJdbcConnectionFactory connectionFactory = PublishedVdbJdbcConnectionFactory.directJt400(context);
        for (CompiledVirtualDatabase.CompiledVirtualSchema schema : context.compiledModel().schemas()) {
            SchemaPlus runtimeSchema = root.add(schema.name(), new org.apache.calcite.schema.impl.AbstractSchema());
            for (CompiledVirtualDatabase.CompiledVirtualTable table : schema.tables()) {
                if (table.avaticaExposed()) {
                    runtimeSchema.add(table.name(), new PublishedVdbTable(table, connectionFactory, querySafetyPolicy));
                }
            }
        }
        if (context.compiledModel().defaultSchema() != null && !context.compiledModel().defaultSchema().isBlank()) {
            connection.setSchema(context.compiledModel().defaultSchema());
        }
        return connection;
    }
}
