package com.leumitdb.crypto;

public class IbmiPasswordCryptoException extends RuntimeException {

    public IbmiPasswordCryptoException(String message) {
        super(message);
    }

    public IbmiPasswordCryptoException(String message, Throwable cause) {
        super(message, cause);
    }

    public boolean isConfigurationError() {
        String message = getMessage();
        return message != null && message.toLowerCase().contains("key") && message.toLowerCase().contains("configured");
    }
}
