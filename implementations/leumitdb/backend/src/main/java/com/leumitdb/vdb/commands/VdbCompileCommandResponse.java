package com.leumitdb.vdb.commands;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.vdb.compile.VdbCompileIssue;
import com.leumitdb.vdb.compile.VdbCompileResult;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
record VdbCompileCommandResponse(
        String status,
        UUID artifactId,
        CompiledVirtualDatabase model,
        List<VdbCompileIssue> issues) {
    static VdbCompileCommandResponse from(VdbCompileResult result) {
        return new VdbCompileCommandResponse(
                result.status().name(),
                result.artifactId().orElse(null),
                result.model().orElse(null),
                result.issues());
    }
}
