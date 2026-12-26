package com.campus.lostfound.dto;

import java.io.Serializable;

public record AuthResponse(String token, UserDto user) implements Serializable {
}
