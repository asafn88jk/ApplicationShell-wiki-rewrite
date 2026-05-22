package com.leumitdb.avatica;

import java.util.UUID;

public record AvaticaUrlParts(UUID virtualDatabaseId, String connectionProfileName) {}
