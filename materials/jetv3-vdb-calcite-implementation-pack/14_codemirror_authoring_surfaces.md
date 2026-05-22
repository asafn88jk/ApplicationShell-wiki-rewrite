# CodeMirror Authoring Surfaces

## SQL DDL editors

Create separate CodeMirror documents:

```text
L0 DDL view: read-only in Catalogs
L1 DDL: editable by VDB owner/admin
L2 DDL: editable by VDB owner/admin
L3 DDL: editable by VDB owner/admin
Test SQL: editable by users with use permission
```

## SQL autocomplete sources

Autocomplete sources query backend symbols:

```text
schemas
tables
views
columns
functions
keywords
source binding names
L0 model names
function-pack names
```

Completion request:

```json
{
  "vdbId": "sales-vdb",
  "draftVersion": 18,
  "documentKind": "L1_DDL",
  "cursor": 420,
  "prefix": "JET_"
}
```

Completion response:

```json
{
  "from": 417,
  "options": [
    {
      "label": "JET_YMD_DATE",
      "type": "function",
      "detail": "INTEGER, INTEGER, INTEGER -> DATE"
    }
  ]
}
```

## Java function editor

Admin-only editor uses:

- Java syntax highlighting.
- backend completion from bounded classpath symbol index.
- diagnostics from backend compiler.
- function annotation snippets.
- read-only mode for non-admins.

## Java autocomplete boundary

Completion service exposes:

```text
java.lang
java.math
java.time
java.util
com.jetv3.vdb.fn.api
approved helper libraries
```

Completion service hides:

```text
java.io
java.nio.file
java.net
java.sql
java.lang.reflect
java.lang.invoke
com.ibm.as400.access
```

## Diagnostics

CodeMirror receives normalized diagnostics.

```json
{
  "severity": "error",
  "from": 128,
  "to": 142,
  "message": "Blocked package java.io is not available in function packs.",
  "source": "JET_FUNCTION_POLICY"
}
```

## Test panel

The test panel is connected to the current draft hash and selected user connection UUIDs. Query execution never mutates active VDB state.
