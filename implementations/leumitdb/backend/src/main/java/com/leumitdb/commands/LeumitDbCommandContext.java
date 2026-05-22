package com.leumitdb.commands;

import com.leumitdb.access.LeumitUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public record LeumitDbCommandContext(
        LeumitUser user,
        HttpServletRequest servletRequest,
        HttpServletResponse servletResponse) {

    public LeumitUser requireUser() {
        if (user == null) {
            throw new IllegalStateException("Command requires an authenticated user");
        }
        return user;
    }
}
