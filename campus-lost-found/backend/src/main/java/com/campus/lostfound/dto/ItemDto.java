package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;

import java.io.Serializable;
import java.time.LocalDateTime;

public record ItemDto(
        Long id,
        String title,
        String description,
        ItemType type,
        ItemStatus status,
        Long categoryId,
        String categoryName,
        String location,
        LocalDateTime eventTime,
        String contact,
        String imageUrl,
        int viewCount,
        Long ownerId,
        String ownerName,
        String ownerUsername,
        String verification,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) implements Serializable {
}
