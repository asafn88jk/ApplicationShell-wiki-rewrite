package com.leumitdb.ibmi.runtime;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class HttpSessionActiveRuntimeConnectionStore implements ActiveRuntimeConnectionStore {

    private static final String ATTRIBUTE_NAME = HttpSessionActiveRuntimeConnectionStore.class.getName() + ".state";

    private final ObjectProvider<HttpServletRequest> requests;

    public HttpSessionActiveRuntimeConnectionStore(ObjectProvider<HttpServletRequest> requests) {
        this.requests = requests;
    }

    @Override
    public Optional<ActiveRuntimeConnectionState> get(UUID userId) {
        HttpServletRequest request = requests.getIfAvailable();
        if (request == null) {
            return Optional.empty();
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return Optional.empty();
        }
        Object value = session.getAttribute(ATTRIBUTE_NAME);
        if (!(value instanceof ActiveRuntimeConnectionState state)) {
            return Optional.empty();
        }
        if (!state.userId().equals(userId)) {
            session.removeAttribute(ATTRIBUTE_NAME);
            return Optional.empty();
        }
        return Optional.of(state);
    }

    @Override
    public void set(ActiveRuntimeConnectionState state) {
        HttpServletRequest request = requests.getIfAvailable();
        if (request == null) {
            throw IbmiRuntimeConnectionException.internalError();
        }
        request.getSession(true).setAttribute(ATTRIBUTE_NAME, state);
    }

    @Override
    public void clear(UUID userId) {
        HttpServletRequest request = requests.getIfAvailable();
        if (request == null) {
            return;
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object value = session.getAttribute(ATTRIBUTE_NAME);
        if (value == null || value instanceof ActiveRuntimeConnectionState state && state.userId().equals(userId)) {
            session.removeAttribute(ATTRIBUTE_NAME);
        }
    }
}
