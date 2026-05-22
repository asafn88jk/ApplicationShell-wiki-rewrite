package example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

public final class LeumitDbAvaticaClient {
    public static void main(String[] args) throws Exception {
        Class.forName("org.apache.calcite.avatica.remote.Driver");

        String url = "jdbc:avatica:remote:"
                + "url=http://localhost:8765/avatica/claims/PROD;"
                + "serialization=protobuf;"
                + "authentication=BASIC";

        String password = System.getenv("LEUMITDB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("LEUMITDB_PASSWORD must be set for the smoke client");
        }

        Properties props = new Properties();
        props.setProperty("avatica_user", "asaf");
        props.setProperty("avatica_password", password);

        try (Connection connection = DriverManager.getConnection(url, props);
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("select * from BILLING.CLAIMS fetch first 10 rows only")) {
            while (rows.next()) {
                System.out.println(rows.getObject(1));
            }
        }
    }
}
