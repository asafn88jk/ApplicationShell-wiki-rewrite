package com.leumitdb.ibmi.metadata.type;

public record IbmiDdsType(
        String typeCode,
        Integer length,
        Integer scale,
        Integer bytes,
        Integer positionFrom,
        Integer positionTo,
        String rawAttributes,
        boolean variableLength,
        boolean calculated,
        String calculationExpression) {

    public IbmiDdsType {
        typeCode = normalizeUpper(typeCode);
        rawAttributes = normalizeText(rawAttributes);
        calculationExpression = normalizeText(calculationExpression);
    }

    public IbmiDdsType withVariableLength(boolean value) {
        if (variableLength == value) {
            return this;
        }
        return new IbmiDdsType(
                typeCode,
                length,
                scale,
                bytes,
                positionFrom,
                positionTo,
                rawAttributes,
                value,
                calculated,
                calculationExpression);
    }

    private static String normalizeUpper(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase();
    }

    private static String normalizeText(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
