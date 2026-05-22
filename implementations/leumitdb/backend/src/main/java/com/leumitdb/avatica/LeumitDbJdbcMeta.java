package com.leumitdb.avatica;

import com.leumitdb.calcite.runtime.LeumitDbCalciteRuntimeFactory;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.calcite.avatica.Meta;
import org.apache.calcite.avatica.jdbc.JdbcMeta;
import org.springframework.stereotype.Component;

@Component
public class LeumitDbJdbcMeta extends JdbcMeta {

    private final PublishedVdbConnectionResolver resolver;
    private final LeumitDbCalciteRuntimeFactory runtimeFactory;
    private final AvaticaRequestContextHolder contextHolder;
    private final Map<String, AvaticaRuntimeConnectionContext> connectionContexts = new ConcurrentHashMap<>();
    private final ThreadLocal<AvaticaRuntimeConnectionContext> openingContext = new ThreadLocal<>();

    public LeumitDbJdbcMeta(
            PublishedVdbConnectionResolver resolver,
            LeumitDbCalciteRuntimeFactory runtimeFactory,
            AvaticaRequestContextHolder contextHolder)
            throws SQLException {
        super("jdbc:calcite:");
        this.resolver = resolver;
        this.runtimeFactory = runtimeFactory;
        this.contextHolder = contextHolder;
    }

    @Override
    public void openConnection(Meta.ConnectionHandle ch, Map<String, String> info) {
        AvaticaRuntimeConnectionContext context = resolver.resolve(contextHolder.requireCurrent());
        connectionContexts.put(ch.id, context);
        openingContext.set(context);
        try {
            super.openConnection(ch, info);
        } finally {
            openingContext.remove();
        }
    }

    @Override
    protected Connection createConnection(String id, Properties info) throws SQLException {
        AvaticaRuntimeConnectionContext context = connectionContexts.getOrDefault(id, openingContext.get());
        if (context == null) {
            throw new SQLException("Avatica runtime context was not resolved for connection");
        }
        connectionContexts.put(id, context);
        return runtimeFactory.openConnection(context);
    }

    @Override
    public void closeConnection(Meta.ConnectionHandle ch) {
        try {
            super.closeConnection(ch);
        } finally {
            connectionContexts.remove(ch.id);
        }
    }
}
