package com.leumitdb.vdb;

import java.util.List;

public record VirtualDatabaseSaveResult(
        String status,
        List<VdbValidationIssue> issues,
        VirtualDatabaseSnapshot database) {}
