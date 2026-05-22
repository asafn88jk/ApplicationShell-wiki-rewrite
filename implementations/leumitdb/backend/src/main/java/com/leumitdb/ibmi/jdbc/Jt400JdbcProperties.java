package com.leumitdb.ibmi.jdbc;

import java.util.Properties;

public final class Jt400JdbcProperties {

    private Jt400JdbcProperties() {}

    public static Properties readOnlySql(String username, String password, boolean tlsEnabled) {
        Properties properties = new Properties();
        properties.setProperty("user", username);
        properties.setProperty("password", password);
        properties.setProperty("secure", Boolean.toString(tlsEnabled));
        properties.setProperty("prompt", "false");
        properties.setProperty("naming", "sql");
        properties.setProperty("access", "read only");
        return properties;
    }
}
