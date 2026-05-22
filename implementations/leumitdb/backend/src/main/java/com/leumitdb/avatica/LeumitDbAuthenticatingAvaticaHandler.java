package com.leumitdb.avatica;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.calcite.avatica.remote.Service;
import org.apache.calcite.avatica.server.AvaticaHandler;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.handler.HandlerWrapper;

public class LeumitDbAuthenticatingAvaticaHandler extends HandlerWrapper implements AvaticaHandler {

    private final AvaticaHandler delegate;
    private final AvaticaUrlPathParser pathParser;
    private final LeumitDbUserAuthenticator authenticator;
    private final AvaticaRequestContextHolder contextHolder;

    public LeumitDbAuthenticatingAvaticaHandler(
            AvaticaHandler delegate,
            AvaticaUrlPathParser pathParser,
            LeumitDbUserAuthenticator authenticator,
            AvaticaRequestContextHolder contextHolder) {
        setHandler(delegate);
        this.delegate = delegate;
        this.pathParser = pathParser;
        this.authenticator = authenticator;
        this.contextHolder = contextHolder;
    }

    @Override
    public void handle(
            String target,
            Request baseRequest,
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException, ServletException {
        try {
            AvaticaUrlParts urlParts = pathParser.parse(request.getRequestURI());
            BasicCredentials credentials = basicCredentials(request.getHeader("Authorization"));
            AvaticaUser user = authenticator.authenticate(credentials.username(), credentials.password());
            contextHolder.callWith(
                    new AvaticaRequestContext(urlParts, user),
                    () -> {
                        delegate.handle(target, baseRequest, request, response);
                        return null;
                    });
        } catch (AvaticaAuthenticationException exception) {
            writeError(response, exception);
            baseRequest.setHandled(true);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }

    @Override
    public void setServerRpcMetadata(Service.RpcMetadataResponse metadata) {
        delegate.setServerRpcMetadata(metadata);
    }

    private static int statusFor(AvaticaAuthenticationException exception) {
        return switch (exception.errorCode()) {
            case AVATICA_BAD_URL -> 400;
            case AVATICA_LOGIN_FAILED -> 401;
            case AVATICA_PROFILE_NOT_FOUND, AVATICA_VDB_NOT_PUBLISHED -> 404;
        };
    }

    private static void writeError(HttpServletResponse response, AvaticaAuthenticationException exception)
            throws IOException {
        response.setStatus(statusFor(exception));
        response.setContentType("text/plain");
        if (exception.errorCode() == AvaticaErrorCode.AVATICA_LOGIN_FAILED) {
            response.setHeader("WWW-Authenticate", "Basic realm=\"LeumitDB Avatica\"");
        }
        response.getWriter().write(exception.errorCode().name());
    }

    private static BasicCredentials basicCredentials(String authorization) {
        if (authorization == null || !authorization.startsWith("Basic ")) {
            throw new AvaticaAuthenticationException(
                    AvaticaErrorCode.AVATICA_LOGIN_FAILED,
                    "Avatica Basic authentication is required");
        }
        try {
            String decoded = new String(
                    Base64.getDecoder().decode(authorization.substring("Basic ".length()).trim()),
                    StandardCharsets.UTF_8);
            int separator = decoded.indexOf(':');
            if (separator <= 0) {
                throw new IllegalArgumentException("missing separator");
            }
            return new BasicCredentials(decoded.substring(0, separator), decoded.substring(separator + 1));
        } catch (IllegalArgumentException exception) {
            throw new AvaticaAuthenticationException(
                    AvaticaErrorCode.AVATICA_LOGIN_FAILED,
                    "Avatica Basic authentication is invalid");
        }
    }

    private record BasicCredentials(String username, String password) {}
}
