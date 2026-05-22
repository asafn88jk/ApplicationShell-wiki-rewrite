package com.leumitdb.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AesGcmIbmiPasswordEncryptor implements IbmiPasswordEncryptor {

    private static final String VERSION = "v1";
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int KEY_BYTES = 32;

    private final IbmiPasswordCryptoProperties properties;
    private final SecureRandom secureRandom;

    @Autowired
    public AesGcmIbmiPasswordEncryptor(IbmiPasswordCryptoProperties properties) {
        this(properties, new SecureRandom());
    }

    AesGcmIbmiPasswordEncryptor(IbmiPasswordCryptoProperties properties, SecureRandom secureRandom) {
        this.properties = properties;
        this.secureRandom = secureRandom;
    }

    @Override
    public String encrypt(String plaintextPassword, UUID ownerUserId, UUID profileId) {
        if (plaintextPassword == null || plaintextPassword.isBlank()) {
            throw new IbmiPasswordCryptoException("IBM i password is required");
        }
        String keyId = requireNonBlank(properties.getActiveKeyId(), "Active IBM i password key id is required");
        byte[] key = decodeKey(properties.getActiveKey(), keyId);
        byte[] nonce = new byte[NONCE_BYTES];
        secureRandom.nextBytes(nonce);
        byte[] ciphertext = runCipher(Cipher.ENCRYPT_MODE, key, nonce, aad(ownerUserId, profileId), plaintextPassword.getBytes(StandardCharsets.UTF_8));
        return String.join(
                ":",
                VERSION,
                keyId,
                Base64.getUrlEncoder().withoutPadding().encodeToString(nonce),
                Base64.getUrlEncoder().withoutPadding().encodeToString(ciphertext));
    }

    @Override
    public String decrypt(String encryptedPassword, UUID ownerUserId, UUID profileId) {
        String[] parts = encryptedPassword == null ? new String[0] : encryptedPassword.split(":", -1);
        if (parts.length != 4 || !VERSION.equals(parts[0])) {
            throw new IbmiPasswordCryptoException("Invalid IBM i password envelope");
        }
        String keyId = requireNonBlank(parts[1], "IBM i password key id is required");
        byte[] key = decodeKey(resolveKey(keyId), keyId);
        try {
            byte[] nonce = Base64.getUrlDecoder().decode(parts[2]);
            byte[] ciphertext = Base64.getUrlDecoder().decode(parts[3]);
            byte[] plaintext = runCipher(Cipher.DECRYPT_MODE, key, nonce, aad(ownerUserId, profileId), ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            throw new IbmiPasswordCryptoException("Invalid IBM i password envelope", exception);
        }
    }

    private byte[] runCipher(int mode, byte[] key, byte[] nonce, byte[] aad, byte[] input) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(TAG_BITS, nonce));
            cipher.updateAAD(aad);
            return cipher.doFinal(input);
        } catch (GeneralSecurityException exception) {
            throw new IbmiPasswordCryptoException("IBM i password cryptography failed", exception);
        }
    }

    private String resolveKey(String keyId) {
        if (keyId.equals(properties.getActiveKeyId())) {
            return properties.getActiveKey();
        }
        String oldKey = properties.getOldKeys().get(keyId);
        if (oldKey != null) {
            return oldKey;
        }
        throw new IbmiPasswordCryptoException("IBM i password key is not configured");
    }

    private static byte[] decodeKey(String encodedKey, String keyId) {
        String value = requireNonBlank(encodedKey, "IBM i password key is not configured");
        try {
            byte[] key = Base64.getDecoder().decode(value);
            if (key.length != KEY_BYTES) {
                throw new IbmiPasswordCryptoException("IBM i password key must be 32 bytes: " + keyId);
            }
            return key;
        } catch (IllegalArgumentException exception) {
            throw new IbmiPasswordCryptoException("IBM i password key is not valid base64: " + keyId, exception);
        }
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IbmiPasswordCryptoException(message);
        }
        return value;
    }

    private static byte[] aad(UUID ownerUserId, UUID profileId) {
        if (ownerUserId == null || profileId == null) {
            throw new IbmiPasswordCryptoException("IBM i password associated data is required");
        }
        return ("owner_user_id=" + ownerUserId + ";profile_id=" + profileId).getBytes(StandardCharsets.UTF_8);
    }
}
