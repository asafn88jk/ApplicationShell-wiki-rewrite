package com.leumitdb.ibmi.profile;

import com.leumitdb.access.UserApiException;
import com.leumitdb.access.dto.ErrorResponse;
import com.leumitdb.crypto.IbmiPasswordCryptoException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice(basePackages = "com.leumitdb.ibmi.profile")
public class ConnectionProfileExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(IbmiProfileException.class)
    ResponseEntity<ErrorResponse> handleIbmiProfileException(IbmiProfileException exception) {
        return ResponseEntity.status(exception.status())
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(UserApiException.class)
    ResponseEntity<ErrorResponse> handleUserApiException(UserApiException exception) {
        if (exception.status() == HttpStatus.UNAUTHORIZED) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(
                            IbmiProfileErrorCode.LEUMITDB_UNAUTHORIZED.name(),
                            "Missing, invalid, or disabled LeumitDB session"));
        }
        return ResponseEntity.status(exception.status())
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(IbmiPasswordCryptoException.class)
    ResponseEntity<ErrorResponse> handleCryptoException(IbmiPasswordCryptoException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        IbmiProfileErrorCode.LEUMITDB_INTERNAL_ERROR.name(),
                        "Connection profile request failed"));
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
                    .body(new ErrorResponse(IbmiProfileErrorCode.IBMI_PROFILE_INVALID.name(), "Invalid request"));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        IbmiProfileErrorCode.LEUMITDB_INTERNAL_ERROR.name(),
                        "Connection profile request failed"));
    }
}
