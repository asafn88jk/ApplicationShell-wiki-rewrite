---
id: leumitdb-runtime-code
status: draft
kind: backend
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Runtime Code

These source files are the intended backend implementation shape.

## `com/leumitdb/ibmi/profile/IbmiConnectionProfile.java`

```java
package com.leumitdb.ibmi.profile;

import java.time.Instant;
import java.util.UUID;

public record IbmiConnectionProfile(
        UUID id,
        UUID ownerUserId,
        String ownerUsername,
        String name,
        String host,
        String defaultSchema,
        boolean tlsEnabled,
        String ibmiUsername,
        String ibmiPasswordEncrypted,
        Instant updatedAt
) {
    public IbmiConnectionProfile {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        if (ownerUserId == null) {
            throw new IllegalArgumentException("ownerUserId is required");
        }
        ownerUsername = ownerUsername == null ? null : ownerUsername.trim();
        name = requireText(name, "name");
        host = requireText(host, "host");
        defaultSchema = requireText(defaultSchema, "defaultSchema").toUpperCase();
        ibmiUsername = requireText(ibmiUsername, "ibmiUsername");
        ibmiPasswordEncrypted = requireText(ibmiPasswordEncrypted, "ibmiPasswordEncrypted");
        updatedAt = updatedAt == null ? Instant.now() : updatedAt;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }
}
```

## `com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionFactory.java`

```java
package com.leumitdb.ibmi.jdbc;

import com.ibm.as400.access.AS400JDBCDriver;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class IbmiJdbcConnectionFactory {
    private final PasswordDecryptor passwordDecryptor;

    public IbmiJdbcConnectionFactory(PasswordDecryptor passwordDecryptor) {
        this.passwordDecryptor = passwordDecryptor;
    }

    public Connection open(IbmiConnectionProfile profile) throws SQLException {
        DriverManager.registerDriver(new AS400JDBCDriver());
        return DriverManager.getConnection(jdbcUrl(profile), jdbcProperties(profile));
    }

    public void test(IbmiConnectionProfile profile) throws SQLException {
        try (Connection connection = open(profile)) {
            if (!connection.isValid(10)) {
                throw new SQLException("IBM i connection validation failed");
            }
        }
    }

    public String jdbcUrl(IbmiConnectionProfile profile) {
        return "jdbc:as400://" + profile.host() + ":" + port(profile) + "/" + profile.defaultSchema();
    }

    public Properties jdbcProperties(IbmiConnectionProfile profile) {
        Properties properties = new Properties();
        properties.setProperty("user", profile.ibmiUsername());
        properties.setProperty("password", passwordDecryptor.decrypt(profile.ibmiPasswordEncrypted()));
        properties.setProperty("secure", Boolean.toString(profile.tlsEnabled()));
        properties.setProperty("prompt", "false");
        properties.setProperty("errors", "full");
        return properties;
    }

    public int port(IbmiConnectionProfile profile) {
        return profile.tlsEnabled() ? 9471 : 8471;
    }
}
```

## `com/leumitdb/ibmi/jdbc/PasswordDecryptor.java`

```java
package com.leumitdb.ibmi.jdbc;

public interface PasswordDecryptor {
    String decrypt(String encryptedValue);
}
```

## `com/leumitdb/ibmi/profile/ActiveRuntimeConnectionRegistry.java`

```java
package com.leumitdb.ibmi.profile;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Component;

@Component
public final class ActiveRuntimeConnectionRegistry {
    private final ConcurrentMap<java.util.UUID, java.util.UUID> activeProfileByUserId = new ConcurrentHashMap<>();

    public void setActive(java.util.UUID userId, java.util.UUID profileId) {
        activeProfileByUserId.put(userId, profileId);
    }

    public Optional<java.util.UUID> activeProfileId(java.util.UUID userId) {
        return Optional.ofNullable(activeProfileByUserId.get(userId));
    }

    public void disconnect(java.util.UUID userId) {
        activeProfileByUserId.remove(userId);
    }
}
```

## `com/leumitdb/ibmi/profile/IbmiConnectionProfileService.java`

```java
package com.leumitdb.ibmi.profile;

import com.leumitdb.ibmi.jdbc.IbmiJdbcConnectionFactory;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public final class IbmiConnectionProfileService {
    private final IbmiConnectionProfileRepository repository;
    private final IbmiJdbcConnectionFactory jdbcConnectionFactory;
    private final ActiveRuntimeConnectionRegistry activeRuntimeConnections;

    public IbmiConnectionProfileService(
            IbmiConnectionProfileRepository repository,
            IbmiJdbcConnectionFactory jdbcConnectionFactory,
            ActiveRuntimeConnectionRegistry activeRuntimeConnections
    ) {
        this.repository = repository;
        this.jdbcConnectionFactory = jdbcConnectionFactory;
        this.activeRuntimeConnections = activeRuntimeConnections;
    }

    public List<IbmiConnectionProfile> list(UUID userId) {
        return repository.findByOwnerUserId(userId);
    }

    public IbmiConnectionProfile requireOwned(UUID userId, UUID profileId) {
        return repository.findByOwnerUserIdAndId(userId, profileId)
                .orElseThrow(() -> new IllegalArgumentException("IBM i connection profile not found"));
    }

    public IbmiConnectionProfile requireOwnedByName(UUID userId, String profileName) {
        return repository.findByOwnerUserIdAndName(userId, profileName)
                .orElseThrow(() -> new IllegalArgumentException("IBM i connection profile not found"));
    }

}

```

## `com/leumitdb/ibmi/profile/IbmiConnectionProfileRepository.java`

```java
package com.leumitdb.ibmi.profile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IbmiConnectionProfileRepository {
    List<IbmiConnectionProfile> findByOwnerUserId(UUID ownerUserId);

    Optional<IbmiConnectionProfile> findByOwnerUserIdAndId(UUID ownerUserId, UUID profileId);

    Optional<IbmiConnectionProfile> findByOwnerUserIdAndName(UUID ownerUserId, String name);

    IbmiConnectionProfile save(IbmiConnectionProfile profile);

    void deleteByOwnerUserIdAndId(UUID ownerUserId, UUID profileId);
}
```

## `com/leumitdb/avatica/AvaticaRoute.java`

```java
package com.leumitdb.avatica;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record AvaticaRoute(java.util.UUID userId, String username, String virtualDatabaseId, String connectionProfileName) {
    private static final Pattern PATH = Pattern.compile("^/avatica/([^/]+)/([^/]+)$");

    public static AvaticaRoute parse(java.util.UUID userId, String username, String requestUri) {
        Matcher matcher = PATH.matcher(requestUri);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Expected /avatica/{virtualDatabaseId}/{connectionProfileName}");
        }
        return new AvaticaRoute(userId, username, matcher.group(1), matcher.group(2));
    }
}
```

## `com/leumitdb/avatica/AvaticaRequestContext.java`

```java
package com.leumitdb.avatica;

public final class AvaticaRequestContext {
    private static final ThreadLocal<AvaticaRoute> CURRENT = new ThreadLocal<>();

    private AvaticaRequestContext() {
    }

    public static void set(AvaticaRoute route) {
        CURRENT.set(route);
    }

    public static AvaticaRoute require() {
        AvaticaRoute route = CURRENT.get();
        if (route == null) {
            throw new IllegalStateException("Missing Avatica route context");
        }
        return route;
    }

    public static void clear() {
        CURRENT.remove();
    }
}
```

## `com/leumitdb/avatica/BasicCredentials.java`

```java
package com.leumitdb.avatica;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

public record BasicCredentials(String username, String password) {
    public static Optional<BasicCredentials> parse(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Basic ")) {
            return Optional.empty();
        }
        String encoded = authorizationHeader.substring("Basic ".length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        int separator = decoded.indexOf(':');
        if (separator <= 0) {
            return Optional.empty();
        }
        return Optional.of(new BasicCredentials(decoded.substring(0, separator), decoded.substring(separator + 1)));
    }
}
```

## `com/leumitdb/avatica/LeumitDbBasicAuth.java`

```java
package com.leumitdb.avatica;

import com.leumitdb.access.AuthenticatedUser;
import com.leumitdb.access.LeumitDbUserService;

public final class LeumitDbBasicAuth {
    private final LeumitDbUserService users;

    public LeumitDbBasicAuth(LeumitDbUserService users) {
        this.users = users;
    }

    public AuthenticatedUser authenticate(String authorizationHeader) {
        BasicCredentials credentials = BasicCredentials.parse(authorizationHeader)
                .orElseThrow(() -> new SecurityException("Missing Avatica username/password"));
        return users.authenticate(credentials.username(), credentials.password())
                .orElseThrow(() -> new SecurityException("Invalid Avatica username/password"));
    }
}
```

## `com/leumitdb/avatica/LeumitDbAvaticaHandler.java`

```java
package com.leumitdb.avatica;

import com.leumitdb.access.AuthenticatedUser;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.calcite.avatica.remote.Service;
import org.apache.calcite.avatica.server.AvaticaHandler;
import org.apache.calcite.avatica.server.HandlerFactory;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.handler.AbstractHandler;

public final class LeumitDbAvaticaHandler extends AbstractHandler implements AvaticaHandler {
    private final AvaticaHandler delegate;
    private final LeumitDbBasicAuth basicAuth;

    public LeumitDbAvaticaHandler(Service service, LeumitDbBasicAuth basicAuth) {
        this.delegate = new HandlerFactory().getHandler(service, org.apache.calcite.avatica.remote.Driver.Serialization.PROTOBUF);
        this.basicAuth = basicAuth;
    }

    @Override
    public void handle(
            String target,
            Request baseRequest,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException, ServletException {
        try {
            AuthenticatedUser user = basicAuth.authenticate(request.getHeader("Authorization"));
            AvaticaRequestContext.set(AvaticaRoute.parse(user.id(), user.username(), request.getRequestURI()));
            delegate.handle(target, baseRequest, request, response);
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setHeader("WWW-Authenticate", "Basic realm=\"LeumitDB Avatica\"");
            response.getWriter().write(e.getMessage());
            baseRequest.setHandled(true);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write(e.getMessage());
            baseRequest.setHandled(true);
        } finally {
            AvaticaRequestContext.clear();
        }
    }

    @Override
    public void setServerRpcMetadata(org.apache.calcite.avatica.remote.Service.RpcMetadataResponse metadata) {
        delegate.setServerRpcMetadata(metadata);
    }
}
```

## `com/leumitdb/avatica/LeumitDbJdbcMeta.java`

```java
package com.leumitdb.avatica;

import com.leumitdb.calcite.LeumitDbCalciteSchemaInstaller;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileService;
import com.leumitdb.vdb.PublishedVirtualDatabaseStore;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.apache.calcite.avatica.Meta;
import org.apache.calcite.avatica.jdbc.JdbcMeta;
import org.apache.calcite.jdbc.CalciteConnection;

public final class LeumitDbJdbcMeta extends JdbcMeta {
    private final PublishedVirtualDatabaseStore virtualDatabases;
    private final IbmiConnectionProfileService profiles;
    private final LeumitDbCalciteSchemaInstaller schemaInstaller;
    private final ConcurrentMap<String, AvaticaRoute> routesByConnectionId = new ConcurrentHashMap<>();

    public LeumitDbJdbcMeta(
            PublishedVirtualDatabaseStore virtualDatabases,
            IbmiConnectionProfileService profiles,
            LeumitDbCalciteSchemaInstaller schemaInstaller
    ) throws SQLException {
        super("jdbc:calcite:");
        this.virtualDatabases = virtualDatabases;
        this.profiles = profiles;
        this.schemaInstaller = schemaInstaller;
    }

    @Override
    public void openConnection(Meta.ConnectionHandle connectionHandle, java.util.Map<String, String> info) {
        AvaticaRoute route = AvaticaRequestContext.require();
        virtualDatabases.requirePublished(route.virtualDatabaseId());
        profiles.requireOwnedByName(route.userId(), route.connectionProfileName());
        routesByConnectionId.put(connectionHandle.id, route);
        super.openConnection(connectionHandle, info);
    }

    @Override
    protected Connection createConnection(String connectionId, Properties info) throws SQLException {
        AvaticaRoute route = routesByConnectionId.get(connectionId);
        if (route == null) {
            throw new SQLException("Missing route for Avatica connection " + connectionId);
        }

        var publishedVirtualDatabase = virtualDatabases.requirePublished(route.virtualDatabaseId());
        IbmiConnectionProfile profile = profiles.requireOwnedByName(route.userId(), route.connectionProfileName());

        Connection connection = DriverManager.getConnection("jdbc:calcite:", info);
        CalciteConnection calcite = connection.unwrap(CalciteConnection.class);
        schemaInstaller.install(calcite.getRootSchema(), publishedVirtualDatabase, profile);
        return connection;
    }

    @Override
    public void closeConnection(Meta.ConnectionHandle connectionHandle) {
        try {
            super.closeConnection(connectionHandle);
        } finally {
            routesByConnectionId.remove(connectionHandle.id);
        }
    }
}
```

## `com/leumitdb/avatica/LeumitDbAvaticaServer.java`

```java
package com.leumitdb.avatica;

import org.apache.calcite.avatica.remote.LocalService;
import org.apache.calcite.avatica.server.HttpServer;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

public final class LeumitDbAvaticaServer implements InitializingBean, DisposableBean {
    private final int port;
    private final LeumitDbJdbcMeta meta;
    private final LeumitDbBasicAuth basicAuth;
    private HttpServer server;

    public LeumitDbAvaticaServer(int port, LeumitDbJdbcMeta meta, LeumitDbBasicAuth basicAuth) {
        this.port = port;
        this.meta = meta;
        this.basicAuth = basicAuth;
    }

    @Override
    public void afterPropertiesSet() {
        LocalService service = new LocalService(meta);
        LeumitDbAvaticaHandler handler = new LeumitDbAvaticaHandler(service, basicAuth);
        server = HttpServer.Builder.newBuilder()
                .withPort(port)
                .withHandler(handler)
                .build();
        server.start();
    }

    @Override
    public void destroy() {
        if (server != null) {
            server.stop();
        }
    }
}
```

## `com/leumitdb/catalog/MetadataImportService.java`

```java
package com.leumitdb.catalog;

import com.leumitdb.ibmi.jdbc.IbmiJdbcConnectionFactory;
import com.leumitdb.ibmi.profile.ActiveRuntimeConnectionRegistry;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileService;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public final class MetadataImportService {
    private final ActiveRuntimeConnectionRegistry activeRuntimeConnections;
    private final IbmiConnectionProfileService profiles;
    private final IbmiJdbcConnectionFactory jdbcConnectionFactory;
    private final GlobalMetadataStore globalMetadataStore;
    private final MetadataSetStore metadataSetStore;
    private final Qsys2MetadataImporter qsys2MetadataImporter;

    public MetadataImportService(
            ActiveRuntimeConnectionRegistry activeRuntimeConnections,
            IbmiConnectionProfileService profiles,
            IbmiJdbcConnectionFactory jdbcConnectionFactory,
            GlobalMetadataStore globalMetadataStore,
            MetadataSetStore metadataSetStore,
            Qsys2MetadataImporter qsys2MetadataImporter
    ) {
        this.activeRuntimeConnections = activeRuntimeConnections;
        this.profiles = profiles;
        this.jdbcConnectionFactory = jdbcConnectionFactory;
        this.globalMetadataStore = globalMetadataStore;
        this.metadataSetStore = metadataSetStore;
        this.qsys2MetadataImporter = qsys2MetadataImporter;
    }

    public ImportResult importSqlNames(java.util.UUID userId, String metadataSetId, List<String> sqlNames) throws SQLException {
        java.util.UUID profileId = activeRuntimeConnections.activeProfileId(userId)
                .orElseThrow(() -> new IllegalStateException("No active runtime connection"));
        IbmiConnectionProfile profile = profiles.requireOwned(userId, profileId);

        try (Connection connection = jdbcConnectionFactory.open(profile)) {
            ImportResult result = qsys2MetadataImporter.importSqlNames(connection, sqlNames);
            globalMetadataStore.upsertAll(result.importedObjects());
            metadataSetStore.addMembership(metadataSetId, result.importedObjectIds());
            metadataSetStore.addInputSqlNames(metadataSetId, sqlNames);
            return result;
        }
    }
}
```

## Purpose

Define backend behavior for Runtime Code.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- Backend behavior is surfaced through command results, validation issues, operation events, and query responses.
- Backend code does not directly render UI.
- UI receives disabled states, errors, refresh hints, and result routing through contracts.

## Failure behavior

- Validation failure returns structured issues and does not save partial changes.
- Unavailable dependency returns a typed error and operation log entry when running under OperationDialog.
- Unexpected exception returns a safe user message plus diagnostic log line without secrets.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Backend check: validation rejects invalid input before save/apply.
- Integration/E2E check: command/API path works against real runtime dependencies where required.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-109`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | Runtime Code | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Runtime Code"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Runtime Code list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
| `leumitdb.spec.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.spec.apply` | `data-testid="leumitdb.spec.primary"` |
| `leumitdb.spec.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.spec.select` | `data-testid="leumitdb.spec.details"` |
| `leumitdb.spec.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.spec.cancel` | `data-testid="leumitdb.spec.cancel"` |
| `leumitdb.spec.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.spec.submit` | `data-testid="leumitdb.spec.submit"` |
| `leumitdb.spec.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.spec.error"; role="alert"` |
| `leumitdb.spec.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.spec.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/runtime-code/spec.md` plus row `IRT-109` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-109`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-109-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
