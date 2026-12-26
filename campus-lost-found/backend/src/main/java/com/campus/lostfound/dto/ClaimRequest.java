package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClaimRequest(
        @NotNull(message = "物品编号不能为空") Long itemId,

        @NotBlank(message = "请填写认领说明或捡到物品的描述")
        @Size(max = 1000, message = "说明内容不能超过 1000 个字符")
        String description,

        @NotBlank(message = "请填写联系方式")
        @Size(max = 100, message = "联系方式不能超过 100 个字符")
        String contact,

        @Size(max = 500, message = "图片地址过长")
        String imageUrl
) {
}
