package com.leumitdb.ibmi.runtime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class Jt400RuntimeConnectionTesterTest {

    @Test
    void runtimeJdbcPropertiesDoNotSendJt400SocketPropertyAliases() throws Exception {
        AtomicReference<Properties> capturedProperties = new AtomicReference<>();
        Connection connection = mock(Connection.class);
        when(connection.isValid(10)).thenReturn(true);
        Jt400RuntimeConnectionTester tester = new Jt400RuntimeConnectionTester((spec, properties) -> {
            capturedProperties.set(properties);
            return connection;
        });

        tester.test(runtimeSpec());

        assertThat(capturedProperties.get())
                .containsEntry("user", "APPUSR")
                .containsEntry("password", "secret")
                .containsEntry("secure", "false")
                .containsEntry("prompt", "false")
                .containsEntry("naming", "sql")
                .containsEntry("access", "read only")
                .doesNotContainKey("login timeout")
                .doesNotContainKey("socket timeout");
    }


    @Test
    void exposesEffectiveJdbcUrlAndOmitsSchemaPathWhenDefaultSchemaIsBlank() throws Exception {
        AtomicReference<IbmiRuntimeConnectionSpec> capturedSpec = new AtomicReference<>();
        Connection connection = mock(Connection.class);
        when(connection.isValid(10)).thenReturn(true);
        Jt400RuntimeConnectionTester tester = new Jt400RuntimeConnectionTester((spec, properties) -> {
            capturedSpec.set(spec);
            return connection;
        });

        RuntimeConnectionCheckOutput output = tester.check(new IbmiRuntimeConnectionSpec(
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                UUID.fromString("00000000-0000-0000-0000-000000000002"),
                "PUB400",
                "pub400.com",
                8471,
                " ",
                false,
                "APPUSR",
                "secret"));

        assertThat(capturedSpec.get().defaultSchema()).isBlank();
        assertThat(output.effectiveJdbcUrl()).isEqualTo("jdbc:as400://pub400.com:8471");
        assertThat(output.logs().getFirst().message()).contains("jdbc:as400://pub400.com:8471");
        assertThat(output.logs().getFirst().message()).doesNotContain("/ ");
    }

    @Test
    void uncheckedJt400DriverFailuresAreMappedToStructuredRuntimeErrors() {
        Jt400RuntimeConnectionTester tester = new Jt400RuntimeConnectionTester((spec, properties) -> {
            throw new RuntimeException("socketProperties: Property was not changed.");
        });

        Throwable thrown = catchThrowable(() -> tester.test(runtimeSpec()));

        assertThat(thrown).isInstanceOf(IbmiRuntimeConnectionException.class);
        IbmiRuntimeConnectionException exception = (IbmiRuntimeConnectionException) thrown;
        assertThat(exception.status()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(exception.errorCode()).isEqualTo(IbmiRuntimeConnectionErrorCode.IBMI_CONNECTION_UNREACHABLE);
        assertThat(exception.getMessage()).contains("IBM i connection failed");
    }

    private static IbmiRuntimeConnectionSpec runtimeSpec() {
        return new IbmiRuntimeConnectionSpec(
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                UUID.fromString("00000000-0000-0000-0000-000000000002"),
                "PUB400",
                "pub400.com",
                8471,
                "ASAFN881",
                false,
                "APPUSR",
                "secret");
    }
}
