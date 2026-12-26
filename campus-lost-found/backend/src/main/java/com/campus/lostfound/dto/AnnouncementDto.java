package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Announcement;

import java.io.Serializable;
import java.time.LocalDateTime;

public record AnnouncementDto(
        Long id,
        String title,
        String content,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) implements Serializable {

    public static AnnouncementDto from(Announcement announcement) {
        return new AnnouncementDto(announcement.getId(), announcement.getTitle(), announcement.getContent(),
                announcement.isActive(), announcement.getCreatedAt(), announcement.getUpdatedAt());
    }
}
