package com.leumitdb.access.dto;

public record CsrfTokenResponse(String headerName, String parameterName, String token) {}
