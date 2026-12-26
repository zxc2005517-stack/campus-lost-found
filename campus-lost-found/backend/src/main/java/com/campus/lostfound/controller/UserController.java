package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResponse;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.UserDto;
import com.campus.lostfound.dto.UserStatusRequest;
import com.campus.lostfound.security.AdminOnly;
import com.campus.lostfound.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminOnly
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResult<UserDto>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(userService.list(keyword, page, size));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<UserDto> updateStatus(@PathVariable Long id,
                                             @Valid @RequestBody UserStatusRequest request) {
        return ApiResponse.ok("用户状态已更新", userService.updateStatus(id, request.enabled()));
    }

    @PatchMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return ApiResponse.ok("密码已重置为 123456", null);
    }
}
