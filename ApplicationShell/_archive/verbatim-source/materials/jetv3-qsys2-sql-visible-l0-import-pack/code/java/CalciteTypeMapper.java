package com.jet.v3.ibmi.calcite.l0.importer;

import java.sql.Types;
import java.util.Locale;

public final class CalciteTypeMapper {
    public CalciteColumnType map(String sourceSqlTypeName, int jdbcType, Integer length, Integer precision, Integer scale) {
        String normalized = sourceSqlTypeName == null ? "" : sourceSqlTypeName.toUpperCase(Locale.ROOT);

        return switch (jdbcType) {
            case Types.CHAR -> new CalciteColumnType("CHAR", length, precision, scale, false);
            case Types.VARCHAR, Types.LONGVARCHAR -> new CalciteColumnType("VARCHAR", length, precision, scale, false);
            case Types.CLOB, Types.NCLOB -> new CalciteColumnType("VARCHAR", length, precision, scale, true);
            case Types.BINARY -> new CalciteColumnType("BINARY", length, precision, scale, false);
            case Types.VARBINARY, Types.LONGVARBINARY -> new CalciteColumnType("VARBINARY", length, precision, scale, false);
            case Types.BLOB -> new CalciteColumnType("VARBINARY", length, precision, scale, true);
            case Types.DECIMAL, Types.NUMERIC -> new CalciteColumnType("DECIMAL", length, precision, scale, false);
            case Types.SMALLINT -> new CalciteColumnType("SMALLINT", length, precision, scale, false);
            case Types.INTEGER -> new CalciteColumnType("INTEGER", length, precision, scale, false);
            case Types.BIGINT -> new CalciteColumnType("BIGINT", length, precision, scale, false);
            case Types.FLOAT, Types.REAL -> new CalciteColumnType("REAL", length, precision, scale, false);
            case Types.DOUBLE -> new CalciteColumnType("DOUBLE", length, precision, scale, false);
            case Types.DATE -> new CalciteColumnType("DATE", length, precision, scale, false);
            case Types.TIME -> new CalciteColumnType("TIME", length, precision, scale, false);
            case Types.TIMESTAMP, -101, -102 -> new CalciteColumnType("TIMESTAMP", length, precision, scale, false);
            case Types.BOOLEAN, Types.BIT -> new CalciteColumnType("BOOLEAN", length, precision, scale, false);
            case Types.SQLXML -> new CalciteColumnType("VARCHAR", length, precision, scale, true);
            default -> mapBySourceTypeName(normalized, length, precision, scale);
        };
    }

    private CalciteColumnType mapBySourceTypeName(String typeName, Integer length, Integer precision, Integer scale) {
        return switch (typeName) {
            case "CLOB", "DBCLOB" -> new CalciteColumnType("VARCHAR", length, precision, scale, true);
            case "BLOB" -> new CalciteColumnType("VARBINARY", length, precision, scale, true);
            case "XML" -> new CalciteColumnType("VARCHAR", length, precision, scale, true);
            case "DECFLOAT" -> new CalciteColumnType("DOUBLE", length, precision, scale, false);
            case "BOOLEAN" -> new CalciteColumnType("BOOLEAN", length, precision, scale, false);
            case "ROWID" -> new CalciteColumnType("VARBINARY", length, precision, scale, false);
            default -> new CalciteColumnType("ANY", length, precision, scale, false);
        };
    }

    public record CalciteColumnType(
            String calciteTypeName,
            Integer length,
            Integer precision,
            Integer scale,
            boolean largeObject
    ) {}
}
