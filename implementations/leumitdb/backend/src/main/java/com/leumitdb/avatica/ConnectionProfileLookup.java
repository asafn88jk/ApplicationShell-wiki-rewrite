package com.leumitdb.avatica;

import com.leumitdb.ibmi.profile.IbmiConnectionProfile;
import java.util.Optional;
import java.util.UUID;

public interface ConnectionProfileLookup {

    Optional<IbmiConnectionProfile> findByOwnerUserIdAndName(UUID ownerUserId, String name);
}
