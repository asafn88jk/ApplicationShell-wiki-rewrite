# LeumitDB API DTO boundary

Manual backend API code belongs under handwritten packages rooted at
`com.leumitdb`, including future request and response DTOs needed before
contract generation exists.

Generated backend DTOs belong only under:

```text
backend/src/main/generated/java/com/applicationshell/generated/leumitdb/**
backend/src/test/generated/java/com/applicationshell/generated/leumitdb/**
```

Those generated roots mirror the ApplicationShell target manifests for future
LeumitDB output packages such as `com.applicationshell.generated.leumitdb.users`
and `com.applicationshell.generated.leumitdb.ibmiconnectionprofiles`.

Do not handwrite generated DTOs. Until code generation writes and verifies
those files, keep generated roots placeholder-only and keep manual DTOs outside
`com.applicationshell.generated.leumitdb`.
