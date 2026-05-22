package com.leumitdb.vdb.l1.validate;

import static org.assertj.core.api.Assertions.assertThat;

import com.leumitdb.vdb.l1.model.L1FieldSelectionReason;
import com.leumitdb.vdb.l1.model.L1FieldSourceRef;
import com.leumitdb.vdb.l1.model.L1ProjectionDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionFieldDefinition;
import com.leumitdb.vdb.l1.model.L1ProjectionKind;
import com.leumitdb.vdb.l1.model.L1ProjectionSourceRef;
import com.leumitdb.vdb.l1.model.L1SourceKind;
import com.leumitdb.vdb.l1.model.L1SourceUsage;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class L1ProjectionValidatorTest {
    private static final Instant NOW = Instant.parse("2026-05-22T00:00:00Z");
    private final L1ProjectionValidator validator = new L1ProjectionValidator();

    @Test
    void acceptsMinimalSourceBackedProjection() {
        L1ValidationReport report = validator.validate(projection(List.of(
                field("claim-id", "CLAIM_ID", "src-claims", "CLAIMID"),
                field("amount", "AMOUNT", "src-claims", "AMOUNT"))));

        assertThat(report.valid()).isTrue();
        assertThat(report.issues()).isEmpty();
    }

    @Test
    void rejectsDuplicatePublicationColumnNamesCaseInsensitively() {
        L1ProjectionDefinition projection = projection(List.of(
                field("claim-id", "CLAIM_ID", "src-claims", "CLAIMID"),
                field("claim-id-copy", "claim_id", "src-claims", "CLAIMID")));

        L1ValidationReport report = validator.validate(projection);

        assertThat(report.valid()).isFalse();
        assertThat(report.issues()).extracting(L1ValidationIssue::code)
                .contains("PROJECTION_DUPLICATE_PUBLICATION_COLUMN_NAME");
    }

    @Test
    void rejectsMissingSourcesAndFields() {
        L1ProjectionDefinition projection = new L1ProjectionDefinition(
                "l1-empty",
                "Empty",
                null,
                "EMPTY_L1",
                L1ProjectionKind.PF_ENTITY,
                List.of(),
                List.of(),
                NOW,
                NOW);

        L1ValidationReport report = validator.validate(projection);

        assertThat(report.valid()).isFalse();
        assertThat(report.issues()).extracting(L1ValidationIssue::code)
                .contains("PROJECTION_SOURCE_REFS_REQUIRED", "PROJECTION_FIELD_REQUIRED");
    }

    @Test
    void rejectsFieldThatReferencesMissingSourceRef() {
        L1ProjectionDefinition projection = projection(List.of(
                field("claim-id", "CLAIM_ID", "src-missing", "CLAIMID")));

        L1ValidationReport report = validator.validate(projection);

        assertThat(report.valid()).isFalse();
        assertThat(report.issues()).extracting(L1ValidationIssue::code)
                .contains("PROJECTION_FIELD_SOURCE_NOT_FOUND");
    }

    private static L1ProjectionDefinition projection(List<L1ProjectionFieldDefinition> fields) {
        return new L1ProjectionDefinition(
                "l1-claims",
                "Claims",
                "Claims L1 projection",
                "CLAIMS_L1",
                L1ProjectionKind.PF_ENTITY,
                List.of(new L1ProjectionSourceRef(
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
                        null)),
                fields,
                NOW,
                NOW);
    }

    private static L1ProjectionFieldDefinition field(
            String fieldId,
            String publicationColumnName,
            String sourceRefId,
            String sourceSystemFieldName) {
        return new L1ProjectionFieldDefinition(
                fieldId,
                publicationColumnName,
                publicationColumnName,
                "INTEGER",
                null,
                false,
                List.of(new L1FieldSourceRef(sourceRefId, sourceSystemFieldName, sourceSystemFieldName, 1, null)),
                null,
                L1FieldSelectionReason.USER_SELECTED);
    }
}
