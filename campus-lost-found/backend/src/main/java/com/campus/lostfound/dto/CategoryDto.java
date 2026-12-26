package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Category;

import java.io.Serializable;

public record CategoryDto(Long id, String name, String description) implements Serializable {

    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getId(), category.getName(), category.getDescription());
    }
}
