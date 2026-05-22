package com.leumitdb.avatica;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.calcite.runtime.LeumitDbCalciteRuntimeFactory;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.access.LeumitUserRepository;
import com.leumitdb.crypto.IbmiPasswordEncryptor;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileRepository;
import com.leumitdb.semantic.store.DatasetTransactionTemplate;
import com.leumitdb.semantic.store.InMemoryDatasetProvider;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import com.leumitdb.vdb.compile.CompiledVdbArtifactRepository;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AvaticaEndpointTest {

    private ObjectMapper objectMapper;
    private SemanticRecordStore records;
    private LeumitUserRepository users;
    private IbmiConnectionProfileRepository profiles;
    private CompiledVdbArtifactRepository artifacts;
    private UUID enabledUserId;
    private UUID disabledUserId;
    private UUID publishedVdbId;
    private UUID enabledUserProfileId;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().findAndRegisterModules();
        records = new SemanticRecordStore(new DatasetTransactionTemplate(new InMemoryDatasetProvider()), objectMapper);
        users = new LeumitUserRepository(records);
        profiles = new IbmiConnectionProfileRepository(records);
        artifacts = new CompiledVdbArtifactRepository(records, objectMapper);
    }
    @Test
    void parsesCanonicalAvaticaPathAndRejectsUnexpectedUrlShapes() {
        UUID vdbId = UUID.randomUUID();

        AvaticaUrlParts parts = new AvaticaUrlPathParser().parse("/avatica/" + vdbId + "/prod_profile-1");

        assertThat(parts.virtualDatabaseId()).isEqualTo(vdbId);
        assertThat(parts.connectionProfileName()).isEqualTo("prod_profile-1");
        assertThatThrownBy(() -> new AvaticaUrlPathParser().parse("/avatica/" + vdbId))
                .isInstanceOf(AvaticaAuthenticationException.class)
                .hasMessageContaining("AVATICA_BAD_URL");
        assertThatThrownBy(() -> new AvaticaUrlPathParser().parse("/avatica/" + vdbId + "/prod/extra"))
                .isInstanceOf(AvaticaAuthenticationException.class)
                .hasMessageContaining("AVATICA_BAD_URL");
        assertThatThrownBy(() -> new AvaticaUrlPathParser().parse("/avatica/not-a-uuid/prod"))
                .isInstanceOf(AvaticaAuthenticationException.class)
                .hasMessageContaining("AVATICA_BAD_URL");
    }

    @Test
    void authenticatesLeumitDbUserPasswordAndRejectsDisabledUsers() {
        PasswordEncoder encoder = passwordEncoder();
        enabledUserId = insertUser("alice", encoder.encode("correct-password"), true);
        disabledUserId = insertUser("disabled", encoder.encode("correct-password"), false);
        LeumitDbUserAuthenticator authenticator = new LeumitDbUserAuthenticator(
                new JdbcLeumitDbUserLookup(users),
                encoder);

        AvaticaUser authenticated = authenticator.authenticate("alice", "correct-password");

        assertThat(authenticated.userId()).isEqualTo(enabledUserId);
        assertThat(authenticated.username()).isEqualTo("alice");
        assertThatThrownBy(() -> authenticator.authenticate("alice", "wrong-password"))
                .isInstanceOf(AvaticaAuthenticationException.class)
                .hasMessageContaining("AVATICA_LOGIN_FAILED");
        assertThatThrownBy(() -> authenticator.authenticate("disabled", "correct-password"))
                .isInstanceOf(AvaticaAuthenticationException.class)
                .hasMessageContaining("AVATICA_LOGIN_FAILED");
    }

    @Test
    void resolvesPublishedVdbAndOnlyUserOwnedProfileWithBackendSideIbmiPassword() throws Exception {
        enabledUserId = insertUser("alice", passwordEncoder().encode("correct-password"), true);
        UUID otherUserId = insertUser("bob", passwordEncoder().encode("correct-password"), true);
        enabledUserProfileId = insertProfile(enabledUserId, "prod", "APPUSR", "encrypted-runtime-secret");
        insertProfile(otherUserId, "prod", "BOBUSR", "encrypted-bob-secret");
        publishedVdbId = insertPublishedArtifact(enabledUserId, compiledModel(UUID.randomUUID()));
        PublishedVdbConnectionResolver resolver = new PublishedVdbConnectionResolver(
                new JdbcConnectionProfileLookup(profiles),
                artifacts,
                objectMapper,
                fakePasswordEncryptor());

        AvaticaRuntimeConnectionContext context = resolver.resolve(new AvaticaRequestContext(
                new AvaticaUrlParts(publishedVdbId, "prod"),
                new AvaticaUser(enabledUserId, "alice", false)));

        assertThat(context.profile().getId()).isEqualTo(enabledUserProfileId);
        assertThat(context.profile().getOwnerUserId()).isEqualTo(enabledUserId);
        assertThat(context.profile().getIbmiUsername()).isEqualTo("APPUSR");
        assertThat(context.ibmiPassword()).isEqualTo("runtime-secret");
        assertThat(context.compiledModel().virtualDatabaseId()).isEqualTo(publishedVdbId);

        assertThatThrownBy(() -> resolver.resolve(new AvaticaRequestContext(
                        new AvaticaUrlParts(publishedVdbId, "missing"),
                        new AvaticaUser(enabledUserId, "alice", false))))
                .isInstanceOf(AvaticaAuthenticationException.class)
                .hasMessageContaining("AVATICA_PROFILE_NOT_FOUND");
        assertThatThrownBy(() -> resolver.resolve(new AvaticaRequestContext(
                        new AvaticaUrlParts(UUID.randomUUID(), "prod"),
                        new AvaticaUser(enabledUserId, "alice", false))))
                .isInstanceOf(AvaticaAuthenticationException.class)
                .hasMessageContaining("AVATICA_VDB_NOT_PUBLISHED");
    }

    @Test
    void calciteRuntimeExposesOnlyAvaticaVisiblePublishedTables() throws Exception {
        enabledUserId = insertUser("alice", passwordEncoder().encode("correct-password"), true);
        enabledUserProfileId = insertProfile(enabledUserId, "prod", "APPUSR", "encrypted-runtime-secret");
        CompiledVirtualDatabase model = compiledModel(UUID.randomUUID());
        AvaticaRuntimeConnectionContext context = new AvaticaRuntimeConnectionContext(
                new AvaticaUser(enabledUserId, "alice", false),
                model,
                profileLookup(enabledUserProfileId, enabledUserId),
                "runtime-secret");

        try (Connection connection = new LeumitDbCalciteRuntimeFactory().openConnection(context)) {
            DatabaseMetaData metadata = connection.getMetaData();
            assertThat(tableExists(metadata, "CLAIMS", "CLEAN_CLAIMS")).isTrue();
            assertThat(tableExists(metadata, "CLAIMS", "RAW_CLAIMS")).isFalse();
            assertThat(columnNames(metadata, "CLAIMS", "CLEAN_CLAIMS"))
                    .containsExactly("CLAIM_ID", "AMOUNT");

            // Metadata exposure must not require a live IBM i connection. Row scans are covered by
            // PublishedVdbTableTest with a mocked JDBC source; this endpoint test stays offline.
            assertThat(tableExists(metadata, "CLAIMS", "CLEAN_CLAIMS")).isTrue();
        }
    }

    @Test
    void remoteJdbcClientConnectsThroughAvaticaEndpointWithLeumitDbCredentials() throws Exception {
        enabledUserId = insertUser("alice", passwordEncoder().encode("correct-password"), true);
        enabledUserProfileId = insertProfile(enabledUserId, "prod", "APPUSR", "encrypted-runtime-secret");
        publishedVdbId = insertPublishedArtifact(enabledUserId, compiledModel(UUID.randomUUID()));
        LeumitDbAvaticaProperties properties = new LeumitDbAvaticaProperties();
        properties.setPort(0);
        AvaticaRequestContextHolder contextHolder = new AvaticaRequestContextHolder();
        PublishedVdbConnectionResolver resolver = new PublishedVdbConnectionResolver(
                new JdbcConnectionProfileLookup(profiles),
                artifacts,
                objectMapper,
                fakePasswordEncryptor());
        LeumitDbJdbcMeta meta = new LeumitDbJdbcMeta(
                resolver,
                new LeumitDbCalciteRuntimeFactory(),
                contextHolder);
        LeumitDbAvaticaServer server = new LeumitDbAvaticaServer(
                properties,
                meta,
                new AvaticaUrlPathParser(),
                new LeumitDbUserAuthenticator(new JdbcLeumitDbUserLookup(users), passwordEncoder()),
                contextHolder);

        try {
            assertThat(server.status().running()).isFalse();
            AvaticaStatus status = server.start();
            assertThat(status.running()).isTrue();
            assertThat(status.baseUrl()).startsWith("http://localhost:");
            assertThat(status.baseUrl()).endsWith("/avatica");
            assertThat(server.status()).isEqualTo(status);
            Class.forName("org.apache.calcite.avatica.remote.Driver");
            Properties credentials = new Properties();
            credentials.setProperty("avatica_user", "alice");
            credentials.setProperty("avatica_password", "correct-password");

            try (Connection connection = DriverManager.getConnection(
                    "jdbc:avatica:remote:url=" + status.baseUrl() + "/" + publishedVdbId
                            + "/prod;serialization=PROTOBUF;authentication=BASIC"
                            + ";avatica_user=alice;avatica_password=correct-password",
                    credentials)) {
                DatabaseMetaData metadata = connection.getMetaData();
                assertThat(tableExists(metadata, "CLAIMS", "CLEAN_CLAIMS")).isTrue();
                assertThat(columnNames(metadata, "CLAIMS", "CLEAN_CLAIMS"))
                        .containsExactly("CLAIM_ID", "AMOUNT");
            }
        } finally {
            server.stop();
        }

        assertThat(server.status().running()).isFalse();
    }

    private PasswordEncoder passwordEncoder() {
        BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(4);
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "{bcrypt}" + bcrypt.encode(rawPassword);
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return encodedPassword != null
                        && encodedPassword.startsWith("{bcrypt}")
                        && bcrypt.matches(rawPassword, encodedPassword.substring("{bcrypt}".length()));
            }
        };
    }

    private UUID insertUser(String username, String passwordHash, boolean enabled) {
        UUID id = UUID.randomUUID();
        users.save(new LeumitUser(id, username, passwordHash, enabled, false));
        return id;
    }

    private UUID insertProfile(UUID ownerUserId, String name, String ibmiUsername, String encryptedPassword) {
        UUID id = UUID.randomUUID();
        profiles.save(new IbmiConnectionProfile(
                id,
                ownerUserId,
                name,
                "ibmi.example.test",
                "APP",
                false,
                ibmiUsername,
                encryptedPassword));
        return id;
    }

    private UUID insertPublishedArtifact(UUID userId, CompiledVirtualDatabase model) throws Exception {
        UUID artifactId = UUID.randomUUID();
        records.save(SemanticGraphs.VDB_SNAPSHOTS, SemanticRecordStore.NS + "CompiledVdbArtifact", artifactId,
                new CompiledVdbArtifactRepository.CompiledVdbArtifactRow(
                        artifactId,
                        model.virtualDatabaseId(),
                        model.virtualDatabaseVersion(),
                        model.modelVersion(),
                        model.globalMetadataRevisionId(),
                        objectMapper.writeValueAsString(model),
                        userId,
                        model.compiledAt(),
                        Instant.now()));
        records.save(SemanticGraphs.VDB_SNAPSHOTS, SemanticRecordStore.NS + "PublishedVdbArtifact", model.virtualDatabaseId(),
                new CompiledVdbArtifactRepository.PublishedArtifactRow(
                        model.virtualDatabaseId(),
                        artifactId,
                        userId,
                        Instant.now()));
        return model.virtualDatabaseId();
    }

    private CompiledVirtualDatabase compiledModel(UUID vdbId) {
        UUID rawId = UUID.randomUUID();
        UUID exposedId = UUID.randomUUID();
        return new CompiledVirtualDatabase(
                CompiledVirtualDatabase.CURRENT_MODEL_VERSION,
                vdbId,
                1,
                "test-revision",
                List.of(),
                "CLAIMS",
                List.of(new CompiledVirtualDatabase.CompiledVirtualSchema(
                        "CLAIMS",
                        1,
                        List.of(
                                new CompiledVirtualDatabase.CompiledVirtualTable(
                                        rawId,
                                        "RAW_CLAIMS",
                                        "L1",
                                        "TABLE",
                                        false,
                                        UUID.randomUUID(),
                                        "APP",
                                        "CLAIMS",
                                        null,
                                        columns(),
                                        List.of(),
                                        List.of(),
                                        List.of()),
                                new CompiledVirtualDatabase.CompiledVirtualTable(
                                        exposedId,
                                        "CLEAN_CLAIMS",
                                        "L2",
                                        "VIEW",
                                        true,
                                        null,
                                        null,
                                        null,
                                        "select CLAIM_ID, AMOUNT from RAW_CLAIMS",
                                        columns(),
                                        List.of(),
                                        List.of(),
                                        List.of())))),
                new CompiledVirtualDatabase.CompiledSourceRefs(List.of(), List.of(), List.of(), List.of()),
                CompiledVirtualDatabase.CredentialPolicy.runtimeOnly(),
                List.of(),
                Instant.now(),
                enabledUserId);
    }

    private List<CompiledVirtualDatabase.CompiledVirtualColumn> columns() {
        return List.of(
                new CompiledVirtualDatabase.CompiledVirtualColumn(
                        UUID.randomUUID(),
                        "CLAIM_ID",
                        1,
                        UUID.randomUUID(),
                        "CLAIM_ID",
                        "CLAIM_ID",
                        new CompiledVirtualDatabase.CompiledColumnType("INTEGER", null, null, null, false, false, false)),
                new CompiledVirtualDatabase.CompiledVirtualColumn(
                        UUID.randomUUID(),
                        "AMOUNT",
                        2,
                        UUID.randomUUID(),
                        "AMOUNT",
                        "AMOUNT",
                        new CompiledVirtualDatabase.CompiledColumnType("DECIMAL", null, 11, 2, true, false, false)));
    }

    private com.leumitdb.ibmi.profile.IbmiConnectionProfile profileLookup(UUID profileId, UUID ownerUserId) {
        assertThat(profileId).isNotNull();
        return new JdbcConnectionProfileLookup(profiles)
                .findByOwnerUserIdAndName(ownerUserId, "prod")
                .orElseThrow();
    }

    private IbmiPasswordEncryptor fakePasswordEncryptor() {
        return new IbmiPasswordEncryptor() {
            @Override
            public String encrypt(String plaintextPassword, UUID ownerUserId, UUID profileId) {
                return "encrypted-" + plaintextPassword;
            }

            @Override
            public String decrypt(String encryptedPassword, UUID ownerUserId, UUID profileId) {
                return encryptedPassword.replaceFirst("^encrypted-", "");
            }
        };
    }

    private boolean tableExists(DatabaseMetaData metadata, String schema, String table) throws Exception {
        try (ResultSet tables = metadata.getTables(null, schema, table, null)) {
            return tables.next();
        }
    }

    private List<String> columnNames(DatabaseMetaData metadata, String schema, String table) throws Exception {
        try (ResultSet columns = metadata.getColumns(null, schema, table, null)) {
            java.util.List<String> names = new java.util.ArrayList<>();
            while (columns.next()) {
                names.add(columns.getString("COLUMN_NAME"));
            }
            return names;
        }
    }
}
