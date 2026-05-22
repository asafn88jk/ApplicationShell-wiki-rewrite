package com.leumitdb.avatica;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.crypto.IbmiPasswordEncryptor;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.vdb.compile.CompiledVdbArtifactRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PublishedVdbConnectionResolver {

    private final ConnectionProfileLookup profiles;
    private final CompiledVdbArtifactRepository artifacts;
    private final ObjectMapper objectMapper;
    private final IbmiPasswordEncryptor passwordEncryptor;

    public PublishedVdbConnectionResolver(
            ConnectionProfileLookup profiles,
            CompiledVdbArtifactRepository artifacts,
            ObjectMapper objectMapper,
            IbmiPasswordEncryptor passwordEncryptor) {
        this.profiles = profiles;
        this.artifacts = artifacts;
        this.objectMapper = objectMapper;
        this.passwordEncryptor = passwordEncryptor;
    }
    public AvaticaRuntimeConnectionContext resolve(AvaticaRequestContext request) {
        UUID artifactId = artifacts.findPublishedArtifactId(request.urlParts().virtualDatabaseId())
                .orElseThrow(() -> new AvaticaAuthenticationException(
                        AvaticaErrorCode.AVATICA_VDB_NOT_PUBLISHED,
                        "Virtual database is not published"));
        CompiledVdbArtifactRepository.CompiledVdbArtifactRow artifact = artifacts.findArtifact(artifactId)
                .orElseThrow(() -> new AvaticaAuthenticationException(
                        AvaticaErrorCode.AVATICA_VDB_NOT_PUBLISHED,
                        "Published virtual database artifact is missing"));
        IbmiConnectionProfile profile = profiles.findByOwnerUserIdAndName(
                        request.user().userId(),
                        request.urlParts().connectionProfileName())
                .orElseThrow(() -> new AvaticaAuthenticationException(
                        AvaticaErrorCode.AVATICA_PROFILE_NOT_FOUND,
                        "Connection profile was not found for authenticated user"));
        String ibmiPassword = passwordEncryptor.decrypt(
                profile.getIbmiPasswordEncrypted(),
                profile.getOwnerUserId(),
                profile.getId());
        return new AvaticaRuntimeConnectionContext(
                request.user(),
                deserialize(artifact.artifactJson()),
                profile,
                ibmiPassword);
    }

    private CompiledVirtualDatabase deserialize(String artifactJson) {
        try {
            return objectMapper.readValue(artifactJson, CompiledVirtualDatabase.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Published VDB artifact could not be read", exception);
        }
    }
}
