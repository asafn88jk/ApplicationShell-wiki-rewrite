package com.leumitdb.ibmi.metadata.type;

public record IbmiField(
        String fieldName,
        int ordinalPosition,
        String columnText,
        String aliasName,
        String headingText,
        boolean keyField,
        boolean nullable,
        boolean variableLength,
        Integer ccsid,
        IbmiDdsType ddsType,
        IbmiSqlType sqlType) {

    public IbmiField {
        fieldName = fieldName == null ? "" : fieldName.trim().toUpperCase();
        columnText = normalizeText(columnText);
        aliasName = normalizeText(aliasName);
        headingText = normalizeText(headingText);
        if (ddsType != null && ddsType.variableLength() != variableLength) {
            ddsType = ddsType.withVariableLength(variableLength);
        }
    }

    private static String normalizeText(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
