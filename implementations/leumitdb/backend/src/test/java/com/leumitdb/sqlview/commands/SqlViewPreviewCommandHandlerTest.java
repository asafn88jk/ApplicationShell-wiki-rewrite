package com.leumitdb.sqlview.commands;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.leumitdb.commands.LeumitDbCommandResultEnvelope;
import com.leumitdb.sqlview.SqlViewService;
import com.leumitdb.vdb.VirtualDatabaseService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SqlViewPreviewCommandHandlerTest {

    @Test
    void previewQueryCommandUsesDatabaseRuntimePreviewInsteadOfParseOnlyFallback() {
        UUID databaseId = UUID.randomUUID();
        SqlViewService sqlViewService = mock(SqlViewService.class);
        VirtualDatabaseService virtualDatabaseService = mock(VirtualDatabaseService.class);
        SqlViewCommandPayload payload = new SqlViewCommandPayload(
                databaseId,
                "APP",
                "CLAIM_PREVIEW",
                null,
                null,
                "select * from CLAIM_PREVIEW",
                null);
        when(sqlViewService.preview(databaseId, "select * from CLAIM_PREVIEW", null)).thenReturn(
                new SqlViewService.SqlViewPreview(
                        "select * from CLAIM_PREVIEW",
                        200,
                        List.of(Map.of("CLAIM_ID", 123)),
                        "executed"));

        SqlViewPreviewCommandHandlers.PreviewQuery handler = new SqlViewPreviewCommandHandlers.PreviewQuery(
                sqlViewService,
                virtualDatabaseService);

        LeumitDbCommandResultEnvelope result = handler.handle(null, null, payload);

        verify(sqlViewService).preview(databaseId, "select * from CLAIM_PREVIEW", null);
        assertThat(result.status().name()).isEqualTo("previewed");
        assertThat(result.panel()).containsEntry("type", "sqlViewPreviewQuery");
        Object preview = result.panel().get("result");
        assertThat(preview).isInstanceOf(SqlViewService.SqlViewPreview.class);
        assertThat(((SqlViewService.SqlViewPreview) preview).status()).isEqualTo("executed");
        assertThat(((SqlViewService.SqlViewPreview) preview).status()).isNotEqualTo("validated-not-executed");
        assertThat(((SqlViewService.SqlViewPreview) preview).rows()).containsExactly(Map.of("CLAIM_ID", 123));
    }
}
