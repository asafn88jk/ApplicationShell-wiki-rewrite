package com.leumitdb.ibmi.metadata;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.leumitdb.catalog.DiscoveredRelation;
import com.leumitdb.catalog.MetadataCatalogException;
import com.leumitdb.catalog.MetadataSetInputRow;
import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionState;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class IbmiMetadataImportSourceTest {

    @Test
    void sqlFailureForAnySchemaDoesNotReturnSyntheticShellRelation() throws Exception {
        Jt400MetadataConnectionFactory connectionFactory = mock(Jt400MetadataConnectionFactory.class);
        L0MetadataImportService importService = mock(L0MetadataImportService.class);
        IbmiMetadataImportSource source = new IbmiMetadataImportSource(connectionFactory, importService);
        ActiveRuntimeConnectionState activeRuntime = activeRuntime();
        MetadataSetInputRow input = input("APP", "CLAIMS");
        when(connectionFactory.open(activeRuntime)).thenThrow(new SQLException("host unreachable"));

        assertThatThrownBy(() -> source.discoverRelation(activeRuntime, input))
                .isInstanceOfSatisfying(MetadataCatalogException.class, exception -> {
                    assertThat(exception.status()).isEqualTo(HttpStatus.BAD_GATEWAY);
                    assertThat(exception.errorCode()).isEqualTo("IBM_I_METADATA_DISCOVERY_FAILED");
                    assertThat(exception.getMessage()).contains("IBM i metadata discovery failed");
                });
    }

    @Test
    void importedResultMapsRealDiscoveredMetadata() throws Exception {
        Jt400MetadataConnectionFactory connectionFactory = mock(Jt400MetadataConnectionFactory.class);
        L0MetadataImportService importService = mock(L0MetadataImportService.class);
        IbmiMetadataImportSource source = new IbmiMetadataImportSource(connectionFactory, importService);
        ActiveRuntimeConnectionState activeRuntime = activeRuntime();
        MetadataSetInputRow input = input("APP", "CLAIMS");
        Connection connection = mock(Connection.class);
        DiscoveredMetadata discovered = new DiscoveredMetadata(
                new SqlName("APP", "CLAIMS"),
                "BASE",
                "IBM_I",
                "*FILE",
                "BASE TABLE",
                "TABLE",
                "fingerprint");
        when(connectionFactory.open(activeRuntime)).thenReturn(connection);
        when(importService.importInput(connection, new MetadataInput(input.id(), input.setId(), "APP", "CLAIMS"),
                new ImportOptions(true, false)))
                .thenReturn(L0ImportResult.imported(
                        ImportBranch.BASE_RELATION,
                        UUID.randomUUID(),
                        null,
                        discovered));

        DiscoveredRelation relation = source.discoverRelation(activeRuntime, input);

        assertThat(relation.sqlSchema()).isEqualTo("APP");
        assertThat(relation.sqlName()).isEqualTo("CLAIMS");
        assertThat(relation.sourceKind()).isEqualTo("IBM_I");
    }

    private static ActiveRuntimeConnectionState activeRuntime() {
        Instant now = Instant.parse("2026-05-21T00:00:00Z");
        return new ActiveRuntimeConnectionState(UUID.randomUUID(), UUID.randomUUID(), "prod", now, now);
    }

    private static MetadataSetInputRow input(String sqlSchema, String sqlName) {
        Instant now = Instant.parse("2026-05-21T00:00:00Z");
        return new MetadataSetInputRow(
                UUID.randomUUID(),
                UUID.randomUUID(),
                1,
                sqlSchema,
                sqlName,
                true,
                false,
                "PENDING",
                null,
                null,
                null,
                now);
    }
}
