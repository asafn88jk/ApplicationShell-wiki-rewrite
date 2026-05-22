package com.leumitdb.ibmi.runtime;

import com.leumitdb.ibmi.jdbc.IbmiJdbcUrlBuilder;
import com.leumitdb.ibmi.jdbc.Jt400JdbcProperties;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import javax.net.ssl.SSLException;
import org.springframework.stereotype.Component;

@Component
public class Jt400RuntimeConnectionTester implements IbmiRuntimeConnectionTester {

    private static final String DRIVER_CLASS = "com.ibm.as400.access.AS400JDBCDriver";
    private static final int VALIDATION_TIMEOUT_SECONDS = 10;

    private final RuntimeJdbcConnectionOpener connectionOpener;

    public Jt400RuntimeConnectionTester() {
        this(Jt400RuntimeConnectionTester::openWithDriverManager);
    }

    Jt400RuntimeConnectionTester(RuntimeJdbcConnectionOpener connectionOpener) {
        this.connectionOpener = connectionOpener;
    }

    @Override
    public void test(IbmiRuntimeConnectionSpec spec) {
        check(spec);
    }

    @Override
    public RuntimeConnectionCheckOutput check(IbmiRuntimeConnectionSpec spec) {
        Instant startedAt = Instant.now();
        Properties properties = jdbcProperties(spec);
        String effectiveJdbcUrl = jdbcUrl(spec);
        try (Connection connection = connectionOpener.open(spec, properties)) {
            if (!connection.isValid(VALIDATION_TIMEOUT_SECONDS)) {
                throw IbmiRuntimeConnectionException.validationFailed();
            }
            Instant finishedAt = Instant.now();
            return new RuntimeConnectionCheckOutput(
                    List.of(
                            step("driver-load", ConnectionCheckStatus.SUCCEEDED, "JT400 JDBC driver loaded", startedAt, startedAt),
                            step("jdbc-open", ConnectionCheckStatus.SUCCEEDED, "JDBC connection opened", startedAt, finishedAt),
                            step("validation", ConnectionCheckStatus.SUCCEEDED, "JDBC validation succeeded", startedAt, finishedAt),
                            step("close", ConnectionCheckStatus.SUCCEEDED, "JDBC connection closed", finishedAt, finishedAt)),
                    List.of(new ConnectionCheckLogEntry(
                            UUID.randomUUID().toString(),
                            "success",
                            "jt400",
                            "JT400 JDBC validation succeeded for " + effectiveJdbcUrl,
                            finishedAt,
                            true)),
                    effectiveJdbcUrl,
                    RuntimeConnectionCheckRedaction.redactProperties(toMap(properties)),
                    Duration.between(startedAt, finishedAt).toMillis());
        } catch (IbmiRuntimeConnectionException exception) {
            throw exception;
        } catch (ClassNotFoundException exception) {
            throw IbmiRuntimeConnectionException.internalError();
        } catch (SQLException exception) {
            throw classify(exception);
        } catch (RuntimeException exception) {
            throw classify(exception);
        }
    }

    private static ConnectionCheckStep step(
            String phase,
            ConnectionCheckStatus status,
            String message,
            Instant startedAt,
            Instant finishedAt) {
        return new ConnectionCheckStep(
                phase,
                status,
                message,
                startedAt,
                finishedAt,
                Math.max(0, Duration.between(startedAt, finishedAt).toMillis()));
    }

    private static Map<String, String> toMap(Properties properties) {
        return properties.stringPropertyNames().stream()
                .collect(java.util.stream.Collectors.toMap(name -> name, properties::getProperty));
    }

    private static Connection openWithDriverManager(IbmiRuntimeConnectionSpec spec, Properties properties)
            throws SQLException, ClassNotFoundException {
        Class.forName(DRIVER_CLASS);
        return DriverManager.getConnection(jdbcUrl(spec), properties);
    }

    private static Properties jdbcProperties(IbmiRuntimeConnectionSpec spec) {
        return Jt400JdbcProperties.readOnlySql(spec.ibmiUsername(), spec.ibmiPassword(), spec.tlsEnabled());
    }

    private static String jdbcUrl(IbmiRuntimeConnectionSpec spec) {
        return IbmiJdbcUrlBuilder.effectiveAs400Url(spec.host(), spec.port(), spec.defaultSchema());
    }

    private static IbmiRuntimeConnectionException classify(Throwable exception) {
        if (exception instanceof SQLTimeoutException || containsText(exception, "timeout", "timed out")) {
            return IbmiRuntimeConnectionException.timeout("IBM i connection timed out");
        }
        if (hasCause(exception, SSLException.class) || containsText(exception, "ssl", "tls", "handshake", "certificate")) {
            return IbmiRuntimeConnectionException.tlsFailed();
        }
        if (containsClassName(exception, "AS400SecurityException")
                || containsText(exception, "password", "signon", "sign-on", "not authorized", "authentication")) {
            return IbmiRuntimeConnectionException.authFailed();
        }
        return IbmiRuntimeConnectionException.unreachable("IBM i connection failed. Root cause: " + safeDiagnostic(exception));
    }

    private static String safeDiagnostic(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        String message = current.getMessage();
        if (message == null || message.isBlank()) {
            message = throwable.getMessage();
        }
        String diagnostic = current.getClass().getSimpleName() + (message == null || message.isBlank() ? "" : ": " + message);
        if (current instanceof SQLException sqlException) {
            diagnostic += " (SQLState=" + sqlException.getSQLState() + ", vendorCode=" + sqlException.getErrorCode() + ")";
        }
        diagnostic = RuntimeConnectionCheckRedaction.redactSecrets(diagnostic).replaceAll("\\s+", " ").trim();
        return diagnostic.length() > 360 ? diagnostic.substring(0, 360) + "..." : diagnostic;
    }

    private static boolean hasCause(Throwable throwable, Class<? extends Throwable> causeType) {
        Throwable current = throwable;
        while (current != null) {
            if (causeType.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static boolean containsClassName(Throwable throwable, String className) {
        Throwable current = throwable;
        while (current != null) {
            if (current.getClass().getName().contains(className)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static boolean containsText(Throwable throwable, String... needles) {
        Throwable current = throwable;
        while (current != null) {
            String text = String.valueOf(current.getMessage()).toLowerCase();
            for (String needle : needles) {
                if (text.contains(needle)) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }
}

@FunctionalInterface
interface RuntimeJdbcConnectionOpener {
    Connection open(IbmiRuntimeConnectionSpec spec, Properties properties) throws SQLException, ClassNotFoundException;
}
