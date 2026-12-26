package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemStatus;
import jakarta.validation.constraints.NotNull;

public record ItemStatusRequest(@NotNull(message = "物品状态不能为空") ItemStatus status, @jakarta.validation.constraints.Size(max=400) String reason) {
}
