package com.leumitdb.sqlview.commands;

import com.leumitdb.commands.*;
import com.leumitdb.sqlview.SqlViewService;
import org.springframework.stereotype.Component;

final class SqlViewApplyCommandHandlers {
    private SqlViewApplyCommandHandlers() {}
    abstract static class Base implements SemanticApplyCommandHandler<SqlViewCommandPayload> {
        final SqlViewService service;
        Base(SqlViewService service) { this.service = service; }
        public Class<SqlViewCommandPayload> payloadType() { return SqlViewCommandPayload.class; }
        public SemanticValidationPlan semanticValidationPlan() { return SqlViewCommandSupport.plan(); }
    }
    @Component static class Create extends Base { Create(SqlViewService s) { super(s); } public String commandId() { return "commands.ibmi.sqlView.create"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return SqlViewCommandSupport.mutationResult(p.databaseId(), "SQL view created.", "sqlViewCreate", service.create(p.databaseId(), p.schemaName(), p.viewName(), p.sql())); }}
    @Component static class Save extends Base { Save(SqlViewService s) { super(s); } public String commandId() { return "commands.ibmi.sqlView.save"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return SqlViewCommandSupport.mutationResult(p.databaseId(), "SQL view saved.", "sqlViewSave", service.save(p.databaseId(), p.schemaName(), p.viewName(), p.sql())); }}
    @Component static class Rename extends Base { Rename(SqlViewService s) { super(s); } public String commandId() { return "commands.ibmi.sqlView.rename"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return SqlViewCommandSupport.mutationResult(p.databaseId(), "SQL view renamed.", "sqlViewRename", service.rename(p.databaseId(), p.schemaName(), p.viewName(), p.newName())); }}
    @Component static class Move extends Base { Move(SqlViewService s) { super(s); } public String commandId() { return "commands.ibmi.sqlView.moveToSchema"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return SqlViewCommandSupport.mutationResult(p.databaseId(), "SQL view moved.", "sqlViewMove", service.move(p.databaseId(), p.schemaName(), p.viewName(), p.targetSchemaName())); }}
    @Component static class Delete extends Base { Delete(SqlViewService s) { super(s); } public String commandId() { return "commands.ibmi.sqlView.delete"; } public LeumitDbCommandResultEnvelope handle(LeumitDbCommandContext c, LeumitDbCommandRequestEnvelope r, SqlViewCommandPayload p) { return SqlViewCommandSupport.mutationResult(p.databaseId(), "SQL view deleted.", "sqlViewDelete", service.delete(p.databaseId(), p.schemaName(), p.viewName())); }}
}
