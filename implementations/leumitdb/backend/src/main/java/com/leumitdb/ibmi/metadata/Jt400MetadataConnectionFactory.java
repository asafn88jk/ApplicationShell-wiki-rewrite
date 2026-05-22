package com.leumitdb.ibmi.metadata;

import com.leumitdb.ibmi.jdbc.IbmiJdbcUrlBuilder;
import com.leumitdb.ibmi.jdbc.Jt400JdbcProperties;
import com.leumitdb.crypto.IbmiPasswordEncryptor;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileRepository;
import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionState;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import org.springframework.stereotype.Component;

@Component
class Jt400MetadataConnectionFactory {

    private static final String DRIVER_CLASS = "com.ibm.as400.access.AS400JDBCDriver";

    private final IbmiConnectionProfileRepository profiles;
    private final IbmiPasswordEncryptor passwordEncryptor;

    Jt400MetadataConnectionFactory(IbmiConnectionProfileRepository profiles, IbmiPasswordEncryptor passwordEncryptor) {
        this.profiles = profiles;
        this.passwordEncryptor = passwordEncryptor;
    }

    Connection open(ActiveRuntimeConnectionState activeRuntime) throws SQLException {
        IbmiConnectionProfile profile = profiles.findByIdAndOwnerUserId(
                        activeRuntime.connectionProfileId(),
                        activeRuntime.userId())
                .orElseThrow(() -> new IllegalStateException("Active IBM i connection profile is unavailable"));
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("JT400 JDBC driver is unavailable", exception);
        }
        String password = passwordEncryptor.decrypt(
                profile.getIbmiPasswordEncrypted(),
                profile.getOwnerUserId(),
                profile.getId());
        Connection connection = DriverManager.getConnection(jdbcUrl(profile), jdbcProperties(profile, password));
        try {
            connection.setReadOnly(true);
        } catch (SQLException ignored) {
            // Some JT400/IBM i combinations do not accept this hint; discovery SQL remains read-only.
        }
        return connection;
    }

    private static Properties jdbcProperties(IbmiConnectionProfile profile, String password) {
        return Jt400JdbcProperties.readOnlySql(profile.getIbmiUsername(), password, profile.isTlsEnabled());
    }

    private static String jdbcUrl(IbmiConnectionProfile profile) {
        return IbmiJdbcUrlBuilder.effectiveAs400Url(
                profile.getHost(),
                profile.derivedPort(),
                profile.getDefaultSchema());
    }
}
