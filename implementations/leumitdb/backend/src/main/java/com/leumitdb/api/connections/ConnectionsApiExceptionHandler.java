package com.leumitdb.api.connections;

import com.leumitdb.access.UserApiException;
import com.leumitdb.access.dto.ErrorResponse;
import com.leumitdb.crypto.IbmiPasswordCryptoException;
import com.leumitdb.ibmi.profile.ConnectionProfileController;
import com.leumitdb.ibmi.profile.IbmiProfileErrorCode;
import com.leumitdb.ibmi.profile.IbmiProfileException;
import com.leumitdb.ibmi.runtime.IbmiRuntimeConnectionErrorCode;
import com.leumitdb.ibmi.runtime.IbmiRuntimeConnectionException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = {ConnectionsApiController.class, ConnectionProfileController.class})
public class ConnectionsApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ConnectionsApiValidationException.class)
    ResponseEntity<ErrorResponse> handleValidationException(ConnectionsApiValidationException exception) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        IbmiProfileErrorCode.IBMI_PROFILE_INVALID.name(),
                        exception.getMessage(),
                        exception.fieldErrors()));
    }

    @ExceptionHandler(IbmiProfileException.class)
    ResponseEntity<ErrorResponse> handleIbmiProfileException(IbmiProfileException exception) {
        return ResponseEntity.status(exception.status())
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(IbmiRuntimeConnectionException.class)
    ResponseEntity<ErrorResponse> handleRuntimeConnectionException(IbmiRuntimeConnectionException exception) {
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

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        IbmiProfileErrorCode.IBMI_PROFILE_INVALID.name(),
                        "Invalid request"));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {
        if (statusCode.is4xxClientError()) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(
                            IbmiProfileErrorCode.IBMI_PROFILE_INVALID.name(),
                            "Invalid request"));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        IbmiRuntimeConnectionErrorCode.LEUMITDB_INTERNAL_ERROR.name(),
                        "Connection request failed"));
    }
}
