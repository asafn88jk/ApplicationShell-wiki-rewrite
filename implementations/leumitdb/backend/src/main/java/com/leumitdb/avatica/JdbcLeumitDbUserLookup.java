package com.leumitdb.avatica;

import com.leumitdb.access.LeumitUserRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcLeumitDbUserLookup implements LeumitDbUserLookup {

    private final LeumitUserRepository users;

    public JdbcLeumitDbUserLookup(LeumitUserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<Row> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        return users.findByUsernameIgnoreCase(username.trim())
                .map(user -> new Row(user.getId(), user.getUsername(), user.getPasswordHash(), user.isEnabled(), user.isAdmin()));
    }
}
