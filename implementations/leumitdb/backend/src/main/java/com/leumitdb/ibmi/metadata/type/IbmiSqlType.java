package com.leumitdb.ibmi.metadata.type;

import java.util.List;

public record IbmiSqlType(
        String type,
        String mappingSource,
        String confidence,
        List<String> warnings) {

    public IbmiSqlType {
        type = type == null || type.isBlank() ? "UNSUPPORTED" : type.trim();
        mappingSource = mappingSource == null || mappingSource.isBlank() ? "DDS_SQL_MAPPING" : mappingSource.trim();
        confidence = confidence == null || confidence.isBlank() ? "HIGH" : confidence.trim();
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
    }

    public static IbmiSqlType mapped(String type) {
        return new IbmiSqlType(type, "DDS_SQL_MAPPING", "HIGH", List.of());
    }

    public static IbmiSqlType unsupported(String reason) {
        return new IbmiSqlType("UNSUPPORTED", "DDS_SQL_MAPPING", "HIGH", List.of(reason));
    }
}
