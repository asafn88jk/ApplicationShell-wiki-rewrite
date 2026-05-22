package com.leumitdb.ibmi.metadata.type;

import java.util.Locale;

public final class IbmiDdsSqlTypeMapper {

    public IbmiSqlType toSqlType(IbmiDdsType dds) {
        if (dds == null || dds.typeCode() == null || dds.typeCode().isBlank()) {
            return IbmiSqlType.unsupported("DDS type is required.");
        }

        String typeCode = dds.typeCode().trim().toUpperCase(Locale.ROOT);
        int length = positive(dds.length(), 0);
        int scale = nonNegative(dds.scale());

        return switch (typeCode) {
            case "P" -> decimal("DECIMAL", length, scale);
            case "S" -> decimal("NUMERIC", length, scale);
            case "A" -> character(dds);
            case "B" -> binaryNumeric(length, scale);
            case "F" -> floating(length);
            case "L" -> IbmiSqlType.mapped("DATE");
            case "T" -> IbmiSqlType.mapped("TIME");
            case "Z" -> IbmiSqlType.mapped("TIMESTAMP");
            case "H" -> binaryData(dds);
            case "G", "J", "E", "O" -> graphic(dds);
            default -> IbmiSqlType.unsupported("Unsupported DDS type code: " + typeCode);
        };
    }

    private static IbmiSqlType decimal(String sqlName, int length, int scale) {
        if (length <= 0) {
            return IbmiSqlType.unsupported(sqlName + " requires positive DDS length.");
        }
        return IbmiSqlType.mapped(sqlName + "(" + length + "," + scale + ")");
    }

    private static IbmiSqlType character(IbmiDdsType dds) {
        int length = positive(dds.length(), 0);
        if (length <= 0) {
            return IbmiSqlType.unsupported("DDS A field requires positive length.");
        }
        return dds.variableLength()
                ? IbmiSqlType.mapped("VARCHAR(" + length + ")")
                : IbmiSqlType.mapped("CHAR(" + length + ")");
    }

    private static IbmiSqlType binaryNumeric(int length, int scale) {
        if (scale != 0) {
            return IbmiSqlType.unsupported("DDS binary field with nonzero scale requires explicit L1 transform.");
        }
        if (length <= 4) {
            return IbmiSqlType.mapped("SMALLINT");
        }
        if (length <= 9) {
            return IbmiSqlType.mapped("INTEGER");
        }
        if (length <= 18) {
            return IbmiSqlType.mapped("BIGINT");
        }
        return IbmiSqlType.unsupported("DDS binary length exceeds BIGINT range: " + length);
    }

    private static IbmiSqlType floating(int length) {
        if (length <= 4) {
            return IbmiSqlType.mapped("REAL");
        }
        return IbmiSqlType.mapped("DOUBLE");
    }

    private static IbmiSqlType binaryData(IbmiDdsType dds) {
        int bytes = positive(dds.bytes(), positive(dds.length(), 0));
        if (bytes <= 0) {
            return IbmiSqlType.unsupported("DDS H field requires positive byte length.");
        }
        return IbmiSqlType.mapped("VARBINARY(" + bytes + ")");
    }

    private static IbmiSqlType graphic(IbmiDdsType dds) {
        int length = positive(dds.length(), 0);
        if (length <= 0) {
            return IbmiSqlType.unsupported("DDS graphic field requires positive length.");
        }
        return IbmiSqlType.mapped("VARCHAR(" + length + ")");
    }

    private static int positive(Integer value, int fallback) {
        return value == null || value <= 0 ? fallback : value;
    }

    private static int nonNegative(Integer value) {
        return value == null || value < 0 ? 0 : value;
    }
}
