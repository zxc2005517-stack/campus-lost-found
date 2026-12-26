package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResponse;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.ItemDto;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.dto.ItemRequest;
import com.campus.lostfound.dto.ItemStatusRequest;
import com.campus.lostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * 物品检索：按类型、分类、状态、关键词、地点、丢失/拾取时间范围筛选，支持分页和排序。
     */
    @GetMapping
    public ApiResponse<PageResult<ItemDto>> list(@ModelAttribute ItemQuery query) {
        return ApiResponse.ok(itemService.search(query));
    }

    @GetMapping("/my")
    public ApiResponse<PageResult<ItemDto>> myItems(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "9") int size) {
        return ApiResponse.ok(itemService.myItems(page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<ItemDto> detail(@PathVariable Long id) {
        return ApiResponse.ok(itemService.detail(id));
    }

    @PostMapping
    public ApiResponse<ItemDto> create(@Valid @RequestBody ItemRequest request) {
        return ApiResponse.ok("信息发布成功", itemService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ItemDto> update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return ApiResponse.ok("信息已更新", itemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return ApiResponse.ok("信息已删除", null);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ItemDto> updateStatus(@PathVariable Long id, @Valid @RequestBody ItemStatusRequest request) {
        return ApiResponse.ok("物品状态已更新", itemService.updateStatus(id, request.status(), request.reason()));
    }
}
