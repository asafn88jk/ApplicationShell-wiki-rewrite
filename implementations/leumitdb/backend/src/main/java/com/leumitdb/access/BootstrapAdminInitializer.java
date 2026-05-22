package com.leumitdb.access;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final LeumitUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public BootstrapAdminInitializer(
            LeumitUserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${leumitdb.bootstrap-admin.username:${LEUMITDB_BOOTSTRAP_ADMIN_USERNAME:}}") String username,
            @Value("${leumitdb.bootstrap-admin.password:${LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD:}}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("Bootstrap admin credentials are required when no users exist");
        }
        LeumitUser admin = new LeumitUser(
                UUID.randomUUID(),
                username.trim(),
                passwordEncoder.encode(password),
                true,
                true);
        users.save(admin);
        log.info("Created bootstrap LeumitDB admin user '{}'", admin.getUsername());
    }
}
