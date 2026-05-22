package com.leumitdb.access;

import com.leumitdb.access.dto.CsrfTokenResponse;
import com.leumitdb.access.dto.UserView;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/leumitdb", "/api/semantic-shell"})
public class SelfUserController {

    private final CurrentUserResolver currentUserResolver;

    public SelfUserController(CurrentUserResolver currentUserResolver) {
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping("/csrf")
    public CsrfTokenResponse csrf(CsrfToken csrfToken) {
        return new CsrfTokenResponse(csrfToken.getHeaderName(), csrfToken.getParameterName(), csrfToken.getToken());
    }

    @GetMapping("/me")
    public UserView me() {
        return AdminUserService.toView(currentUserResolver.requireCurrentUser());
    }
}
