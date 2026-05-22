package com.jet.v3.ibmi.examples;

import java.util.Properties;

/**
 * Reference-only connection property builder.
 * Keep these values visible in import provenance.
 */
public final class Jt400ConnectionProperties {
  private Jt400ConnectionProperties() {}

  public static Properties forCatalogImport(String user, String password, String libraries) {
    Properties p = new Properties();
    p.setProperty("user", user);
    p.setProperty("password", password);

    // Make naming explicit. JETv3 should not allow hidden defaults.
    p.setProperty("naming", "system");

    // Use explicit library list for import session. Store exact value in provenance.
    p.setProperty("libraries", libraries);

    // Metadata knobs useful for IBM i long/system names and driver behavior.
    p.setProperty("extended metadata", "true");
    p.setProperty("metadata source", "1");

    // Date/time display should not alter L0 raw type truth, but stable formats help probes.
    p.setProperty("date format", "iso");
    p.setProperty("time format", "iso");

    // Bidi/CCSID options must be treated as diagnostics, not silently tuned.
    // p.setProperty("bidi string type", "5");
    // p.setProperty("bidi implicit reordering", "true");
    // p.setProperty("bidi numeric ordering", "contextual");

    return p;
  }
}
