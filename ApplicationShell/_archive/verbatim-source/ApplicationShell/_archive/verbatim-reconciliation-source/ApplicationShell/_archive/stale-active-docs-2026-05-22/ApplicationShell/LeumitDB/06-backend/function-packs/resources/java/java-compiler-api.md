---
id: resource-leumitdb-java-compiler-api
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: function-packs
sourceKind: external-docs
sourcePath: https://docs.oracle.com/en/java/javase/25/docs/api/java.compiler/javax/tools/JavaCompiler.html
sourceVersion: "Java SE 25"
accessedDate: 2026-05-19
relatedSpecs:
  - ApplicationShell/LeumitDB/06-backend/function-packs/spec.md
  - ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionPackCompiler.java
  - ApplicationShell/backend/src/main/java/com/leumitdb/functions/FunctionManifestExtractor.java
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/functions/FunctionPackCompilerTest.java
implementationDeps: []
testingDeps: []
---

# Java Compiler API

## Purpose

Curate the Java Compiler API facts needed by LeumitDB backend Function Pack compilation.

## What to keep

- `ToolProvider.getSystemJavaCompiler()` locates the platform compiler.
- `JavaCompiler` runs compilation from backend source files.
- `StandardJavaFileManager` maps saved Java source files to compiler inputs and output locations.
- `DiagnosticCollector<JavaFileObject>` captures compile errors with source file, line, column, and message.
- Backend must check compiler availability before accepting compile work.
- Compile output belongs in a backend-controlled build directory.
- Successful compile is not publish. Publish is a separate command after manifest extraction succeeds.

## What to drop

- Browser-side Java compilation.
- Regular-user Java authoring.
- Runtime mutation of already published function pack versions.
- Saved publish state changes after compiler failure.

## Adapted spec shape

```text
FunctionPackCompiler
  resolve draft source files
  create StandardJavaFileManager
  run JavaCompiler task
  map DiagnosticCollector entries to code ranges
  write compiled classes/jar for successful version
  return compile result to OperationDialog/Panel
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/function-packs/spec]]
- [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]]
