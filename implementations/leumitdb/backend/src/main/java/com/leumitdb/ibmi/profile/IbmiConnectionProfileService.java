package com.leumitdb.ibmi.profile;

import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitUser;
import com.leumitdb.crypto.IbmiPasswordEncryptor;
import com.leumitdb.ibmi.profile.dto.ConnectionProfileView;
import com.leumitdb.ibmi.profile.dto.CreateConnectionProfileRequest;
import com.leumitdb.ibmi.profile.dto.UpdateConnectionProfileRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class IbmiConnectionProfileService {

    private final IbmiConnectionProfileRepository profiles;
    private final CurrentUserResolver currentUserResolver;
    private final IbmiPasswordEncryptor passwordEncryptor;

    public IbmiConnectionProfileService(
            IbmiConnectionProfileRepository profiles,
            CurrentUserResolver currentUserResolver,
            IbmiPasswordEncryptor passwordEncryptor) {
        this.profiles = profiles;
        this.currentUserResolver = currentUserResolver;
        this.passwordEncryptor = passwordEncryptor;
    }
    public List<ConnectionProfileView> listProfiles() {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        return profiles.findByOwnerUserIdOrderByNameAsc(owner.getId()).stream()
                .map(profile -> toView(profile, owner))
                .toList();
    }
    public ConnectionProfileView getProfile(UUID profileId) {
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        return toView(findOwned(profileId, owner.getId()), owner);
    }
    public ConnectionProfileView createProfile(CreateConnectionProfileRequest request) {
        if (request == null) {
            throw IbmiProfileException.invalid("Connection profile request is required", "payload");
        }
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        String name = normalizeRequired(request.name(), "Profile name is required", "payload.name");
        if (profiles.existsByOwnerUserIdAndName(owner.getId(), name)) {
            throw IbmiProfileException.duplicateName();
        }

        UUID profileId = UUID.randomUUID();
        String encryptedPassword = passwordEncryptor.encrypt(
                normalizeRequired(request.ibmiPassword(), "IBM i password is required", "payload.ibmiPassword"),
                owner.getId(),
                profileId);
        IbmiConnectionProfile profile = new IbmiConnectionProfile(
                profileId,
                owner.getId(),
                name,
                normalizeRequired(request.host(), "IBM i host is required", "payload.host"),
                normalizeOptional(request.defaultSchema()),
                request.tlsEnabled(),
                normalizeRequired(request.ibmiUsername(), "IBM i username is required", "payload.ibmiUsername"),
                encryptedPassword);
        return toView(profiles.save(profile), owner);
    }
    public ConnectionProfileView updateProfile(UUID profileId, UpdateConnectionProfileRequest request) {
        if (request == null) {
            throw IbmiProfileException.invalid("Connection profile request is required", "payload");
        }
        LeumitUser owner = currentUserResolver.requireCurrentUser();
        if (request.name() == null
                && request.host() == null
                && request.defaultSchema() == null
                && request.tlsEnabled() == null
                && request.ibmiUsername() == null
                && request.ibmiPassword() == null) {
            throw IbmiProfileException.invalid("At least one profile field is required", "payload");
        }

        IbmiConnectionProfile profile = findOwned(profileId, owner.getId());
        if (request.name() != null) {
            String name = normalizeRequired(request.name(), "Profile name is required", "payload.name");
            if (!profile.getName().equals(name) && profiles.existsByOwnerUserIdAndName(owner.getId(), name)) {
                throw IbmiProfileException.duplicateName();
            }
            profile.setName(name);
        }
        if (request.host() != null) {
            profile.setHost(normalizeRequired(request.host(), "IBM i host is required", "payload.host"));
        }
        if (request.defaultSchema() != null) {
            profile.setDefaultSchema(normalizeOptional(request.defaultSchema()));
        }
        if (request.tlsEnabled() != null) {
            profile.setTlsEnabled(request.tlsEnabled());
        }
        if (request.ibmiUsername() != null) {
            profile.setIbmiUsername(normalizeRequired(
                    request.ibmiUsername(), "IBM i username is required", "payload.ibmiUsername"));
        }
        if (request.ibmiPassword() != null) {
            profile.setIbmiPasswordEncrypted(passwordEncryptor.encrypt(
                    normalizeRequired(request.ibmiPassword(), "IBM i password is required", "payload.ibmiPassword"),
                    owner.getId(),
                    profile.getId()));
        }
        return toView(profiles.save(profile), owner);
    }
    public void deleteProfile(UUID profileId) {
        UUID ownerUserId = currentUserResolver.requireUserId();
        IbmiConnectionProfile profile = findOwned(profileId, ownerUserId);
        profiles.delete(profile);
    }

    private IbmiConnectionProfile findOwned(UUID profileId, UUID ownerUserId) {
        return profiles.findByIdAndOwnerUserId(profileId, ownerUserId).orElseThrow(IbmiProfileException::notFound);
    }

    private static ConnectionProfileView toView(IbmiConnectionProfile profile, LeumitUser owner) {
        return new ConnectionProfileView(
                profile.getId(),
                profile.getOwnerUserId(),
                owner.getUsername(),
                profile.getName(),
                profile.getHost(),
                normalizeOptional(profile.getDefaultSchema()),
                profile.isTlsEnabled(),
                profile.getIbmiUsername(),
                profile.getIbmiPasswordEncrypted() != null && !profile.getIbmiPasswordEncrypted().isBlank(),
                false);
    }

    private static String normalizeRequired(String value, String message, String field) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            throw IbmiProfileException.invalid(message, field);
        }
        return normalized;
    }

    private static String normalizeOptional(String value) {
        return value == null ? "" : value.trim();
    }
}
