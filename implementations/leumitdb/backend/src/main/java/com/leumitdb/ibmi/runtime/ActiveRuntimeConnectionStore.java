package com.leumitdb.ibmi.runtime;

import java.util.Optional;
import java.util.UUID;

public interface ActiveRuntimeConnectionStore {

    Optional<ActiveRuntimeConnectionState> get(UUID userId);

    void set(ActiveRuntimeConnectionState state);

    void clear(UUID userId);
}
