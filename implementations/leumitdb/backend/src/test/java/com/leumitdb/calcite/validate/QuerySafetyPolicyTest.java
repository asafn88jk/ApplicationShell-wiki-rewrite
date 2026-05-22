package com.leumitdb.calcite.validate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class QuerySafetyPolicyTest {
    private final QuerySafetyPolicy policy = new QuerySafetyPolicy();

    @Test
    void allowsSingleReadOnlySelectAndWithQueries() {
        assertThat(policy.enforce(" select * from META.OBJECTS; ", 100, 30).sql())
                .isEqualTo("select * from META.OBJECTS");

        var safe = policy.enforce("with objects as (select * from META.OBJECTS) select * from objects", 100, 30);

        assertThat(safe.sql()).isEqualTo("with objects as (select * from META.OBJECTS) select * from objects");
        assertThat(safe.maxRows()).isEqualTo(100);
        assertThat(safe.timeoutSeconds()).isEqualTo(30);
    }

    @Test
    void rejectsDmlStatements() {
        List<String> dml = List.of(
                "insert into META.OBJECTS values (1)",
                "update META.OBJECTS set NAME = 'x'",
                "delete from META.OBJECTS",
                "merge into META.OBJECTS using SRC on ID = SRC.ID when matched then update set NAME = SRC.NAME");

        assertThat(dml).allSatisfy(sql -> assertThatThrownBy(() -> policy.enforce(sql, 100, 30))
                .isInstanceOf(QuerySafetyException.class)
                .satisfies(throwable -> assertThat(((QuerySafetyException) throwable).diagnostics())
                        .extracting(QuerySafetyPolicy.Diagnostic::code)
                        .contains("SQL_NOT_READ_ONLY")));
    }

    @Test
    void rejectsDdlAndUtilityStatements() {
        List<String> ddlOrUtility = List.of(
                "create table META.X (ID integer)",
                "alter table META.X add column NAME varchar(20)",
                "drop table META.X",
                "truncate table META.X",
                "grant select on META.X to USER1",
                "call SOME_PROC()",
                "explain plan for select * from META.OBJECTS",
                "values (1)");

        assertThat(ddlOrUtility).allSatisfy(sql -> assertThatThrownBy(() -> policy.enforce(sql, 100, 30))
                .isInstanceOf(QuerySafetyException.class)
                .satisfies(throwable -> assertThat(((QuerySafetyException) throwable).diagnostics())
                        .extracting(QuerySafetyPolicy.Diagnostic::code)
                        .contains("SQL_NOT_READ_ONLY")));
    }

    @Test
    void rejectsMultipleStatements() {
        assertThatThrownBy(() -> policy.enforce("select * from META.OBJECTS; select * from META.FIELDS", 100, 30))
                .isInstanceOf(QuerySafetyException.class)
                .satisfies(throwable -> assertThat(((QuerySafetyException) throwable).diagnostics())
                        .extracting(QuerySafetyPolicy.Diagnostic::code)
                        .contains("SQL_MULTIPLE_STATEMENTS"));
        assertThatThrownBy(() -> policy.enforce("select * from META.OBJECTS;;", 100, 30))
                .isInstanceOf(QuerySafetyException.class)
                .satisfies(throwable -> assertThat(((QuerySafetyException) throwable).diagnostics())
                        .extracting(QuerySafetyPolicy.Diagnostic::code)
                        .contains("SQL_MULTIPLE_STATEMENTS"));
    }

    @Test
    void rejectsReadLocksEvenWhenParserAcceptsSelect() {
        assertThatThrownBy(() -> policy.enforce("select * from META.OBJECTS for update", 100, 30))
                .isInstanceOf(QuerySafetyException.class)
                .satisfies(throwable -> assertThat(((QuerySafetyException) throwable).diagnostics())
                        .extracting(QuerySafetyPolicy.Diagnostic::code)
                        .contains("SQL_NOT_READ_ONLY"));
    }

    @Test
    void doesNotTreatSemicolonsInLiteralsOrCommentsAsStatementSeparators() {
        var safe = policy.enforce("select ';' as SEMI -- another ;\nfrom META.OBJECTS", 100, 30);

        assertThat(safe.sql()).isEqualTo("select ';' as SEMI -- another ;\nfrom META.OBJECTS");
    }

    @Test
    void rejectsDmlInsideCteWhenParserOrFallbackCanSeeIt() {
        assertThatThrownBy(() ->
                        policy.enforce("with changed as (delete from META.OBJECTS) select * from changed", 100, 30))
                .isInstanceOf(QuerySafetyException.class)
                .satisfies(throwable -> assertThat(((QuerySafetyException) throwable).diagnostics())
                        .extracting(QuerySafetyPolicy.Diagnostic::code)
                        .contains("SQL_NOT_READ_ONLY"));
    }

    @Test
    void clampsLimitsForReadOnlySelect() {
        var safe = policy.enforce("select * from META.OBJECTS", 10000, 999);

        assertThat(safe.maxRows()).isEqualTo(QuerySafetyPolicy.MAX_MAX_ROWS);
        assertThat(safe.timeoutSeconds()).isEqualTo(QuerySafetyPolicy.MAX_TIMEOUT_SECONDS);
    }

    @Test
    void usesDefaultLimitsWhenRequestedLimitsAreMissingOrInvalid() {
        var safe = policy.enforce("select * from META.OBJECTS", 0, null);

        assertThat(safe.maxRows()).isEqualTo(QuerySafetyPolicy.DEFAULT_MAX_ROWS);
        assertThat(safe.timeoutSeconds()).isEqualTo(QuerySafetyPolicy.DEFAULT_TIMEOUT_SECONDS);
    }

    @Test
    void rejectsBlankSqlWithDiagnosticBackedExceptionMessage() {
        assertThatThrownBy(() -> policy.enforce("   ", 100, 30))
                .isInstanceOf(QuerySafetyException.class)
                .hasMessage("SQL text is required.")
                .satisfies(throwable -> assertThat(((QuerySafetyException) throwable).diagnostics())
                        .extracting(QuerySafetyPolicy.Diagnostic::code)
                        .containsExactly("SQL_EMPTY"));
    }

    @Test
    void sanitizesSensitiveRuntimeErrors() {
        String sanitized = policy.sanitizeError(new RuntimeException(
                "failed jdbc:as400://host;user=admin password=secret;"));

        assertThat(sanitized)
                .doesNotContain("admin")
                .doesNotContain("secret")
                .contains("jdbc:****")
                .contains("user=****")
                .contains("password=****");
    }
}
