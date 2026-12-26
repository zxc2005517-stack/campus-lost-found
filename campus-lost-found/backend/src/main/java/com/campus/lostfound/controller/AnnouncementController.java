package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResponse;
import com.campus.lostfound.dto.AnnouncementDto;
import com.campus.lostfound.dto.AnnouncementRequest;
import com.campus.lostfound.security.AdminOnly;
import com.campus.lostfound.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResponse<List<AnnouncementDto>> activeList() {
        return ApiResponse.ok(announcementService.activeList());
    }

    @AdminOnly
    @GetMapping("/all")
    public ApiResponse<List<AnnouncementDto>> adminList() {
        return ApiResponse.ok(announcementService.adminList());
    }

    @AdminOnly
    @PostMapping
    public ApiResponse<AnnouncementDto> create(@Valid @RequestBody AnnouncementRequest request) {
        return ApiResponse.ok("公告已发布", announcementService.create(request));
    }

    @AdminOnly
    @PutMapping("/{id}")
    public ApiResponse<AnnouncementDto> update(@PathVariable Long id, @Valid @RequestBody AnnouncementRequest request) {
        return ApiResponse.ok("公告已更新", announcementService.update(id, request));
    }

    @AdminOnly
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return ApiResponse.ok("公告已删除", null);
    }
}
