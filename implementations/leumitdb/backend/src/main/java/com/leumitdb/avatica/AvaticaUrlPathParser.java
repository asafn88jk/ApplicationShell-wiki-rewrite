package com.leumitdb.avatica;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class AvaticaUrlPathParser {

    private static final String PREFIX = "/avatica/";
    private static final Pattern PROFILE_NAME = Pattern.compile("[A-Za-z0-9._-]{1,128}");

    public AvaticaUrlParts parse(String path) {
        if (path == null || !path.startsWith(PREFIX)) {
            throw badUrl("Avatica URL must start with /avatica/{virtualDatabaseId}/{connectionProfileName}");
        }
        String[] parts = path.substring(PREFIX.length()).split("/", -1);
        if (parts.length != 2) {
            throw badUrl("Avatica URL must contain exactly virtualDatabaseId and connectionProfileName");
        }
        UUID virtualDatabaseId;
        try {
            virtualDatabaseId = UUID.fromString(parts[0]);
        } catch (IllegalArgumentException exception) {
            throw badUrl("Avatica virtualDatabaseId must be a UUID");
        }
        String profileName = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
        if (!PROFILE_NAME.matcher(profileName).matches()) {
            throw badUrl("Avatica connectionProfileName is invalid");
        }
        return new AvaticaUrlParts(virtualDatabaseId, profileName);
    }

    private static AvaticaAuthenticationException badUrl(String message) {
        return new AvaticaAuthenticationException(AvaticaErrorCode.AVATICA_BAD_URL, message);
    }
}
