package com.jetv3.ibmi.examples;

import com.ibm.as400.access.AS400;
import com.ibm.as400.access.CommandCall;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

public final class ConnectionDiagnostics {
  public static void main(String[] args) throws Exception {
    String host = args[0];
    String user = args[1];
    char[] password = args[2].toCharArray();

    AS400 system = new AS400(host, user, password);
    system.setGuiAvailable(false);

    System.out.println("Sign-on user: " + system.getUserId());

    CommandCall cmd = new CommandCall(system);
    boolean ok = cmd.run("DSPJOB");
    System.out.println("Remote command: " + ok);

    Properties props = new Properties();
    props.setProperty("user", user);
    props.setProperty("password", new String(password));
    props.setProperty("naming", "system");
    props.setProperty("libraries", "*LIBL");
    props.setProperty("prompt", "false");

    try (Connection c = DriverManager.getConnection("jdbc:as400://" + host, props);
         Statement s = c.createStatement();
         ResultSet rs = s.executeQuery("select current server as SERVER, current schema as SCHEMA from sysibm.sysdummy1")) {
      while (rs.next()) {
        System.out.println("JDBC server=" + rs.getString("SERVER") + " schema=" + rs.getString("SCHEMA"));
      }
    }

    system.disconnectAllServices();
  }
}
