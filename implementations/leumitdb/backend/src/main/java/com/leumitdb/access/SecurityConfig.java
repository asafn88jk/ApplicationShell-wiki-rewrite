package com.leumitdb.access;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leumitdb.access.dto.ErrorResponse;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.SessionCookieConfig;
import java.io.IOException;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.boot.web.servlet.server.CookieSameSiteSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain leumitDbSecurityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        CookieCsrfTokenRepository csrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokenRepository.setCookieName("XSRF-TOKEN");
        csrfTokenRepository.setHeaderName("X-XSRF-TOKEN");

        http.securityMatcher(new OrRequestMatcher(
                        new AntPathRequestMatcher("/api/leumitdb/**"),
                        new AntPathRequestMatcher("/api/semantic-shell/**")))
                .csrf(csrf -> csrf.csrfTokenRepository(csrfTokenRepository))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(new AntPathRequestMatcher("/api/leumitdb/csrf", HttpMethod.GET.name())).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/semantic-shell/csrf", HttpMethod.GET.name())).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/leumitdb/login", HttpMethod.POST.name())).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/semantic-shell/login", HttpMethod.POST.name())).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/leumitdb/commands", HttpMethod.POST.name())).permitAll()
                        .anyRequest().authenticated())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(authenticationEntryPoint(objectMapper))
                        .accessDeniedHandler(accessDeniedHandler(objectMapper)));
        return http.build();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new LeumitPasswordEncoder();
    }

    @Bean
    ServletContextInitializer leumitSessionCookieInitializer() {
        return new ServletContextInitializer() {
            @Override
            public void onStartup(ServletContext servletContext) throws ServletException {
                SessionCookieConfig cookieConfig = servletContext.getSessionCookieConfig();
                cookieConfig.setName("leumitdb_session");
                cookieConfig.setHttpOnly(true);
            }
        };
    }

    @Bean
    CookieSameSiteSupplier leumitSessionSameSiteSupplier() {
        return CookieSameSiteSupplier.ofLax().whenHasName("leumitdb_session");
    }

    private static AuthenticationEntryPoint authenticationEntryPoint(ObjectMapper objectMapper) {
        return (request, response, exception) -> writeError(
                response,
                objectMapper,
                HttpServletResponseStatus.UNAUTHORIZED,
                UserErrorCode.USER_INVALID_LOGIN,
                "Invalid username or password");
    }

    private static AccessDeniedHandler accessDeniedHandler(ObjectMapper objectMapper) {
        return (request, response, exception) -> writeError(
                response,
                objectMapper,
                HttpServletResponseStatus.FORBIDDEN,
                UserErrorCode.USER_VALIDATION_FAILED,
                "Invalid request");
    }

    private static void writeError(
            jakarta.servlet.http.HttpServletResponse response,
            ObjectMapper objectMapper,
            HttpServletResponseStatus status,
            UserErrorCode errorCode,
            String message)
            throws IOException {
        response.setStatus(status.value);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), new ErrorResponse(errorCode.name(), message));
    }

    private enum HttpServletResponseStatus {
        UNAUTHORIZED(401),
        FORBIDDEN(403);

        private final int value;

        HttpServletResponseStatus(int value) {
            this.value = value;
        }
    }

    private static final class LeumitPasswordEncoder implements PasswordEncoder {
        private static final String BCRYPT_PREFIX = "{bcrypt}";
        private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(12);

        @Override
        public String encode(CharSequence rawPassword) {
            return BCRYPT_PREFIX + bcrypt.encode(rawPassword);
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            if (encodedPassword == null) {
                return false;
            }
            if (encodedPassword.startsWith(BCRYPT_PREFIX)) {
                return bcrypt.matches(rawPassword, encodedPassword.substring(BCRYPT_PREFIX.length()));
            }
            if (encodedPassword.startsWith("$2a$") || encodedPassword.startsWith("$2b$") || encodedPassword.startsWith("$2y$")) {
                return bcrypt.matches(rawPassword, encodedPassword);
            }
            return false;
        }
    }
}
