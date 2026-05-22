package com.leumitdb.avatica;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LeumitDbUserAuthenticator {

    private final LeumitDbUserLookup users;
    private final PasswordEncoder passwordEncoder;

    public LeumitDbUserAuthenticator(LeumitDbUserLookup users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public AvaticaUser authenticate(String username, String password) {
        LeumitDbUserLookup.Row user = users.findByUsername(username)
                .orElseThrow(LeumitDbUserAuthenticator::loginFailed);
        if (!user.enabled() || !passwordEncoder.matches(password == null ? "" : password, user.passwordHash())) {
            throw loginFailed();
        }
        return new AvaticaUser(user.userId(), user.username(), user.admin());
    }

    private static AvaticaAuthenticationException loginFailed() {
        return new AvaticaAuthenticationException(
                AvaticaErrorCode.AVATICA_LOGIN_FAILED,
                "Invalid Avatica username or password");
    }
}
