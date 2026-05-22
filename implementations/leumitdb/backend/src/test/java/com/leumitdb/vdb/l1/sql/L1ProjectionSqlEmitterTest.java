package com.leumitdb.vdb.l1.sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.leumitdb.vdb.l1.model.L1FieldSelectionReason;
import com.leumitdb.vdb.l1.model.L1FieldSourceRef;
import com.leumitdb.vdb.l1.model.L1ProjectionDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionFieldDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionKind;
import com.leumitdb.vdb.l1.model.L1ProjectionSourceRef;
import com.leumitdb.vdb.l1.model.L1SourceKind;
import com.leumitdb.vdb.l1.model.L1SourceUsage;
import com.leumitdb.vdb.l1.model.L1SqlArtifact;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class L1ProjectionSqlEmitterTest {
    private static final Instant NOW = Instant.parse("2026-05-22T00:00:00Z");
    private final L1ProjectionSqlEmitter emitter = new L1ProjectionSqlEmitter();
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void emitsDeterministicCreateViewSqlForSimpleSourceBackedFields() {
        L1ProjectionDefinition definition = definition(List.of(
                sourceField("claim-id", "CLAIM_ID", "INTEGER", "CLAIMID", 1),
                sourceField("amount", "AMOUNT", "DECIMAL(11,2)", "AMOUNT", 2)));

        L1SqlArtifact artifact = emitter.emit(definition, clock);

        assertThat(artifact.generatedAt()).isEqualTo("2026-05-22T00:00:00Z");
        assertThat(artifact.sql()).isEqualTo("""
                CREATE VIEW CLAIMS_L1 AS
                SELECT
                    CLAIMS.CLAIMID AS CLAIM_ID,
                    CLAIMS.AMOUNT AS AMOUNT
                FROM APP.CLAIMS""");
    }

    @Test
    void refusesToEmitProjectionWithNoFields() {
        L1ProjectionDefinition definition = definition(List.of());

        assertThatThrownBy(() -> emitter.emit(definition, clock))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one field");
    }

    @Test
    void refusesInvalidPublicationIdentifier() {
        L1ProjectionDefinition definition = new L1ProjectionDefinition(
                "l1-claims",
                "Claims",
                null,
                "SELECT",
                L1ProjectionKind.PF_ENTITY,
                List.of(source()),
                List.of(sourceField("claim-id", "CLAIM_ID", "INTEGER", "CLAIMID", 1)),
                NOW,
                NOW);

        assertThatThrownBy(() -> emitter.emit(definition, clock))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("publicationName");
    }

    private static L1ProjectionDefinition definition(List<L1ProjectionFieldDefinition> fields) {
        return new L1ProjectionDefinition(
                "l1-claims",
                "Claims",
                "Claims L1 projection",
                "CLAIMS_L1",
                L1ProjectionKind.PF_ENTITY,
                List.of(source()),
                fields,
                NOW,
                NOW);
    }

    private static L1ProjectionSourceRef source() {
        return new L1ProjectionSourceRef(
                "src-claims",
                "ibmi-object://APP/CLAIMS#PF",
                L1SourceKind.PF,
                L1SourceUsage.PRIMARY_PF,
                null,
                null,
                "snapshot-1",
                "APP",
                "CLAIMS",
                "APP",
                "CLAIMS",
                null,
                "CLAIMSR",
                null);
    }

    private static L1ProjectionFieldDefinition sourceField(
            String fieldId,
            String publicationColumnName,
            String calciteType,
            String systemFieldName,
            int ordinalPosition) {
        return new L1ProjectionFieldDefinition(
                fieldId,
                publicationColumnName,
                publicationColumnName,
                calciteType,
                null,
                true,
                List.of(new L1FieldSourceRef("src-claims", systemFieldName, systemFieldName, ordinalPosition, null)),
                null,
                L1FieldSelectionReason.USER_SELECTED);
    }
}
