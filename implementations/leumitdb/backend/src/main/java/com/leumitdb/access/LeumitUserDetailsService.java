package com.leumitdb.access;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class LeumitUserDetailsService implements UserDetailsService {

    private final LeumitUserRepository users;

    public LeumitUserDetailsService(LeumitUserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return users.findByUsernameIgnoreCase(username)
                .map(user -> new LeumitPrincipal(
                        user.getId(),
                        user.getUsername(),
                        user.getPasswordHash(),
                        user.isEnabled(),
                        user.isAdmin()))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password"));
    }
}
