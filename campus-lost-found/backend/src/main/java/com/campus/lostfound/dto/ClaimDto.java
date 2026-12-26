package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;

import java.io.Serializable;
import java.time.LocalDateTime;

public record ClaimDto(
        Long id,
        Long itemId,
        String itemTitle,
        ItemType itemType,
        String itemImageUrl,
        ItemStatus itemStatus,
        Long applicantId,
        String applicantName,
        String applicantUsername,
        String ownerContact,
        String description,
        String contact,
        String imageUrl,
        ClaimStatus status,
        String reviewRemark,
        String reviewerName,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
) implements Serializable {
}
