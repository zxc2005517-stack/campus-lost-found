package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResponse;
import com.campus.lostfound.repository.NoticeRepository;
import com.campus.lostfound.security.AuthContext;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    private final NoticeRepository notices;

    public NoticeController(NoticeRepository notices) { this.notices = notices; }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.ok(notices.findTop50ByRecipientOrderByIdDesc(AuthContext.requireUser().id()));
    }

    @PatchMapping("/{id}")
    public ApiResponse<Void> read(@PathVariable Long id) {
        Long user = AuthContext.requireUser().id();
        notices.findById(id).filter(n -> user.equals(n.recipient)).ifPresent(n -> {
            n.seen = true;
            notices.save(n);
        });
        return ApiResponse.ok("已读", null);
    }
}
