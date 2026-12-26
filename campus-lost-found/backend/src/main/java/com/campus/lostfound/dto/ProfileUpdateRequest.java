package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "昵称不能为空")
        @Size(max = 30, message = "昵称不能超过 30 个字符")
        String nickname,

        @Size(max = 20, message = "手机号不能超过 20 个字符")
        String phone
) {
}
