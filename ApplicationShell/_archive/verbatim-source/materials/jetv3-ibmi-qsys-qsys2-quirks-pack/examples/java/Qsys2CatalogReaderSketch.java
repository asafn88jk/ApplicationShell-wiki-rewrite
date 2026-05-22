package com.jet.v3.ibmi.examples;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Reference sketch: retrieve QSYS2 catalog facts without making them canonical DDS truth.
 * Production JETv3 code should map rows into L0 fact DTOs with provenance.
 */
public final class Qsys2CatalogReaderSketch {
  private final Connection connection;

  public Qsys2CatalogReaderSketch(Connection connection) {
    this.connection = connection;
  }

  public List<Qsys2ColumnFact> readColumns(String systemLibrary, String systemFile) throws SQLException {
    String sql =
        "select table_schema, " +
        "       table_name, " +
        "       system_table_schema, " +
        "       system_table_name, " +
        "       column_name, " +
        "       system_column_name, " +
        "       ordinal_position, " +
        "       data_type, " +
        "       length, " +
        "       numeric_precision, " +
        "       numeric_scale, " +
        "       ccsid " +
        "from qsys2.syscolumns2 " +
        "where system_table_schema = ? " +
        "  and system_table_name = ? " +
        "order by ordinal_position";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, systemLibrary);
      ps.setString(2, systemFile);
      try (ResultSet rs = ps.executeQuery()) {
        List<Qsys2ColumnFact> out = new ArrayList<>();
        while (rs.next()) {
          out.add(new Qsys2ColumnFact(
              rs.getString("SYSTEM_TABLE_SCHEMA"),
              rs.getString("SYSTEM_TABLE_NAME"),
              rs.getInt("ORDINAL_POSITION"),
              rs.getString("SYSTEM_COLUMN_NAME"),
              rs.getString("COLUMN_NAME"),
              rs.getString("DATA_TYPE"),
              rs.getInt("LENGTH"),
              rs.getObject("NUMERIC_SCALE") == null ? null : rs.getInt("NUMERIC_SCALE"),
              rs.getObject("CCSID") == null ? null : rs.getInt("CCSID"),
              "QSYS2.SYSCOLUMNS2"
          ));
        }
        return out;
      }
    }
  }

  public record Qsys2ColumnFact(
      String systemLibrary,
      String systemFile,
      int ordinal,
      String systemColumnName,
      String sqlColumnName,
      String sqlDataType,
      int length,
      Integer numericScale,
      Integer ccsid,
      String sourceSurface
  ) {}
}
