package com.leumitdb.access;

import com.leumitdb.access.dto.CreateUserRequest;
import com.leumitdb.access.dto.UpdateUserRequest;
import com.leumitdb.access.dto.UserView;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminUserService {

    private final LeumitUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserResolver currentUserResolver;

    public AdminUserService(
            LeumitUserRepository users,
            PasswordEncoder passwordEncoder,
            CurrentUserResolver currentUserResolver) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.currentUserResolver = currentUserResolver;
    }
    public List<UserView> listUsers() {
        currentUserResolver.requireAdmin();
        return users.findAll().stream()
                .sorted(Comparator.comparing(LeumitUser::getUsername, String.CASE_INSENSITIVE_ORDER))
                .map(AdminUserService::toView)
                .toList();
    }
    public UserView createUser(CreateUserRequest request) {
        currentUserResolver.requireAdmin();
        String username = normalizeUsername(request.username());
        String password = normalizePassword(request.password());
        if (users.existsByUsernameIgnoreCase(username)) {
            throw UserApiException.duplicateName();
        }
        LeumitUser user = new LeumitUser(
                UUID.randomUUID(),
                username,
                passwordEncoder.encode(password),
                request.enabled(),
                request.admin());
        return toView(users.save(user));
    }
    public UserView updateUser(UUID userId, UpdateUserRequest request) {
        currentUserResolver.requireAdmin();
        LeumitUser user = users.findById(userId).orElseThrow(UserApiException::notFound);
        if (request.password() != null) {
            user.setPasswordHash(passwordEncoder.encode(normalizePassword(request.password())));
        }
        if (request.enabled() != null) {
            user.setEnabled(request.enabled());
        }
        if (request.admin() != null) {
            user.setAdmin(request.admin());
        }
        return toView(users.save(user));
    }
    public void deleteUser(UUID userId) {
        currentUserResolver.requireAdmin();
        if (!users.existsById(userId)) {
            throw UserApiException.notFound();
        }
        users.deleteById(userId);
    }

    public static UserView toView(LeumitUser user) {
        return new UserView(user.getId(), user.getUsername(), user.isEnabled(), user.isAdmin());
    }

    private static String normalizeUsername(String username) {
        String normalized = username == null ? "" : username.trim();
        if (normalized.isBlank()) {
            throw UserApiException.validationFailed("Username is required");
        }
        return normalized;
    }

    private static String normalizePassword(String password) {
        if (password == null || password.isBlank()) {
            throw UserApiException.validationFailed("Password is required");
        }
        return password;
    }
}
