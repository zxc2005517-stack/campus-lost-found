package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "请选择审核结果") Boolean approved,
        @Size(max = 500, message = "审核意见不能超过 500 个字符") String remark
) {
}
