package com.leumitdb.crypto;

import java.util.UUID;

public interface IbmiPasswordEncryptor {

    String encrypt(String plaintextPassword, UUID ownerUserId, UUID profileId);

    String decrypt(String encryptedPassword, UUID ownerUserId, UUID profileId);
}
