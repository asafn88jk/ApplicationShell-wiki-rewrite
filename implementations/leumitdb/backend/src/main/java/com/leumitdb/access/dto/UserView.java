package com.leumitdb.access.dto;

import java.util.UUID;

public record UserView(UUID id, String username, boolean enabled, boolean admin) {}
