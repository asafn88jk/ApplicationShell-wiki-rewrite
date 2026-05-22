package com.leumitdb.sqlview.commands;

import com.leumitdb.commands.*;
import com.leumitdb.sqlview.SqlViewService;
import com.leumitdb.vdb.VirtualDatabaseService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

final class SqlViewPreviewCommandHandlers {
    private SqlViewPreviewCommandHandlers() {}
    abstract static class Base implements SemanticApplyCommandHandler<SqlViewCommandPayload> {
        final SqlViewService sqlViewService;
        final VirtualDatabaseService virtualDatabaseService;
        Base(SqlViewService sqlViewService, VirtualDatabaseService virtualDatabaseService) {
            this.sqlViewService = sqlViewService;
            this.virtualDatabaseService = virtualDatabaseService;
        }
        public Class<SqlViewCommandPayload> payloadType() { return SqlViewCommandPayload.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SqlViewCommandSupport.plan(); }
    }
    @Component static class Validate extends Base { Validate(SqlViewService s, VirtualDatabaseService v) { super(s, v); } public String commandId() { return "commands.ibmi.sqlView.validate"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return SqlViewCommandSupport.validate(virtualDatabaseService, p, "SQL view validation completed."); }}
    @Component static class Explain extends Base { Explain(SqlViewService s, VirtualDatabaseService v) { super(s, v); } public String commandId() { return "commands.ibmi.sqlView.explain"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return CommandResultFactory.previewed(List.of()).message("SQL view explain prepared.").panel(Map.of("type", "sqlViewExplain", "result", sqlViewService.explain(p.databaseId(), p.sql()))).build(); }}
    @Component static class PreviewQuery extends Base { PreviewQuery(SqlViewService s, VirtualDatabaseService v) { super(s, v); } public String commandId() { return "commands.ibmi.sqlView.previewQuery"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return CommandResultFactory.previewed(List.of()).message("SQL query preview prepared.").panel(Map.of("type", "sqlViewPreviewQuery", "result", sqlViewService.preview(p.databaseId(), p.sql(), null))).build(); }}
    @Component static class OpenDefinition extends Base { OpenDefinition(SqlViewService s, VirtualDatabaseService v) { super(s, v); } public String commandId() { return "commands.ibmi.sqlView.openDefinition"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { var definition = sqlViewService.openDefinition(p.databaseId(), p.schemaName(), p.viewName()); return CommandResultFactory.previewed(List.of()).message("SQL definition opened.").focus(Map.of("type", "sqlView", "databaseId", definition.databaseId().toString(), "schemaName", definition.schemaName(), "viewName", definition.viewName())).panel(Map.of("type", "sqlViewDefinition", "definition", definition)).build(); }}
}
