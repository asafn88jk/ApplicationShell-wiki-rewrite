package com.leumitdb.avatica;

import java.util.Optional;

public interface LeumitDbUserLookup {

    Optional<Row> findByUsername(String username);

    record Row(java.util.UUID userId, String username, String passwordHash, boolean enabled, boolean admin) {}
}
