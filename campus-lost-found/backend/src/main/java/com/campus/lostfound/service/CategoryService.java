package com.campus.lostfound.service;

import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.config.CacheNames;
import com.campus.lostfound.dto.CategoryDto;
import com.campus.lostfound.dto.CategoryRequest;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ItemRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    public CategoryService(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Cacheable(cacheNames = CacheNames.CATEGORIES, key = "'all'")
    @Transactional(readOnly = true)
    public List<CategoryDto> list() {
        List<CategoryDto> result = new ArrayList<>();
        for (Category category : categoryRepository.findAll(Sort.by(Sort.Order.asc("id")))) {
            result.add(CategoryDto.from(category));
        }
        return result;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.CATEGORIES, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    })
    public CategoryDto create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw BusinessException.badRequest("分类名称已存在");
        }
        Category category = new Category();
        category.setName(name);
        category.setDescription(trimToNull(request.description()));
        categoryRepository.save(category);
        return CategoryDto.from(category);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.CATEGORIES, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    })
    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("分类不存在"));
        String name = request.name().trim();
        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw BusinessException.badRequest("分类名称已存在");
        }
        category.setName(name);
        category.setDescription(trimToNull(request.description()));
        categoryRepository.save(category);
        return CategoryDto.from(category);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.CATEGORIES, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    })
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("分类不存在"));
        long itemCount = itemRepository.countByCategoryId(id);
        if (itemCount > 0) {
            throw BusinessException.badRequest("该分类下还有 " + itemCount + " 条物品信息，无法删除");
        }
        categoryRepository.delete(category);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
