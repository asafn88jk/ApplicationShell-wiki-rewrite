package com.leumitdb.testsupport;

import com.leumitdb.access.LeumitUser;
import com.leumitdb.access.LeumitUserRepository;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class SemanticUserFixtures {
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder(12);

    private SemanticUserFixtures() {}

    public static LeumitUser saveUser(
            LeumitUserRepository repository,
            String username,
            String password,
            boolean enabled,
            boolean admin) {
        LeumitUser user = new LeumitUser(UUID.randomUUID(), username, "{bcrypt}" + ENCODER.encode(password), enabled, admin);
        return repository.save(user);
    }

    public static BCryptPasswordEncoder encoder() {
        return ENCODER;
    }
}
