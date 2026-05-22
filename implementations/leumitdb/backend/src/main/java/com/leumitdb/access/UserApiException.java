package com.leumitdb.access;

import org.springframework.http.HttpStatus;

public class UserApiException extends RuntimeException {

    private final HttpStatus status;
    private final UserErrorCode errorCode;

    public UserApiException(HttpStatus status, UserErrorCode errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus status() {
        return status;
    }

    public UserErrorCode errorCode() {
        return errorCode;
    }

    public static UserApiException invalidLogin() {
        return new UserApiException(HttpStatus.UNAUTHORIZED, UserErrorCode.USER_INVALID_LOGIN, "Invalid username or password");
    }

    public static UserApiException disabled() {
        return new UserApiException(HttpStatus.UNAUTHORIZED, UserErrorCode.USER_DISABLED, "User is disabled");
    }

    public static UserApiException notAdmin() {
        return new UserApiException(HttpStatus.FORBIDDEN, UserErrorCode.USER_NOT_ADMIN, "Admin access is required");
    }

    public static UserApiException notFound() {
        return new UserApiException(HttpStatus.NOT_FOUND, UserErrorCode.USER_NOT_FOUND, "User was not found");
    }

    public static UserApiException duplicateName() {
        return new UserApiException(HttpStatus.CONFLICT, UserErrorCode.USER_DUPLICATE_NAME, "Username already exists");
    }

    public static UserApiException validationFailed(String message) {
        return new UserApiException(HttpStatus.BAD_REQUEST, UserErrorCode.USER_VALIDATION_FAILED, message);
    }
}
