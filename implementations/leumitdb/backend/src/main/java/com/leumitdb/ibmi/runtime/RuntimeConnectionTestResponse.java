package com.leumitdb.ibmi.runtime;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RuntimeConnectionTestResponse(boolean success, ConnectionCheckResult operation) {}
