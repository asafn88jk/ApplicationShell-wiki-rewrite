package com.leumitdb.avatica;

public class AvaticaAuthenticationException extends RuntimeException {

    private final AvaticaErrorCode errorCode;

    public AvaticaAuthenticationException(AvaticaErrorCode errorCode, String message) {
        super(errorCode.name() + ": " + message);
        this.errorCode = errorCode;
    }

    public AvaticaErrorCode errorCode() {
        return errorCode;
    }
}
