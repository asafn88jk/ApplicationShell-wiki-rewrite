package com.leumitdb.ibmi.runtime;

import com.leumitdb.ibmi.jdbc.IbmiJdbcUrlBuilder;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.crypto.IbmiPasswordEncryptor;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileRepository;
import com.leumitdb.ibmi.profile.IbmiProfileException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RuntimeConnectionService {

    private final IbmiConnectionProfileRepository profiles;
    private final CurrentUserResolver currentUserResolver;
    private final IbmiPasswordEncryptor passwordEncryptor;
    private final IbmiRuntimeConnectionTester connectionTester;
    private final ActiveRuntimeConnectionStore activeConnections;
    private final Clock clock;

    @Autowired
    public RuntimeConnectionService(
            IbmiConnectionProfileRepository profiles,
            CurrentUserResolver currentUserResolver,
            IbmiPasswordEncryptor passwordEncryptor,
            IbmiRuntimeConnectionTester connectionTester,
            ActiveRuntimeConnectionStore activeConnections) {
        this(profiles, currentUserResolver, passwordEncryptor, connectionTester, activeConnections, Clock.systemUTC());
    }

    RuntimeConnectionService(
            IbmiConnectionProfileRepository profiles,
            CurrentUserResolver currentUserResolver,
            IbmiPasswordEncryptor passwordEncryptor,
            IbmiRuntimeConnectionTester connectionTester,
            ActiveRuntimeConnectionStore activeConnections,
            Clock clock) {
        this.profiles = profiles;
        this.currentUserResolver = currentUserResolver;
        this.passwordEncryptor = passwordEncryptor;
        this.connectionTester = connectionTester;
        this.activeConnections = activeConnections;
        this.clock = clock;
    }
    public RuntimeConnectionTestResponse testConnection(UUID profileId) {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        IbmiConnectionProfile profile = findOwned(profileId, owner.getId());
        ConnectionCheckResult operation = runConnectionCheck(profile, ConnectionCheckAction.TEST);
        return new RuntimeConnectionTestResponse(operation.success(), operation);
    }
    public ConnectionCheckResult testConnectionForUi(UUID profileId) {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        IbmiConnectionProfile profile = findOwned(profileId, owner.getId());
        return runConnectionCheckForUi(profile, ConnectionCheckAction.TEST);
    }
    public RuntimeConnectionResponse connect(UUID profileId) {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        IbmiConnectionProfile profile = findOwned(profileId, owner.getId());
        ConnectionCheckResult operation = runConnectionCheck(profile, ConnectionCheckAction.CONNECT);

        Instant now = Instant.now(clock);
        ActiveRuntimeConnectionState state = new ActiveRuntimeConnectionState(
                owner.getId(),
                profile.getId(),
                profile.getName(),
                now,
                now);
        activeConnections.set(state);
        return new RuntimeConnectionResponse(toView(state, owner, profile), operation);
    }
    public RuntimeConnectionResponse connectForUi(UUID profileId) {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        IbmiConnectionProfile profile = findOwned(profileId, owner.getId());
        ConnectionCheckResult operation = runConnectionCheckForUi(profile, ConnectionCheckAction.CONNECT);
        if (!operation.success()) {
            return new RuntimeConnectionResponse(null, operation);
        }

        Instant now = Instant.now(clock);
        ActiveRuntimeConnectionState state = new ActiveRuntimeConnectionState(
                owner.getId(),
                profile.getId(),
                profile.getName(),
                now,
                now);
        activeConnections.set(state);
        return new RuntimeConnectionResponse(toView(state, owner, profile), operation);
    }
    public RuntimeConnectionResponse getActiveRuntimeConnection() {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        return activeConnections.get(owner.getId())
                .map(state -> activeViewForState(owner, state))
                .orElseGet(() -> new RuntimeConnectionResponse(null));
    }

    public RuntimeConnectionResponse disconnect() {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        activeConnections.clear(owner.getId());
        return new RuntimeConnectionResponse(null);
    }

    private RuntimeConnectionResponse activeViewForState(LeumitUser owner, ActiveRuntimeConnectionState state) {
        return profiles.findByIdAndOwnerUserId(state.connectionProfileId(), owner.getId())
                .map(profile -> new RuntimeConnectionResponse(toView(state, owner, profile)))
                .orElseGet(() -> {
                    activeConnections.clear(owner.getId());
                    return new RuntimeConnectionResponse(null);
                });
    }

    private ConnectionCheckResult runConnectionCheck(IbmiConnectionProfile profile, ConnectionCheckAction action) {
        return buildSuccess(profile, action, requireOutput(profile));
    }

    private ConnectionCheckResult runConnectionCheckForUi(IbmiConnectionProfile profile, ConnectionCheckAction action) {
        try {
            return runConnectionCheck(profile, action);
        } catch (IbmiRuntimeConnectionException exception) {
            return buildFailure(profile, action, exception);
        }
    }

    private RuntimeConnectionCheckOutput requireOutput(IbmiConnectionProfile profile) {
        RuntimeConnectionCheckOutput output = connectionTester.check(toRuntimeSpec(profile));
        if (output != null) {
            return output;
        }
        return RuntimeConnectionCheckOutput.success(
                effectiveJdbcUrl(profile),
                Map.of("user", profile.getIbmiUsername(), "password", "<redacted>", "secure", Boolean.toString(profile.isTlsEnabled())));
    }

    private ConnectionCheckResult buildSuccess(
            IbmiConnectionProfile profile,
            ConnectionCheckAction action,
            RuntimeConnectionCheckOutput output) {
        Instant finishedAt = Instant.now(clock);
        Instant startedAt = finishedAt.minusMillis(Math.max(0, output.elapsedMs()));
        return new ConnectionCheckResult(
                UUID.randomUUID().toString(),
                action,
                profile.getId(),
                profile.getName(),
                profile.getHost(),
                profile.getDefaultSchema(),
                profile.getIbmiUsername(),
                profile.isTlsEnabled(),
                output.effectiveJdbcUrl(),
                ConnectionCheckStatus.SUCCEEDED,
                true,
                action == ConnectionCheckAction.CONNECT
                        ? "Runtime connection switched to " + profile.getName() + "."
                        : "Connection test passed for " + profile.getName() + ".",
                null,
                startedAt,
                finishedAt,
                Duration.between(startedAt, finishedAt).toMillis(),
                output.steps(),
                output.logs(),
                output.effectiveJdbcProperties(),
                diagnosticsTarget(profile));
    }

    private ConnectionCheckResult buildFailure(
            IbmiConnectionProfile profile,
            ConnectionCheckAction action,
            IbmiRuntimeConnectionException exception) {
        Instant finishedAt = Instant.now(clock);
        return new ConnectionCheckResult(
                UUID.randomUUID().toString(),
                action,
                profile.getId(),
                profile.getName(),
                profile.getHost(),
                profile.getDefaultSchema(),
                profile.getIbmiUsername(),
                profile.isTlsEnabled(),
                effectiveJdbcUrl(profile),
                ConnectionCheckStatus.FAILED,
                false,
                exception.getMessage(),
                exception.errorCode().name(),
                finishedAt,
                finishedAt,
                0,
                List.of(new ConnectionCheckStep("connection-check", ConnectionCheckStatus.FAILED, exception.getMessage(), finishedAt, finishedAt, 0)),
                List.of(new ConnectionCheckLogEntry(
                        UUID.randomUUID().toString(),
                        "error",
                        "jt400",
                        exception.getMessage() + " Effective JDBC URL: " + effectiveJdbcUrl(profile),
                        finishedAt,
                        true)),
                Map.of("user", profile.getIbmiUsername(), "password", "<redacted>", "secure", Boolean.toString(profile.isTlsEnabled())),
                diagnosticsTarget(profile));
    }

    private static String diagnosticsTarget(IbmiConnectionProfile profile) {
        return "connections.diagnostics." + profile.getId();
    }

    private static String effectiveJdbcUrl(IbmiConnectionProfile profile) {
        return IbmiJdbcUrlBuilder.effectiveAs400Url(
                profile.getHost(),
                profile.derivedPort(),
                profile.getDefaultSchema());
    }

    private IbmiConnectionProfile findOwned(UUID profileId, UUID ownerUserId) {
        return profiles.findByIdAndOwnerUserId(profileId, ownerUserId).orElseThrow(IbmiProfileException::notFound);
    }

    private IbmiRuntimeConnectionSpec toRuntimeSpec(IbmiConnectionProfile profile) {
        String password = passwordEncryptor.decrypt(
                profile.getIbmiPasswordEncrypted(),
                profile.getOwnerUserId(),
                profile.getId());
        return new IbmiRuntimeConnectionSpec(
                profile.getOwnerUserId(),
                profile.getId(),
                profile.getName(),
                profile.getHost(),
                profile.derivedPort(),
                profile.getDefaultSchema(),
                profile.isTlsEnabled(),
                profile.getIbmiUsername(),
                password);
    }

    private static ActiveRuntimeConnectionView toView(
            ActiveRuntimeConnectionState state,
            LeumitUser owner,
            IbmiConnectionProfile profile) {
        return new ActiveRuntimeConnectionView(
                state.userId(),
                owner.getUsername(),
                profile.getId(),
                profile.getName(),
                state.connectedAt(),
                state.lastValidatedAt());
    }
}
