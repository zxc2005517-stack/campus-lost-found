package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ItemRequest(
        @NotNull(message = "请选择信息类型（失物/拾物）")
        ItemType type,

        @NotBlank(message = "标题不能为空")
        @Size(max = 100, message = "标题不能超过 100 个字符")
        String title,

        @NotBlank(message = "物品描述不能为空")
        @Size(max = 2000, message = "物品描述不能超过 2000 个字符")
        String description,

        @NotNull(message = "请选择物品分类")
        Long categoryId,

        @NotBlank(message = "丢失/拾取地点不能为空")
        @Size(max = 150, message = "地点不能超过 150 个字符")
        String location,

        @NotNull(message = "请选择丢失/拾取时间")
        @jakarta.validation.constraints.PastOrPresent(message = "时间不能晚于当前时间") LocalDateTime eventTime,

        @NotBlank(message = "联系方式不能为空")
        @Size(max = 100, message = "联系方式不能超过 100 个字符")
        String contact,

        @Size(max = 500, message = "图片地址过长")
        String imageUrl,
        @Size(max = 500) String verification
) {
}
