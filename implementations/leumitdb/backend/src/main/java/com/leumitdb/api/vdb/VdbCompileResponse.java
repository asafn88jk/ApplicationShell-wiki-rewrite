package com.leumitdb.api.vdb;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.vdb.compile.VdbCompileIssue;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record VdbCompileResponse(
        String status,
        UUID artifactId,
        CompiledVirtualDatabase model,
        List<VdbCompileIssue> issues) {}
