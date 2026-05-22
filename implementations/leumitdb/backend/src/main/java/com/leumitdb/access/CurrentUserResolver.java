package com.leumitdb.access;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserResolver {

    private final LeumitUserRepository users;

    public CurrentUserResolver(LeumitUserRepository users) {
        this.users = users;
    }

    public LeumitUser requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof LeumitPrincipal principal)) {
            throw UserApiException.invalidLogin();
        }
        LeumitUser user = users.findById(principal.userId()).orElseThrow(UserApiException::invalidLogin);
        if (!user.isEnabled()) {
            SecurityContextHolder.clearContext();
            throw UserApiException.disabled();
        }
        return user;
    }

    public UUID requireUserId() {
        return requireCurrentUser().getId();
    }

    public boolean isAdmin() {
        return requireCurrentUser().isAdmin();
    }

    public void requireAdmin() {
        if (!isAdmin()) {
            throw UserApiException.notAdmin();
        }
    }
}
