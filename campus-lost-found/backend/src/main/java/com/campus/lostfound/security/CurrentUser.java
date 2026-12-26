package com.campus.lostfound.security;

import com.campus.lostfound.entity.Role;

public record CurrentUser(Long id, String username, String nickname, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
