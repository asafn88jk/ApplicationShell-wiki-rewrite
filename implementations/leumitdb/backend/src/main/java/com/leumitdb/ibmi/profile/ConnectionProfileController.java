package com.leumitdb.ibmi.profile;

import com.leumitdb.ibmi.profile.dto.ConnectionProfileView;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leumitdb/connection-profiles")
public class ConnectionProfileController {

    private final IbmiConnectionProfileService profiles;

    public ConnectionProfileController(IbmiConnectionProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    public List<ConnectionProfileView> listProfiles() {
        return profiles.listProfiles();
    }

    @GetMapping("/{connectionProfileId}")
    public ConnectionProfileView getProfile(@PathVariable UUID connectionProfileId) {
        return profiles.getProfile(connectionProfileId);
    }
}
