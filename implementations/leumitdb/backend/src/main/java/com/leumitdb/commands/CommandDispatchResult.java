package com.leumitdb.commands;

import org.springframework.http.HttpStatus;

public record CommandDispatchResult(HttpStatus httpStatus, LeumitDbCommandResultEnvelope envelope) {}
