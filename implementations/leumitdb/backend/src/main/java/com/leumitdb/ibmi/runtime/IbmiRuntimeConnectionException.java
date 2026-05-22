package com.leumitdb.ibmi.runtime;

import org.springframework.http.HttpStatus;

public class IbmiRuntimeConnectionException extends RuntimeException {

    private final HttpStatus status;
    private final IbmiRuntimeConnectionErrorCode errorCode;

    public IbmiRuntimeConnectionException(
            HttpStatus status,
            IbmiRuntimeConnectionErrorCode errorCode,
            String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus status() {
        return status;
    }

    public IbmiRuntimeConnectionErrorCode errorCode() {
        return errorCode;
    }

    public static IbmiRuntimeConnectionException unreachable(String message) {
        return new IbmiRuntimeConnectionException(
                HttpStatus.BAD_GATEWAY,
                IbmiRuntimeConnectionErrorCode.IBMI_CONNECTION_UNREACHABLE,
                safeConnectionMessage(message));
    }

    public static IbmiRuntimeConnectionException timeout(String message) {
        return new IbmiRuntimeConnectionException(
                HttpStatus.BAD_GATEWAY,
                IbmiRuntimeConnectionErrorCode.IBMI_CONNECTION_TIMEOUT,
                safeConnectionMessage(message));
    }

    public static IbmiRuntimeConnectionException authFailed() {
        return new IbmiRuntimeConnectionException(
                HttpStatus.BAD_GATEWAY,
                IbmiRuntimeConnectionErrorCode.IBMI_AUTH_FAILED,
                "IBM i sign-on failed for the saved profile credentials");
    }

    public static IbmiRuntimeConnectionException tlsFailed() {
        return new IbmiRuntimeConnectionException(
                HttpStatus.BAD_GATEWAY,
                IbmiRuntimeConnectionErrorCode.IBMI_TLS_FAILED,
                "TLS connection failed for the selected profile");
    }

    public static IbmiRuntimeConnectionException validationFailed() {
        return new IbmiRuntimeConnectionException(
                HttpStatus.BAD_GATEWAY,
                IbmiRuntimeConnectionErrorCode.IBMI_VALIDATION_FAILED,
                "IBM i connection opened but validation failed");
    }

    public static IbmiRuntimeConnectionException internalError() {
        return new IbmiRuntimeConnectionException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                IbmiRuntimeConnectionErrorCode.LEUMITDB_INTERNAL_ERROR,
                "Runtime connection request failed");
    }

    private static String safeConnectionMessage(String message) {
        if (message == null || message.isBlank()) {
            return "IBM i connection failed. Check host, TLS, and network.";
        }
        return message;
    }
}
