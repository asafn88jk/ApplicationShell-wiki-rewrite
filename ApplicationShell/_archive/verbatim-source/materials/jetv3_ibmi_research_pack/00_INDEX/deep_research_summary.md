# Deep Research Summary

JETv3 should become a native IBM i workbench rather than a generic database browser. The practical architecture is:

1. JT400/JTOpen for IBM i host-server operations, native record-level access, commands, and text conversion primitives.
2. JDBC + QSYS2 catalog views for supported metadata extraction.
3. A merge layer that combines QSYS2 semantic richness with JT400 runtime record format facts.
4. A first-class CCSID/bidi conversion subsystem, especially for Hebrew CCSID 424, 62211, and unknown/binary CCSID 65535.
5. A frontend that exposes library, PF, LF, member, record format, field, key/access path, based-on files, and format level ID using professional terminology.

The workbench must support AI-assisted domain mining by preserving provenance: every derived Calcite schema element should trace back to QSYS2 rows, JT400 record-format facts, raw DDS-derived metadata where available, and decode policy.
