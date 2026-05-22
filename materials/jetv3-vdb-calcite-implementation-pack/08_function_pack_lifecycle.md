# Function Pack Lifecycle

## Function-pack model

```text
FunctionPack
  id
  displayName
  activeVersion
  authoringScope: admin
  useVisibility: public
```

```text
FunctionPackVersion
  id
  functionPackId
  versionNumber
  sourceFiles
  boundedClasspathProfile
  compiledJarHash
  exportedFunctions
  validationReport
  status: draft|validated|published|retired
```

## Admin-only authoring flow

1. Admin opens function-pack draft.
2. CodeMirror loads Java editor with bounded completion.
3. Admin edits Java source.
4. Backend compiles with JDK compiler and bounded classpath.
5. Backend extracts exported functions.
6. Backend creates function manifest.
7. Backend runs function tests.
8. Admin publishes function-pack version.

## Function source template

```java
package vdb.functions.sales;

import com.jetv3.vdb.fn.api.JetScalarFunction;
import com.jetv3.vdb.fn.api.JetDeterministic;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class SalesFunctions {
  private SalesFunctions() {}

  @JetScalarFunction(name = "JET_YMD_DATE")
  @JetDeterministic
  public static LocalDate ymdDate(Integer yy, Integer mm, Integer dd) {
    if (yy == null || mm == null || dd == null) {
      return null;
    }
    int year = yy >= 70 ? 1900 + yy : 2000 + yy;
    return LocalDate.of(year, mm, dd);
  }

  @JetScalarFunction(name = "JET_MONEY_CENTS")
  @JetDeterministic
  public static BigDecimal moneyCents(BigDecimal cents) {
    return cents == null ? null : cents.movePointLeft(2);
  }
}
```

## Function manifest

```json
{
  "functionPackId": "jet-core-functions",
  "version": 7,
  "functions": [
    {
      "sqlName": "JET_YMD_DATE",
      "className": "vdb.functions.sales.SalesFunctions",
      "methodName": "ymdDate",
      "returnSqlType": "DATE",
      "deterministic": true
    }
  ]
}
```

## Hotplug rule

A function-pack update creates a new VDB runtime version. It never mutates an active runtime in place.
