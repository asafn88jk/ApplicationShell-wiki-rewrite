# Source Reference

## Official references used by this pack

### Apache Calcite server DDL

URL: https://calcite.apache.org/docs/adapter.html

Implementation use:

- Use `calcite-server` DDL support.
- Enable parser factory with `org.apache.calcite.server.ServerDdlExecutor#PARSER_FACTORY`.
- Treat Calcite DDL runtime repository as in-memory.
- Persist and replay VDB definitions through JETv3.

### Apache Calcite SQL reference

URL: https://calcite.apache.org/docs/reference.html

Implementation use:

- Use `CREATE SCHEMA`.
- Use `CREATE FOREIGN SCHEMA`.
- Use `CREATE VIEW`.
- Use `CREATE FUNCTION`.
- Use DDL replay order controlled by JETv3.

### Apache Calcite model functions

URL: https://calcite.apache.org/docs/model.html

Implementation use:

- Function model entries use `name`, `className`, and `methodName`.
- JETv3 function-pack manifests map admin-authored Java classes to Calcite functions.

### Apache Avatica client reference

URL: https://calcite.apache.org/avatica/docs/client_reference.html

Implementation use:

- Avatica JDBC URL shape uses `jdbc:avatica:remote:`.
- The `url` property points at the Avatica server endpoint.
- Use `serialization=protobuf`.
- Use authentication at the Avatica server boundary.

### Apache Avatica background

URL: https://calcite.apache.org/avatica/docs/

Implementation use:

- Avatica is the JDBC-over-HTTP access layer for running VDBs.
- JETv3 routes Avatica requests to active VDB runtimes.

### CodeMirror

URL: https://codemirror.net/

Implementation use:

- CodeMirror is the web editor surface.
- Use CodeMirror features for syntax highlighting, bidi text, line numbers, autocomplete, folding, search, linting, and extension integration.

### CodeMirror autocomplete

URL: https://codemirror.net/examples/autocompletion/

Implementation use:

- Implement SQL and Java completion through backend-backed completion sources.
- Completion sources return candidate ranges and options.

### CodeMirror extensions reference

URL: https://codemirror.net/docs/extensions/

Implementation use:

- Use language extensions, lint gutters, tooltips, keymaps, update listeners, and custom language data.

### JDK JavaCompiler API

URL: https://docs.oracle.com/en/java/javase/17/docs/api/java.compiler/javax/tools/JavaCompiler.html

Implementation use:

- Compile admin-authored Java functions on the backend.
- Collect compiler diagnostics and show them in CodeMirror.
