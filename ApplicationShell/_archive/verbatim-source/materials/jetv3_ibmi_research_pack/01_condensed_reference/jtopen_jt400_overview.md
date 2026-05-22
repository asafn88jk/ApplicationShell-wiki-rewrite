# JTOpen / JT400 Overview

JTOpen is IBM Toolbox for Java. In Java dependency terms it is commonly consumed as `net.sf.jt400:jt400`. It supplies:

- `AS400` / `SecureAS400`: host server connection and authentication surface.
- `AS400JDBCDriver`: DB2 for i JDBC access.
- `AS400Text`, `AS400PackedDecimal`, `AS400ZonedDecimal`, `AS400Bin*`, `AS400Float*`: byte conversion classes.
- `AS400File`, `SequentialFile`, `KeyedFile`, `Record`, `RecordFormat`, `AS400FileRecordDescription`: native record-level access.
- `CommandCall`, `ProgramCall`, data queues, IFS access, print/spool, user spaces and other host integration classes.

## Architectural rule for JETv3

Do not wrap JT400 behind generic database terms. Preserve the native IBM i concepts in backend DTOs:

```text
System -> Library -> Object -> File -> Member -> Record format -> Field -> Access path/key
```

SQL catalog objects and native DDS objects overlap, but they are not identical. Model both.

## Professional capability model

A connection profile must separately test:

1. Sign-on/authentication.
2. JDBC metadata query.
3. QSYS2 catalog query.
4. Remote command call.
5. Native record-level access.
6. CCSID/bidi sample decode.

Each test must report the host server or port involved where possible.
