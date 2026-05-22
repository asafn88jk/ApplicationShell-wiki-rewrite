package com.leumitdb.ibmi.metadata.type;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class IbmiDdsSqlTypeMapperTest {
    private final IbmiDdsSqlTypeMapper mapper = new IbmiDdsSqlTypeMapper();

    @Test
    void mapsDecimalCharacterTemporalAndBinaryTypes() {
        assertThat(sql("P", 8, 0, null, false)).isEqualTo("DECIMAL(8,0)");
        assertThat(sql("S", 8, 2, null, false)).isEqualTo("NUMERIC(8,2)");
        assertThat(sql("A", 15, null, null, false)).isEqualTo("CHAR(15)");
        assertThat(sql("A", 15, null, null, true)).isEqualTo("VARCHAR(15)");
        assertThat(sql("L", null, null, null, false)).isEqualTo("DATE");
        assertThat(sql("T", null, null, null, false)).isEqualTo("TIME");
        assertThat(sql("Z", null, null, null, false)).isEqualTo("TIMESTAMP");
        assertThat(sql("H", null, null, 12, false)).isEqualTo("VARBINARY(12)");
    }

    @Test
    void mapsTemporalTypesOnlyByExplicitDdsTypeCode() {
        IbmiSqlType dateNamedCharacter = mapper.toSqlType(new IbmiDdsType(
                "A", 8, 0, null, null, null, "ORDER_DATE", false, false, null));
        assertThat(dateNamedCharacter.type()).isEqualTo("CHAR(8)");

        IbmiSqlType temporalLookingUnknown = mapper.toSqlType(new IbmiDdsType(
                "DATE", 8, 0, null, null, null, "DATE 8", false, false, null));
        assertThat(temporalLookingUnknown.type()).isEqualTo("UNSUPPORTED");
        assertThat(temporalLookingUnknown.warnings().getFirst()).contains("Unsupported DDS type code: DATE");
    }

    @Test
    void mapsBinaryNumericByLengthAndRejectsFallbacksThatNeedExplicitTransform() {
        assertThat(sql("B", 4, 0, null, false)).isEqualTo("SMALLINT");
        assertThat(sql("B", 9, 0, null, false)).isEqualTo("INTEGER");
        assertThat(sql("B", 18, 0, null, false)).isEqualTo("BIGINT");

        IbmiSqlType scaledBinary = mapper.toSqlType(new IbmiDdsType(
                "B", 9, 2, null, null, null, "B 9,2", false, false, null));
        assertThat(scaledBinary.type()).isEqualTo("UNSUPPORTED");
        assertThat(scaledBinary.warnings().getFirst()).contains("nonzero scale requires explicit L1 transform");

        IbmiSqlType tooLarge = mapper.toSqlType(new IbmiDdsType(
                "B", 19, 0, null, null, null, "B 19", false, false, null));
        assertThat(tooLarge.type()).isEqualTo("UNSUPPORTED");
        assertThat(tooLarge.warnings().getFirst()).contains("exceeds BIGINT range");
    }

    @Test
    void mapsBinaryDataFromBytesAndFallsBackToLength() {
        assertThat(sql("H", null, null, 12, false)).isEqualTo("VARBINARY(12)");
        assertThat(sql("H", 16, null, null, false)).isEqualTo("VARBINARY(16)");

        IbmiSqlType missingLength = mapper.toSqlType(new IbmiDdsType(
                "H", null, null, null, null, null, "H", false, false, null));
        assertThat(missingLength.type()).isEqualTo("UNSUPPORTED");
        assertThat(missingLength.warnings().getFirst()).contains("positive byte length");
    }

    @Test
    void mapsGraphicAndDbcsFamiliesOnlyWithPositiveLength() {
        for (String typeCode : List.of("G", "J", "E", "O")) {
            assertThat(sql(typeCode, 12, 0, null, false)).isEqualTo("VARCHAR(12)");
            IbmiSqlType missingLength = mapper.toSqlType(new IbmiDdsType(
                    typeCode, null, 0, null, null, null, typeCode, false, false, null));
            assertThat(missingLength.type()).isEqualTo("UNSUPPORTED");
            assertThat(missingLength.warnings().getFirst()).contains("DDS graphic field requires positive length.");
        }
    }

    @Test
    void marksUnsupportedStatesExplicitly() {
        assertThat(mapper.toSqlType(null).type()).isEqualTo("UNSUPPORTED");
        assertThat(mapper.toSqlType(new IbmiDdsType(
                        null, 9, 0, null, null, null, null, false, false, null))
                .warnings().getFirst())
                .contains("DDS type is required");

        IbmiSqlType unknown = mapper.toSqlType(new IbmiDdsType(
                "?", 9, 0, null, null, null, null, false, false, null));
        assertThat(unknown.type()).isEqualTo("UNSUPPORTED");
        assertThat(unknown.warnings().getFirst()).contains("Unsupported DDS type code: ?");
    }

    private String sql(String typeCode, Integer length, Integer scale, Integer bytes, boolean variableLength) {
        return mapper.toSqlType(new IbmiDdsType(
                typeCode,
                length,
                scale,
                bytes,
                null,
                null,
                null,
                variableLength,
                false,
                null)).type();
    }
}
