package com.leumitdb.ibmi.metadata.type;

public final class IbmiSqlTypeMapper {
    private final IbmiDdsSqlTypeMapper ddsMapper = new IbmiDdsSqlTypeMapper();

    public IbmiSqlType toSqlType(IbmiField field) {
        if (field == null) {
            return IbmiSqlType.unsupported("Field is required.");
        }
        return ddsMapper.toSqlType(field.ddsType());
    }

    public IbmiSqlType toSqlType(IbmiDdsType ddsType) {
        return ddsMapper.toSqlType(ddsType);
    }
}
