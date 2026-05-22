package com.leumitdb.vdb.compile;

import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record VdbCompileResult(
        VdbCompileStatus status,
        Optional<UUID> artifactId,
        Optional<CompiledVirtualDatabase> model,
        List<VdbCompileIssue> issues) {

    static VdbCompileResult compiled(UUID artifactId, CompiledVirtualDatabase model) {
        return new VdbCompileResult(
                VdbCompileStatus.COMPILED,
                Optional.of(artifactId),
                Optional.of(model),
                List.of());
    }

    static VdbCompileResult candidate(CompiledVirtualDatabase model) {
        return new VdbCompileResult(
                VdbCompileStatus.COMPILED,
                Optional.empty(),
                Optional.of(model),
                List.of());
    }

    static VdbCompileResult invalid(List<VdbCompileIssue> issues) {
        return new VdbCompileResult(
                VdbCompileStatus.INVALID,
                Optional.empty(),
                Optional.empty(),
                List.copyOf(issues));
    }

    VdbCompileResult withArtifactId(UUID artifactId) {
        if (status != VdbCompileStatus.COMPILED || model.isEmpty()) {
            return this;
        }
        return compiled(artifactId, model.orElseThrow());
    }
}
