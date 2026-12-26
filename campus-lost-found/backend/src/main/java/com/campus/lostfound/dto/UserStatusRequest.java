package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotNull;

public record UserStatusRequest(@NotNull(message = "启用状态不能为空") Boolean enabled) {
}
