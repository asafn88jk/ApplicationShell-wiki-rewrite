package com.leumitdb.vdb.l1.sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class L1ExpressionSqlEmitterTest {
    private final L1ExpressionSqlEmitter emitter = new L1ExpressionSqlEmitter();

    @Test
    void emitsDateFromPartsDeterministically() {
        assertThat(emitter.emit("dateFromParts(YY, MM, DD)")).isEqualTo("""
                CASE
                    WHEN YY IS NULL OR MM IS NULL OR DD IS NULL THEN NULL
                    WHEN YY = 0 OR MM = 0 OR DD = 0 THEN NULL
                    ELSE DATE_FROM_PARTS(YY, MM, DD)
                  END""");
    }

    @Test
    void rejectsUnsupportedExpressionFunction() {
        assertThatThrownBy(() -> emitter.emit("freeformSql(CLAIMID)"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported L1 expression function");
    }
}
