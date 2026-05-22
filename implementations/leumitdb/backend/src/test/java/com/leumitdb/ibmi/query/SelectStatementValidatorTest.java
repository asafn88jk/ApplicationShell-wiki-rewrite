package com.leumitdb.ibmi.query;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

class SelectStatementValidatorTest {
    @Test
    void allowsSelectStatementsWithLeadingComments() {
        assertDoesNotThrow(() -> SelectStatementValidator.validate("select * from sysibm.sysdummy1"));
        assertDoesNotThrow(() -> SelectStatementValidator.validate(
                "with x as (select 1 from sysibm.sysdummy1) select * from x"));
        assertDoesNotThrow(() -> SelectStatementValidator.validate(
                "-- safe comment\n/* more */ select ';' as literal from sysibm.sysdummy1"));
    }

    @Test
    void rejectsNonSelectStatements() {
        assertThatThrownBy(() -> SelectStatementValidator.validate("delete from mylib.myfile"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only SELECT");
        assertThatThrownBy(() -> SelectStatementValidator.validate("update mylib.myfile set a = 1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only SELECT");
        assertThatThrownBy(() -> SelectStatementValidator.validate("selection from mylib.myfile"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only SELECT");
    }

    @Test
    void rejectsMultipleStatementsAndBlankSql() {
        assertThatThrownBy(() -> SelectStatementValidator.validate(
                        "select * from sysibm.sysdummy1; select * from sysibm.sysdummy1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Multiple statements");
        assertThatThrownBy(() -> SelectStatementValidator.validate("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void allowsSingleTrailingTerminatorButRejectsReadOnlyBypasses() {
        assertDoesNotThrow(() -> SelectStatementValidator.validate("select * from sysibm.sysdummy1;"));

        assertThatThrownBy(() -> SelectStatementValidator.validate(
                        "with changed as (delete from mylib.myfile) select * from changed"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("read-only SELECT");
        assertThatThrownBy(() -> SelectStatementValidator.validate("select * from mylib.myfile for update"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("read-only SELECT");
        assertThatThrownBy(() -> SelectStatementValidator.validate("select * from sysibm.sysdummy1;;"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Multiple statements");
    }

    @Test
    void rejectsUnterminatedLeadingBlockComment() {
        assertThatThrownBy(() -> SelectStatementValidator.validate("/* unfinished select * from sysibm.sysdummy1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unterminated SQL comment");
    }
}
