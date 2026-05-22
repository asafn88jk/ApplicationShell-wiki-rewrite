package com.leumitdb.sqlview;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.avatica.AvaticaRuntimeConnectionContext;
import com.leumitdb.avatica.AvaticaUser;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.calcite.runtime.LeumitDbCalciteRuntimeFactory;
import com.leumitdb.calcite.validate.QuerySafetyPolicy;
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
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SqlViewRuntimeQueryService {
    private final CurrentUserResolver users;
    private final ActiveRuntimeConnectionStore activeConnections;
    private final IbmiConnectionProfileRepository profiles;
    private final IbmiPasswordEncryptor passwordEncryptor;
    private final VirtualDatabaseCompiler compiler;
    private final LeumitDbCalciteRuntimeFactory runtimeFactory;
    private final QuerySafetyPolicy safetyPolicy = new QuerySafetyPolicy();

    public SqlViewRuntimeQueryService(
            CurrentUserResolver users,
            ActiveRuntimeConnectionStore activeConnections,
            IbmiConnectionProfileRepository profiles,
            IbmiPasswordEncryptor passwordEncryptor,
            VirtualDatabaseCompiler compiler,
            LeumitDbCalciteRuntimeFactory runtimeFactory) {
        this.users = users;
        this.activeConnections = activeConnections;
        this.profiles = profiles;
        this.passwordEncryptor = passwordEncryptor;
        this.compiler = compiler;
        this.runtimeFactory = runtimeFactory;
    }

    public SqlViewService.SqlViewExplain explain(UUID databaseId, String sql) {
        QuerySafetyPolicy.SafeQuery safe = enforce(sql, null);
        try (Connection connection = runtimeFactory.openConnection(context(databaseId));
                PreparedStatement statement = connection.prepareStatement("EXPLAIN PLAN FOR " + safe.sql())) {
            statement.setQueryTimeout(safe.timeoutSeconds());
            try (ResultSet resultSet = statement.executeQuery()) {
                StringBuilder plan = new StringBuilder();
                while (resultSet.next()) {
                    if (!plan.isEmpty()) {
                        plan.append('\n');
                    }
                    plan.append(resultSet.getString(1));
                }
                return new SqlViewService.SqlViewExplain(safe.sql(), "SELECT", plan.toString());
            }
        } catch (SQLException | RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, safetyPolicy.sanitizeError(exception));
        }
    }

    public SqlViewService.SqlViewPreview preview(UUID databaseId, String sql, Integer maxRows) {
        QuerySafetyPolicy.SafeQuery safe = enforce(sql, maxRows);
        try (Connection connection = runtimeFactory.openConnection(context(databaseId));
                PreparedStatement statement = connection.prepareStatement(safe.sql())) {
            statement.setMaxRows(safe.maxRows());
            statement.setQueryTimeout(safe.timeoutSeconds());
            try (ResultSet resultSet = statement.executeQuery()) {
                ResultSetMetaData metadata = resultSet.getMetaData();
                int columnCount = metadata.getColumnCount();
                List<Map<String, Object>> rows = new ArrayList<>();
                while (resultSet.next() && rows.size() < safe.maxRows()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int index = 1; index <= columnCount; index += 1) {
                        row.put(columnLabel(metadata, index), resultSet.getObject(index));
                    }
                    rows.add(row);
                }
                return new SqlViewService.SqlViewPreview(safe.sql(), safe.maxRows(), rows, "executed");
            }
        } catch (SQLTimeoutException exception) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "SQL preview timed out.");
        } catch (SQLException | RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, safetyPolicy.sanitizeError(exception));
        }
    }

    private AvaticaRuntimeConnectionContext context(UUID databaseId) {
        LeumitUser user = users.requireCurrentUser();
        ActiveRuntimeConnectionState state = activeConnections.get(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "No active IBM i runtime connection."));
        IbmiConnectionProfile profile = profiles.findByIdAndOwnerUserId(state.connectionProfileId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Active IBM i runtime connection profile is missing."));
        CompiledVirtualDatabase model = compile(databaseId, user.getId());
        String password = passwordEncryptor.decrypt(profile.getIbmiPasswordEncrypted(), user.getId(), profile.getId());
        return new AvaticaRuntimeConnectionContext(
                new AvaticaUser(user.getId(), user.getUsername(), user.isAdmin()),
                model,
                profile,
                password);
    }

    private CompiledVirtualDatabase compile(UUID databaseId, UUID userId) {
        VdbCompileResult result = compiler.compile(databaseId, userId);
        if (result.status() != VdbCompileStatus.COMPILED || result.model().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Virtual database working state cannot be compiled for SQL preview.");
        }
        return result.model().orElseThrow();
    }

    private QuerySafetyPolicy.SafeQuery enforce(String sql, Integer maxRows) {
        try {
            return safetyPolicy.enforce(sql, maxRows, null);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    private static String columnLabel(ResultSetMetaData metadata, int index) throws SQLException {
        String label = metadata.getColumnLabel(index);
        if (label == null || label.isBlank()) {
            label = metadata.getColumnName(index);
        }
        return label == null || label.isBlank() ? "column" + index : label;
    }
}
