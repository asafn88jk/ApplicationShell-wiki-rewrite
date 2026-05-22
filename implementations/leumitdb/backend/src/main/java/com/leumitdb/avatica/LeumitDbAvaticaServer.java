package com.leumitdb.avatica;

import java.util.List;
import org.apache.calcite.avatica.remote.Driver;
import org.apache.calcite.avatica.remote.LocalService;
import org.apache.calcite.avatica.remote.Service;
import org.apache.calcite.avatica.server.AvaticaHandler;
import org.apache.calcite.avatica.server.HandlerFactory;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.springframework.stereotype.Component;

@Component
public class LeumitDbAvaticaServer {

    private final LeumitDbAvaticaProperties properties;
    private final LeumitDbJdbcMeta meta;
    private final AvaticaUrlPathParser pathParser;
    private final LeumitDbUserAuthenticator authenticator;
    private final AvaticaRequestContextHolder contextHolder;
    private Server server;
    private ServerConnector connector;

    public LeumitDbAvaticaServer(
            LeumitDbAvaticaProperties properties,
            LeumitDbJdbcMeta meta,
            AvaticaUrlPathParser pathParser,
            LeumitDbUserAuthenticator authenticator,
            AvaticaRequestContextHolder contextHolder) {
        this.properties = properties;
        this.meta = meta;
        this.pathParser = pathParser;
        this.authenticator = authenticator;
        this.contextHolder = contextHolder;
    }

    public synchronized AvaticaStatus start() {
        if (server != null) {
            return status();
        }
        Service service = new LocalService(meta);
        AvaticaHandler avaticaHandler = new HandlerFactory()
                .getHandler(service, Driver.Serialization.PROTOBUF);
        LeumitDbAuthenticatingAvaticaHandler handler = new LeumitDbAuthenticatingAvaticaHandler(
                avaticaHandler,
                pathParser,
                authenticator,
                contextHolder);
        server = new Server();
        connector = new ServerConnector(server);
        connector.setPort(properties.getPort());
        server.addConnector(connector);
        server.setHandler(handler);
        try {
            server.start();
        } catch (Exception exception) {
            throw new IllegalStateException("Avatica server could not start", exception);
        }
        return status();
    }

    public synchronized void stop() {
        if (server != null) {
            try {
                server.stop();
            } catch (Exception exception) {
                throw new IllegalStateException("Avatica server could not stop", exception);
            }
            server = null;
            connector = null;
        }
    }

    public synchronized AvaticaStatus status() {
        boolean running = server != null;
        int port = running && connector != null ? connector.getLocalPort() : properties.getPort();
        return new AvaticaStatus(
                running,
                "http://" + properties.getHost() + ":" + port + "/avatica",
                List.of(),
                List.of());
    }
}
