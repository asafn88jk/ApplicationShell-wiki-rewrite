package com.leumitdb.sqlview;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.avatica.AvaticaRuntimeConnectionContext;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.calcite.runtime.LeumitDbCalciteRuntimeFactory;
import com.leumitdb.crypto.IbmiPasswordEncryptor;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileRepository;
import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionState;
import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionStore;
import com.leumitdb.vdb.compile.VdbCompileResult;
import com.leumitdb.vdb.compile.VdbCompileStatus;
import com.leumitdb.vdb.compile.VirtualDatabaseCompiler;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class SqlViewRuntimeQueryServiceTest {

    @Test
    void previewExecutesSafeSqlThroughCalciteRuntimeAndReturnsRows() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID databaseId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        LeumitUser user = new LeumitUser(userId, "tester", "hash", true, true);
        IbmiConnectionProfile profile = new IbmiConnectionProfile(
                profileId,
                userId,
                "dev",
                "ibmi.example.test",
                "APP",
                false,
                "IBMUSER",
                "encrypted");
        CompiledVirtualDatabase compiled = compiledModel(databaseId, userId);

        CurrentUserResolver users = mock(CurrentUserResolver.class);
        ActiveRuntimeConnectionStore activeConnections = mock(ActiveRuntimeConnectionStore.class);
        IbmiConnectionProfileRepository profiles = mock(IbmiConnectionProfileRepository.class);
        IbmiPasswordEncryptor passwordEncryptor = mock(IbmiPasswordEncryptor.class);
        VirtualDatabaseCompiler compiler = mock(VirtualDatabaseCompiler.class);
        LeumitDbCalciteRuntimeFactory runtimeFactory = mock(LeumitDbCalciteRuntimeFactory.class);
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        ResultSetMetaData metadata = mock(ResultSetMetaData.class);

        when(users.requireCurrentUser()).thenReturn(user);
        when(activeConnections.get(userId)).thenReturn(Optional.of(new ActiveRuntimeConnectionState(
                userId,
                profileId,
                "dev",
                Instant.parse("2026-05-22T00:00:00Z"),
                Instant.parse("2026-05-22T00:00:00Z"))));
        when(profiles.findByIdAndOwnerUserId(profileId, userId)).thenReturn(Optional.of(profile));
        when(passwordEncryptor.decrypt("encrypted", userId, profileId)).thenReturn("plain-secret");
        when(compiler.compile(databaseId, userId)).thenReturn(new VdbCompileResult(
                VdbCompileStatus.COMPILED,
                Optional.empty(),
                Optional.of(compiled),
                List.of()));
        when(runtimeFactory.openConnection(any())).thenReturn(connection);
        when(connection.prepareStatement("select ID, NAME from CLAIMS")).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(metadata);
        when(metadata.getColumnCount()).thenReturn(2);
        when(metadata.getColumnLabel(1)).thenReturn("ID");
        when(metadata.getColumnLabel(2)).thenReturn("NAME");
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1)).thenReturn(101);
        when(resultSet.getObject(2)).thenReturn("Ada");

        SqlViewRuntimeQueryService service = new SqlViewRuntimeQueryService(
                users,
                activeConnections,
                profiles,
                passwordEncryptor,
                compiler,
                runtimeFactory);

        SqlViewService.SqlViewPreview preview = service.preview(databaseId, "select ID, NAME from CLAIMS", 25);

        assertThat(preview.status()).isEqualTo("executed");
        assertThat(preview.rowCap()).isEqualTo(25);
        assertThat(preview.rows()).containsExactly(java.util.Map.of("ID", 101, "NAME", "Ada"));
        verify(statement).setMaxRows(25);
        verify(statement).setQueryTimeout(30);
        verify(statement).executeQuery();
        ArgumentCaptor<AvaticaRuntimeConnectionContext> contextCaptor = ArgumentCaptor.forClass(AvaticaRuntimeConnectionContext.class);
        verify(runtimeFactory).openConnection(contextCaptor.capture());
        assertThat(contextCaptor.getValue().compiledModel()).isSameAs(compiled);
        assertThat(contextCaptor.getValue().profile()).isSameAs(profile);
        assertThat(contextCaptor.getValue().ibmiPassword()).isEqualTo("plain-secret");
    }

    private static CompiledVirtualDatabase compiledModel(UUID databaseId, UUID userId) {
        return new CompiledVirtualDatabase(
                CompiledVirtualDatabase.CURRENT_MODEL_VERSION,
                databaseId,
                7,
                "semantic-global",
                List.of(),
                "APP",
                List.of(),
                new CompiledVirtualDatabase.CompiledSourceRefs(List.of(), List.of(), List.of(), List.of()),
                CompiledVirtualDatabase.CredentialPolicy.runtimeOnly(),
                List.of(),
                Instant.parse("2026-05-22T00:00:00Z"),
                userId);
    }
}
