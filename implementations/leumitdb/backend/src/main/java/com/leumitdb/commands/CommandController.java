package com.leumitdb.commands;

import com.fasterxml.jackson.databind.JsonNode;
import com.leumitdb.access.CurrentUserResolver;
import com.leumitdb.access.LeumitUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leumitdb/commands")
public class CommandController {

    private static final Set<String> ANONYMOUS_COMMAND_IDS = Set.of("login", "logout");

    private final CurrentUserResolver currentUserResolver;
    private final LeumitDbCommandDispatcher dispatcher;

    public CommandController(CurrentUserResolver currentUserResolver, LeumitDbCommandDispatcher dispatcher) {
        this.currentUserResolver = currentUserResolver;
        this.dispatcher = dispatcher;
    }

    @PostMapping
    public ResponseEntity<LeumitDbCommandResultEnvelope> dispatch(
            @RequestBody JsonNode envelope,
            HttpServletRequest request,
            HttpServletResponse response) {
        String commandId = envelope == null || !envelope.has("commandId") ? null : envelope.get("commandId").asText(null);
        LeumitUser currentUser = ANONYMOUS_COMMAND_IDS.contains(commandId)
                ? null
                : currentUserResolver.requireCurrentUser();
        CommandDispatchResult result = dispatcher.dispatch(currentUser, envelope, request, response);
        return ResponseEntity.status(result.httpStatus()).body(result.envelope());
    }
}
