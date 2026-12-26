package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Role;
import com.campus.lostfound.entity.User;

import java.io.Serializable;
import java.time.LocalDateTime;

public record UserDto(
        Long id,
        String username,
        String nickname,
        String phone,
        Role role,
        boolean enabled,
        LocalDateTime createdAt
) implements Serializable {

    public static UserDto from(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getNickname(), user.getPhone(),
                user.getRole(), user.isEnabled(), user.getCreatedAt());
    }
}
