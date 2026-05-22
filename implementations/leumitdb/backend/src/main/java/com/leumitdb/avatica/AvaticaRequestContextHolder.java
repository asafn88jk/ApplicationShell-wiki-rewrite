package com.leumitdb.avatica;

import java.util.concurrent.Callable;
import org.springframework.stereotype.Component;

@Component
public class AvaticaRequestContextHolder {

    private final ThreadLocal<AvaticaRequestContext> current = new ThreadLocal<>();

    public AvaticaRequestContext requireCurrent() {
        AvaticaRequestContext context = current.get();
        if (context == null) {
            throw new AvaticaAuthenticationException(
                    AvaticaErrorCode.AVATICA_BAD_URL,
                    "Avatica request context is missing");
        }
        return context;
    }

    public <T> T callWith(AvaticaRequestContext context, Callable<T> action) throws Exception {
        current.set(context);
        try {
            return action.call();
        } finally {
            current.remove();
        }
    }
}
