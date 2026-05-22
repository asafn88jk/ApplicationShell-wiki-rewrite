package com.leumitdb.api.admin.users;

import com.leumitdb.access.AdminUserController;
import com.leumitdb.access.UserApiException;
import com.leumitdb.access.UserErrorCode;
import com.leumitdb.access.dto.ErrorResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = AdminUserController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AdminUsersApiExceptionAdapter {

    @ExceptionHandler(UserApiException.class)
    ResponseEntity<ErrorResponse> handleUserApiException(UserApiException exception) {
        HttpStatus status = exception.errorCode() == UserErrorCode.USER_DUPLICATE_NAME
                ? HttpStatus.BAD_REQUEST
                : exception.status();
        return ResponseEntity.status(status)
                .body(new ErrorResponse(exception.errorCode().name(), exception.getMessage()));
    }
}
