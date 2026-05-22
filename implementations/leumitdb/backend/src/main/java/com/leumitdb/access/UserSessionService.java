package com.leumitdb.access;

import com.leumitdb.access.dto.LoginRequest;
import com.leumitdb.access.dto.LoginResponse;
import com.leumitdb.access.dto.UserView;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

@Service
public class UserSessionService {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public UserSessionService(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    public LoginResponse login(
            LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        } catch (DisabledException exception) {
            throw UserApiException.disabled();
        } catch (AuthenticationException exception) {
            throw UserApiException.invalidLogin();
        }

        HttpSession session = servletRequest.getSession(true);
        session.invalidate();
        session = servletRequest.getSession(true);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, servletRequest, servletResponse);
        Cookie cookie = new Cookie("leumitdb_session", session.getId());
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setSecure(servletRequest.isSecure());
        servletResponse.addCookie(cookie);

        LeumitPrincipal principal = (LeumitPrincipal) authentication.getPrincipal();
        UserView user = new UserView(principal.userId(), principal.username(), principal.enabled(), principal.admin());
        return new LoginResponse(user);
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        String secure = request.isSecure() ? "; Secure" : "";
        response.addHeader(HttpHeaders.SET_COOKIE, "leumitdb_session=; Max-Age=0; Path=/; HttpOnly; SameSite=Lax" + secure);
    }
}
