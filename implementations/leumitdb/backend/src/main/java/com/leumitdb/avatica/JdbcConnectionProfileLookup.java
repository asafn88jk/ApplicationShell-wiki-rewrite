package com.leumitdb.avatica;

import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import com.leumitdb.ibmi.profile.IbmiConnectionProfileRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcConnectionProfileLookup implements ConnectionProfileLookup {

    private final IbmiConnectionProfileRepository profiles;

    public JdbcConnectionProfileLookup(IbmiConnectionProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Override
    public Optional<IbmiConnectionProfile> findByOwnerUserIdAndName(UUID ownerUserId, String name) {
        if (ownerUserId == null || name == null || name.isBlank()) {
            return Optional.empty();
        }
        return profiles.findByOwnerUserIdOrderByNameAsc(ownerUserId).stream()
                .filter(profile -> profile.getName().equals(name.trim()))
                .findFirst();
    }
}
