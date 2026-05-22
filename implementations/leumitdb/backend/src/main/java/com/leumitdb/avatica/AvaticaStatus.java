package com.leumitdb.avatica;

import java.util.List;

public record AvaticaStatus(
        boolean running,
        String baseUrl,
        List<String> publishedVirtualDatabases,
        List<String> connectionProfiles) {}
