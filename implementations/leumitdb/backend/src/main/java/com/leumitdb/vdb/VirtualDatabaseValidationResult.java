package com.leumitdb.vdb;

import java.util.List;

public record VirtualDatabaseValidationResult(
        String status,
        List<VdbValidationIssue> issues) {}
