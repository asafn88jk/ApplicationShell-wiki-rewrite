package com.jet.v3.ibmi.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Reference sketch: preserve DDS and SQL facts separately.
 */
public final class L0MetadataReconcilerSketch {
  public ReconciledField reconcile(DdsFieldFact dds, Qsys2ColumnFact sql) {
    List<String> warnings = new ArrayList<>();

    if (sql != null && !safeEquals(dds.systemField(), sql.systemColumnName())) {
      warnings.add("SYSTEM_FIELD_NAME_MISMATCH");
    }

    if (sql != null && dds.ccsid() != null && sql.ccsid() != null && !dds.ccsid().equals(sql.ccsid())) {
      warnings.add("CCSID_MISMATCH");
    }

    return new ReconciledField(
        dds.systemLibrary(),
        dds.systemFile(),
        dds.recordFormat(),
        dds.ordinal(),
        dds.systemField(),
        sql == null ? dds.systemField() : sql.sqlColumnName(),
        dds.ddsType(),
        dds.length(),
        dds.scale(),
        sql == null ? null : sql.sqlDataType(),
        dds.jt400ConverterType(),
        dds.ccsid(),
        Map.of(
            "canonicalRecordSource", dds.sourceSurface(),
            "sqlCatalogSource", sql == null ? "missing" : sql.sourceSurface()
        ),
        warnings
    );
  }

  private static boolean safeEquals(String a, String b) {
    return a == null ? b == null : a.equals(b);
  }

  public record DdsFieldFact(
      String systemLibrary,
      String systemFile,
      String recordFormat,
      int ordinal,
      String systemField,
      String ddsType,
      int length,
      Integer scale,
      Integer ccsid,
      String jt400ConverterType,
      String sourceSurface
  ) {}

  public record Qsys2ColumnFact(
      String systemColumnName,
      String sqlColumnName,
      String sqlDataType,
      Integer ccsid,
      String sourceSurface
  ) {}

  public record ReconciledField(
      String systemLibrary,
      String systemFile,
      String recordFormat,
      int ordinal,
      String systemField,
      String sqlField,
      String ddsType,
      int length,
      Integer scale,
      String sqlType,
      String jt400ConverterType,
      Integer ccsid,
      Map<String, String> provenance,
      List<String> reconciliationWarnings
  ) {}
}
