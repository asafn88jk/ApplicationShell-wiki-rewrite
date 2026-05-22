package com.leumitdb.access;

import com.leumitdb.access.dto.UserView;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/leumitdb/users", "/api/semantic-shell/users"})
public class AdminUserController {

    private final AdminUserService users;

    public AdminUserController(AdminUserService users) {
        this.users = users;
    }

    @GetMapping
    public List<UserView> listUsers() {
        return users.listUsers();
    }
}
