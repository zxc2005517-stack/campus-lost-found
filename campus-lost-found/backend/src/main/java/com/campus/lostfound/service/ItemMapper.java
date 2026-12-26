package com.campus.lostfound.service;

import com.campus.lostfound.dto.ItemDto;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ItemMapper {

    public ItemDto toDto(Item item) {
        return toDto(item, false);
    }

    public ItemDto toDto(Item item, boolean privileged) {
        Category category = item.getCategory();
        User owner = item.getOwner();
        return new ItemDto(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getType(),
                item.getStatus(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                item.getLocation(),
                item.getEventTime(),
                privileged ? item.getContact() : null,
                item.getImageUrl(),
                item.getViewCount(),
                owner != null ? owner.getId() : null,
                owner != null ? owner.getNickname() : null,
                privileged && owner != null ? owner.getUsername() : null,
                privileged ? item.getVerification() : null,
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
