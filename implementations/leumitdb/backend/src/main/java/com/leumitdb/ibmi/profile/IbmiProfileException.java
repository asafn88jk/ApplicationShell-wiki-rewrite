package com.leumitdb.ibmi.profile;

import java.util.Map;
import org.springframework.http.HttpStatus;

public class IbmiProfileException extends RuntimeException {

    private final HttpStatus status;
    private final IbmiProfileErrorCode errorCode;
    private final Map<String, Object> target;

    public IbmiProfileException(HttpStatus status, IbmiProfileErrorCode errorCode, String message) {
        this(status, errorCode, message, null);
    }

    public IbmiProfileException(
            HttpStatus status,
            IbmiProfileErrorCode errorCode,
            String message,
            Map<String, Object> target) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.target = target;
    }

    public HttpStatus status() {
        return status;
    }

    public IbmiProfileErrorCode errorCode() {
        return errorCode;
    }

    public Map<String, Object> target() {
        return target;
    }

    public static IbmiProfileException notFound() {
        return new IbmiProfileException(HttpStatus.NOT_FOUND, IbmiProfileErrorCode.IBMI_PROFILE_NOT_FOUND, "Connection profile was not found");
    }

    public static IbmiProfileException duplicateName() {
        return new IbmiProfileException(HttpStatus.CONFLICT, IbmiProfileErrorCode.IBMI_PROFILE_DUPLICATE_NAME, "Connection profile name already exists");
    }

    public static IbmiProfileException invalid(String message) {
        return new IbmiProfileException(HttpStatus.BAD_REQUEST, IbmiProfileErrorCode.IBMI_PROFILE_INVALID, message);
    }

    public static IbmiProfileException invalid(String message, String field) {
        return new IbmiProfileException(
                HttpStatus.BAD_REQUEST,
                IbmiProfileErrorCode.IBMI_PROFILE_INVALID,
                message,
                Map.of("field", field));
    }

    public static IbmiProfileException internalError() {
        return new IbmiProfileException(HttpStatus.INTERNAL_SERVER_ERROR, IbmiProfileErrorCode.LEUMITDB_INTERNAL_ERROR, "Connection profile request failed");
    }
}
