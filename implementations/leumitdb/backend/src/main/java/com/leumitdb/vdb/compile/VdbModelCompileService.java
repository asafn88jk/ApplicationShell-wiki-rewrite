package com.leumitdb.vdb.compile;

import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class VdbModelCompileService {

    private final VirtualDatabaseCompiler compiler;
    private final CompiledVdbArtifactRepository artifactRepository;

    public VdbModelCompileService(
            VirtualDatabaseCompiler compiler,
            CompiledVdbArtifactRepository artifactRepository) {
        this.compiler = compiler;
        this.artifactRepository = artifactRepository;
    }
    public VdbCompileResult compile(UUID virtualDatabaseId, UUID compiledByUserId) {
        VdbCompileResult candidate = compiler.compile(virtualDatabaseId, compiledByUserId);
        if (candidate.status() != VdbCompileStatus.COMPILED) {
            return candidate;
        }
        UUID artifactId = artifactRepository.save(candidate.model().orElseThrow());
        return candidate.withArtifactId(artifactId);
    }
    public VdbCompileResult compileAndPublish(UUID virtualDatabaseId, UUID compiledByUserId) {
        VdbCompileResult result = compile(virtualDatabaseId, compiledByUserId);
        if (result.status() == VdbCompileStatus.COMPILED) {
            artifactRepository.publish(virtualDatabaseId, result.artifactId().orElseThrow(), compiledByUserId);
        }
        return result;
    }
}
