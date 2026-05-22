package com.leumitdb.avatica;

import java.util.UUID;

public record AvaticaUser(UUID userId, String username, boolean admin) {}
