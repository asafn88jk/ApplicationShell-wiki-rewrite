package com.jet.v3.ibmi.examples;

/**
 * Reference-only sketch. Production mapper must preserve precision/scale/nullability/provenance.
 */
public final class CalciteTypeMapperSketch {
  public CalciteType map(L0Field field) {
    return switch (field.ddsType()) {
      case "P" -> new CalciteType("DECIMAL", field.length(), field.scale(), field.nullable());
      case "S" -> new CalciteType("DECIMAL", field.length(), field.scale(), field.nullable());
      case "B" -> mapBinary(field);
      case "F" -> field.length() <= 9
          ? new CalciteType("REAL", null, null, field.nullable())
          : new CalciteType("DOUBLE", null, null, field.nullable());
      case "A" -> new CalciteType("CHAR", field.length(), null, field.nullable());
      case "H" -> new CalciteType("BINARY", field.length(), null, field.nullable());
      case "L" -> new CalciteType("DATE", null, null, field.nullable());
      case "T" -> new CalciteType("TIME", null, null, field.nullable());
      case "Z" -> new CalciteType("TIMESTAMP", null, null, field.nullable());
      default -> new CalciteType("VARCHAR", field.length(), null, true);
    };
  }

  private CalciteType mapBinary(L0Field f) {
    if (f.length() <= 4) return new CalciteType("SMALLINT", null, null, f.nullable());
    if (f.length() <= 9) return new CalciteType("INTEGER", null, null, f.nullable());
    return new CalciteType("BIGINT", null, null, f.nullable());
  }

  public record L0Field(String ddsType, int length, Integer scale, boolean nullable) {}
  public record CalciteType(String typeName, Integer precision, Integer scale, boolean nullable) {}
}
