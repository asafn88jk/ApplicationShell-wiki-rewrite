package com.leumitdb.ibmi.metadata.type;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IbmiSqlTypeMapperTest {
    private final IbmiSqlTypeMapper mapper = new IbmiSqlTypeMapper();

    @Test
    void mapsFieldDdsTypeAndHonorsFieldVariableLengthFlag() {
        IbmiField field = new IbmiField(
                "claim_text",
                1,
                null,
                null,
                null,
                false,
                true,
                true,
                37,
                new IbmiDdsType("A", 40, 0, null, null, null, null, false, false, null),
                null);

        assertThat(field.fieldName()).isEqualTo("CLAIM_TEXT");
        assertThat(mapper.toSqlType(field).type()).isEqualTo("VARCHAR(40)");
    }

    @Test
    void rejectsMissingField() {
        IbmiSqlType result = mapper.toSqlType((IbmiField) null);

        assertThat(result.type()).isEqualTo("UNSUPPORTED");
        assertThat(result.warnings().getFirst()).contains("Field is required");
    }
}
