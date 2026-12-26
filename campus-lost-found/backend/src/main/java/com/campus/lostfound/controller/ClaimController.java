package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResponse;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.ClaimDto;
import com.campus.lostfound.dto.ClaimRequest;
import com.campus.lostfound.dto.ReviewRequest;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.security.AdminOnly;
import com.campus.lostfound.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ApiResponse<ClaimDto> create(@Valid @RequestBody ClaimRequest request) {
        return ApiResponse.ok("认领申请已提交，请等待发布者处理", claimService.create(request));
    }

    @GetMapping("/my")
    public ApiResponse<List<ClaimDto>> myClaims() {
        return ApiResponse.ok(claimService.myClaims());
    }

    @GetMapping("/item/{itemId}")
    public ApiResponse<List<ClaimDto>> claimsForItem(@PathVariable Long itemId) {
        return ApiResponse.ok(claimService.claimsForItem(itemId));
    }

    @AdminOnly
    @GetMapping("/admin")
    public ApiResponse<PageResult<ClaimDto>> adminSearch(@RequestParam(required = false) ClaimStatus status,
                                                         @RequestParam(required = false) String keyword,
                                                         @RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(claimService.adminSearch(status, keyword, page, size));
    }

    @PatchMapping("/{id}/review")
    public ApiResponse<ClaimDto> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok(Boolean.TRUE.equals(request.approved()) ? "认领申请已通过" : "认领申请已驳回",
                claimService.review(id, request));
    }

    public record Action(String action, @jakarta.validation.constraints.Size(max = 400) String reason) {}

    @PatchMapping("/{id}/action")
    public ApiResponse<ClaimDto> action(@PathVariable Long id, @Valid @RequestBody Action request) {
        return ApiResponse.ok(claimService.act(id, request.action(), request.reason()));
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<ClaimDto> cancel(@PathVariable Long id) {
        return ApiResponse.ok("认领申请已取消", claimService.act(id, "withdraw", null));
    }
}
