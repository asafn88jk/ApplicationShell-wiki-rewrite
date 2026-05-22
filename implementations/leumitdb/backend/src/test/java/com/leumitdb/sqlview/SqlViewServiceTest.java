package com.leumitdb.sqlview;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.leumitdb.vdb.VirtualDatabaseService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SqlViewServiceTest {

    @Test
    void previewWithDatabaseIdDelegatesToRuntimeInsteadOfValidatedOnlyFallback() {
        UUID databaseId = UUID.randomUUID();
        VirtualDatabaseService vdbService = mock(VirtualDatabaseService.class);
        SqlViewRuntimeQueryService runtimeQueryService = mock(SqlViewRuntimeQueryService.class);
        when(runtimeQueryService.preview(databaseId, "select * from CLAIMS", 50)).thenReturn(
                new SqlViewService.SqlViewPreview(
                        "select * from CLAIMS",
                        50,
                        List.of(Map.of("CLAIM_ID", 42)),
                        "executed"));
        SqlViewService service = new SqlViewService(vdbService, runtimeQueryService);

        SqlViewService.SqlViewPreview preview = service.preview(databaseId, "select * from CLAIMS", 50);

        verify(runtimeQueryService).preview(databaseId, "select * from CLAIMS", 50);
        verifyNoInteractions(vdbService);
        assertThat(preview.status()).isEqualTo("executed");
        assertThat(preview.status()).isNotEqualTo("validated-not-executed");
        assertThat(preview.rows()).containsExactly(Map.of("CLAIM_ID", 42));
    }
}
