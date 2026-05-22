package com.leumitdb.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class AesGcmIbmiPasswordEncryptorTest {

    private static final String KEY_32_BYTES_BASE64 = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @Test
    void encryptsPasswordWithVersionedEnvelopeAndDecryptsWithMatchingAssociatedData() {
        AesGcmIbmiPasswordEncryptor encryptor = encryptor();
        UUID ownerUserId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();

        String encrypted = encryptor.encrypt("sentinel-password", ownerUserId, profileId);

        assertThat(encrypted).startsWith("v1:test-key:");
        assertThat(encrypted).doesNotContain("sentinel-password");
        assertThat(encrypted.split(":")).hasSize(4);
        assertThat(encryptor.decrypt(encrypted, ownerUserId, profileId)).isEqualTo("sentinel-password");
    }

    @Test
    void refusesDecryptWhenOwnerOrProfileAssociatedDataDiffers() {
        AesGcmIbmiPasswordEncryptor encryptor = encryptor();
        UUID ownerUserId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        String encrypted = encryptor.encrypt("sentinel-password", ownerUserId, profileId);

        assertThatThrownBy(() -> encryptor.decrypt(encrypted, UUID.randomUUID(), profileId))
                .isInstanceOf(IbmiPasswordCryptoException.class);
        assertThatThrownBy(() -> encryptor.decrypt(encrypted, ownerUserId, UUID.randomUUID()))
                .isInstanceOf(IbmiPasswordCryptoException.class);
    }

    private static AesGcmIbmiPasswordEncryptor encryptor() {
        IbmiPasswordCryptoProperties properties = new IbmiPasswordCryptoProperties();
        properties.setActiveKeyId("test-key");
        properties.setActiveKey(KEY_32_BYTES_BASE64);
        return new AesGcmIbmiPasswordEncryptor(properties);
    }
}
