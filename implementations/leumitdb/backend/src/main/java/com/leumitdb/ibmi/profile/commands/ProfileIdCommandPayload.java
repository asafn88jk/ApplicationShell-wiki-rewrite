package com.leumitdb.ibmi.profile.commands;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ProfileIdCommandPayload(@NotNull UUID profileId) {}
