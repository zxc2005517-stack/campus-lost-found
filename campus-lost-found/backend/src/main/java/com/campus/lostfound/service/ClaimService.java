package com.campus.lostfound.service;

import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.config.CacheNames;
import com.campus.lostfound.dto.ClaimDto;
import com.campus.lostfound.dto.ClaimRequest;
import com.campus.lostfound.dto.ReviewRequest;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.UserRepository;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.security.CurrentUser;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import static com.campus.lostfound.entity.ClaimStatus.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 认领申请 / 捡到线索业务：
 * 拾物信息下用户提交“认领申请”，失物信息下用户提交“捡到线索”，由发布者核对。
 */
@Service
public class ClaimService {

    private final NoticeService notices;
    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final ItemService itemService;

    public ClaimService(NoticeService notices,
                       ClaimRepository claimRepository,
                        UserRepository userRepository,
                        ItemService itemService) {
        this.notices = notices;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
        this.itemService = itemService;
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    public ClaimDto create(ClaimRequest request) {
        CurrentUser currentUser = AuthContext.requireUser();
        if (currentUser.isAdmin()) throw BusinessException.forbidden("管理员不能提交申请");
        Item item = itemService.lockItem(request.itemId());
        if (item.getOwner().getId().equals(currentUser.id())) {
            throw BusinessException.badRequest("不能对自己发布的信息提交申请");
        }
        if (item.getStatus() != ItemStatus.OPEN) {
            throw BusinessException.badRequest(item.getType() == ItemType.LOST
                    ? "该失物信息当前已找回或已关闭，不能继续提供线索"
                    : "该拾物信息正在交接、已认领或已关闭，不能继续申请认领");
        }
        if (claimRepository.existsByItemIdAndApplicantIdAndStatusIn(request.itemId(), currentUser.id(), List.of(PENDING, ACCEPTED, WAITING))) {
            throw BusinessException.badRequest("你已提交过申请，请等待发布者处理");
        }
        User applicant = userRepository.findById(currentUser.id())
                .orElseThrow(() -> BusinessException.unauthorized("用户不存在或已失效"));
        Claim claim = new Claim();
        claim.setItem(item);
        claim.setApplicant(applicant);
        claim.setDescription(request.description().trim());
        claim.setContact(request.contact().trim());
        claim.setImageUrl(StringUtils.hasText(request.imageUrl()) ? request.imageUrl().trim() : null);
        claim.setStatus(ClaimStatus.PENDING);
        claimRepository.save(claim);
        notices.record(item, claim, item.getOwner().getId(), "收到新申请或线索");
        notices.record(item, claim, currentUser.id(), "已提交，等待发布者处理");
        return toDto(claim);
    }

    @Transactional(readOnly = true)
    public List<ClaimDto> myClaims() {
        CurrentUser currentUser = AuthContext.requireUser();
        List<ClaimDto> result = new ArrayList<>();
        for (Claim claim : claimRepository.findMyClaims(currentUser.id())) {
            result.add(toDto(claim));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ClaimDto> claimsForItem(Long itemId) {
        CurrentUser currentUser = AuthContext.requireUser();
        Item item = itemService.getItem(itemId);
        boolean admin = currentUser.role() == Role.ADMIN;
        if (!admin && !item.getOwner().getId().equals(currentUser.id())) {
            throw BusinessException.forbidden("只能查看自己发布信息的申请记录");
        }
        List<ClaimDto> result = new ArrayList<>();
        for (Claim claim : claimRepository.findClaimsByItemId(itemId)) {
            result.add(toDto(claim));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public PageResult<ClaimDto> adminSearch(ClaimStatus status, String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        Page<Claim> claims = claimRepository.searchAdmin(status, normalizedKeyword,
                PageRequest.of(safePage - 1, safeSize));
        List<ClaimDto> content = new ArrayList<>();
        for (Claim claim : claims.getContent()) {
            content.add(toDto(claim));
        }
        return PageResult.of(content, claims.getTotalElements(), safePage, safeSize);
    }

    // 先锁物品，再读取申请。READ_COMMITTED 避免等待锁后仍读到旧的申请快照。
    private Claim lockedClaim(Long id) {
        Long itemId = claimRepository.itemIdFor(id).orElseThrow(() -> BusinessException.notFound("申请不存在"));
        itemService.lockItem(itemId);
        return claimRepository.findById(id).orElseThrow(() -> BusinessException.notFound("申请不存在"));
    }

    private void change(Claim claim, ClaimStatus status, String message) {
        claim.setStatus(status);
        claim.setReviewRemark(message);
        claim.setReviewedAt(LocalDateTime.now());
        notices.change(claim, message);
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    public ClaimDto review(Long id, ReviewRequest request) {
        Claim claim = lockedClaim(id);
        Item item = claim.getItem();
        CurrentUser user = AuthContext.requireUser();
        if (!item.getOwner().getId().equals(user.id()) || user.id().equals(claim.getApplicant().getId()))
            throw BusinessException.forbidden("仅发布者可核对他人的申请");
        if (item.getStatus() != ItemStatus.OPEN || claim.getStatus() != PENDING)
            throw BusinessException.badRequest("申请状态已变化，请刷新");
        claim.setReviewer(item.getOwner());
        String remark = request.remark();
        if (!request.approved()) {
            if (!StringUtils.hasText(remark)) throw BusinessException.badRequest("驳回申请时请填写审核意见");
            change(claim, REJECTED, remark.trim());
        } else if (item.getType() == ItemType.LOST) {
            change(claim, ACCEPTED, StringUtils.hasText(remark) ? remark : "线索已采纳，请联系失主");
        } else {
            item.setStatus(ItemStatus.HANDOVER);
            for (Claim other : claimRepository.findByItemIdAndStatus(item.getId(), PENDING)) {
                if (!other.getId().equals(id)) change(other, WAITING, "其他申请正在交接，请等待");
            }
            change(claim, HANDOVER, StringUtils.hasText(remark) ? remark : "已同意认领，请约定交接");
        }
        return toDto(claim);
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    public ClaimDto act(Long id, String action, String reason) {
        Claim claim = lockedClaim(id);
        Item item = claim.getItem();
        CurrentUser user = AuthContext.requireUser();
        boolean owner = item.getOwner().getId().equals(user.id());
        boolean applicant = claim.getApplicant().getId().equals(user.id());
        boolean mediator = user.isAdmin() && !owner && !applicant;
        ClaimStatus state = claim.getStatus();
        if (!owner && !applicant && !mediator) throw BusinessException.forbidden("无权处理");
        if ("withdraw".equals(action) && applicant && List.of(PENDING, WAITING, ACCEPTED).contains(state)) {
            change(claim, CANCELLED, "申请人已撤回");
        } else if ("invalid".equals(action) && owner && state == ACCEPTED) {
            change(claim, REJECTED, required(reason));
        } else if (item.getStatus() != ItemStatus.HANDOVER || !List.of(HANDOVER, DELIVERED, DISPUTED).contains(state)) {
            throw BusinessException.badRequest("当前状态不支持此操作");
        } else if ("deliver".equals(action) && owner && state == HANDOVER) {
            change(claim, DELIVERED, "拾获者已标记交付，请确认收到或申请介入");
        } else if ("dispute".equals(action) && (applicant || owner) && state != DISPUTED) {
            change(claim, DISPUTED, "申请管理员介入：" + required(reason));
        } else if ("confirm".equals(action) && applicant && state != DISPUTED
                || "resolve".equals(action) && mediator && state == DISPUTED) {
            item.setStatus(ItemStatus.CLAIMED);
            change(claim, APPROVED, applicant ? "失主已确认收到" : "管理员核实交付：" + required(reason));
            for (Claim other : claimRepository.findByItemIdAndStatus(item.getId(), WAITING))
                change(other, ENDED, "物品已被其他申请人认领");
        } else if ("release".equals(action) && (owner || applicant) && state == HANDOVER
                || "reopen".equals(action) && mediator && state == DISPUTED) {
            item.setStatus(ItemStatus.OPEN);
            change(claim, CANCELLED, "交接取消：" + required(reason));
            for (Claim other : claimRepository.findByItemIdAndStatus(item.getId(), WAITING))
                change(other, PENDING, "交接取消，已恢复待审核");
        } else {
            throw BusinessException.forbidden("无权操作或交接状态已变化");
        }
        return toDto(claim);
    }

    private String required(String reason) {
        if (!StringUtils.hasText(reason)) throw BusinessException.badRequest("请填写原因");
        return reason.trim();
    }

    private ClaimDto toDto(Claim claim) {
        Item item = claim.getItem();
        User applicant = claim.getApplicant();
        User reviewer = claim.getReviewer();
        return new ClaimDto(
                claim.getId(),
                item.getId(),
                item.getTitle(),
                item.getType(),
                item.getImageUrl(),
                item.getStatus(),
                applicant.getId(),
                applicant.getNickname(),
                applicant.getUsername(),
                List.of(ACCEPTED, HANDOVER, DELIVERED, DISPUTED).contains(claim.getStatus()) ? item.getContact() : null,
                claim.getDescription(),
                claim.getContact(),
                claim.getImageUrl(),
                claim.getStatus(),
                claim.getReviewRemark(),
                reviewer != null ? reviewer.getNickname() : null,
                claim.getCreatedAt(),
                claim.getReviewedAt()
        );
    }
}
