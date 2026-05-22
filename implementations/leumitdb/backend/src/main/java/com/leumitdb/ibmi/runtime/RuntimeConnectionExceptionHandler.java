package com.leumitdb.ibmi.runtime;

import com.leumitdb.access.UserApiException;
import com.leumitdb.access.dto.ErrorResponse;
import com.leumitdb.crypto.IbmiPasswordCryptoException;
import com.leumitdb.ibmi.profile.IbmiProfileException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.leumitdb.ibmi.runtime")
public class RuntimeConnectionExceptionHandler {

    @ExceptionHandler(IbmiRuntimeConnectionException.class)
    ResponseEntity<ErrorResponse> handleRuntimeConnectionException(IbmiRuntimeConnectionException exception) {
        return ResponseEntity.status(exception.status())
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(IbmiProfileException.class)
    ResponseEntity<ErrorResponse> handleProfileException(IbmiProfileException exception) {
        return ResponseEntity.status(exception.status())
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(UserApiException.class)
    ResponseEntity<ErrorResponse> handleUserApiException(UserApiException exception) {
        if (exception.status() == HttpStatus.UNAUTHORIZED) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(
                            IbmiRuntimeConnectionErrorCode.LEUMITDB_UNAUTHORIZED.name(),
                            "Missing, invalid, or disabled LeumitDB session"));
        }
        return ResponseEntity.status(exception.status())
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(IbmiPasswordCryptoException.class)
    ResponseEntity<ErrorResponse> handleCryptoException(IbmiPasswordCryptoException exception) {
        String message = exception.isConfigurationError()
                ? "Backend IBM i password encryption key is not configured. Set LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY."
                : "IBM i password credential storage failed";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        IbmiRuntimeConnectionErrorCode.LEUMITDB_INTERNAL_ERROR.name(),
                        message));
    }
}
