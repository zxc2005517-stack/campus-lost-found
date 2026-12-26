package com.campus.lostfound.service;

import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.config.CacheNames;
import com.campus.lostfound.dto.ItemDto;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.dto.ItemRequest;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.UserRepository;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.security.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final NoticeService notices;
    private final ClaimRepository claimRepository;
    private final ItemMapper itemMapper;

    public ItemService(NoticeService notices,
                       ItemRepository itemRepository,
                       CategoryRepository categoryRepository,
                       UserRepository userRepository,
                       ClaimRepository claimRepository,
                       ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.notices = notices;
        this.claimRepository = claimRepository;
        this.itemMapper = itemMapper;
    }

    @Transactional(readOnly = true)
    public PageResult<ItemDto> search(ItemQuery query) {
        int page = (query.getPage() == null || query.getPage() < 1) ? 1 : query.getPage();
        int size = query.getSize() == null ? 9 : Math.min(Math.max(query.getSize(), 1), 50);
        Pageable pageable = PageRequest.of(page - 1, size, resolveSort(query.getSort()));
        Page<ItemDto> result = itemRepository.findAll(buildSpecification(query), pageable).map(itemMapper::toDto);
        return PageResult.of(result);
    }

    @Transactional
    public ItemDto detail(Long id) {
        itemRepository.incrementViews(id);
        Item item = lockItem(id);
        CurrentUser user = AuthContext.get();
        return itemMapper.toDto(item, user != null && (user.isAdmin() || item.getOwner().getId().equals(user.id())));
    }

    Item lockItem(Long id) {
        return itemRepository.lockItem(id).orElseThrow(() -> BusinessException.notFound("物品不存在"));
    }

    @Transactional(readOnly = true)
    public PageResult<ItemDto> myItems(int page, int size) {
        CurrentUser currentUser = AuthContext.requireUser();
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(safePage - 1, safeSize);
        Page<ItemDto> result = itemRepository.findByOwnerIdOrderByCreatedAtDesc(currentUser.id(), pageable)
                .map(itemMapper::toDto);
        return PageResult.of(result);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    public ItemDto create(ItemRequest request) {
        CurrentUser currentUser = AuthContext.requireUser();
        User owner = userRepository.findById(currentUser.id())
                .orElseThrow(() -> BusinessException.unauthorized("用户不存在或已失效"));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> BusinessException.badRequest("所选分类不存在"));
        Item item = new Item();
        applyRequest(item, request, category);
        item.setOwner(owner);
        item.setStatus(ItemStatus.OPEN);
        item.setViewCount(0);
        itemRepository.save(item);
        return itemMapper.toDto(item, true);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    public ItemDto update(Long id, ItemRequest request) {
        CurrentUser currentUser = AuthContext.requireUser();
        Item item = lockItem(id);
        boolean admin = currentUser.role() == Role.ADMIN;
        if (!admin && !item.getOwner().getId().equals(currentUser.id())) {
            throw BusinessException.forbidden("只能修改自己发布的信息");
        }
        if (item.getStatus() == ItemStatus.HANDOVER || claimRepository.existsByItemId(id)) {
            throw BusinessException.badRequest("已有申请记录，不能修改物品信息");
        }
        if (item.getStatus() == ItemStatus.CLAIMED) {
            throw BusinessException.badRequest("已认领的物品不可修改");
        }
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> BusinessException.badRequest("所选分类不存在"));
        applyRequest(item, request, category);
        itemRepository.save(item);
        return itemMapper.toDto(item, true);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    public void delete(Long id) {
        CurrentUser currentUser = AuthContext.requireUser();
        Item item = lockItem(id);
        if (currentUser.role() != Role.ADMIN && !item.getOwner().getId().equals(currentUser.id())) {
            throw BusinessException.forbidden("只能删除自己发布的信息");
        }
        if (item.getStatus() == ItemStatus.CLAIMED || claimRepository.existsByItemId(id)) {
            throw BusinessException.badRequest("已完成或已有申请记录，请保留历史，可关闭未完成信息");
        }
        itemRepository.delete(item);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.STATISTICS, allEntries = true)
    public ItemDto updateStatus(Long id, ItemStatus status, String reason) {
        CurrentUser user = AuthContext.requireUser();
        Item item = lockItem(id);
        boolean owner = item.getOwner().getId().equals(user.id());
        if (!owner && !user.isAdmin()) throw BusinessException.forbidden("无权修改状态");
        if (item.getStatus() == ItemStatus.CLAIMED || item.getStatus() == ItemStatus.HANDOVER
                || status == ItemStatus.HANDOVER || status == item.getStatus()) {
            throw BusinessException.badRequest("请检查物品状态，交接中的物品需先处理交接");
        }
        if (status == ItemStatus.CLAIMED) {
            if (!owner || !StringUtils.hasText(reason)) throw BusinessException.forbidden("仅发布者可填写原因后确认找回或线下归还");
            if (item.getStatus() != ItemStatus.OPEN) throw BusinessException.badRequest("请先重新开启");
        }
        if (status != ItemStatus.OPEN) {
            for (Claim claim : claimRepository.findClaimsByItemId(id)) {
                if (claim.getStatus() == ClaimStatus.PENDING || claim.getStatus() == ClaimStatus.ACCEPTED
                        || claim.getStatus() == ClaimStatus.WAITING) {
                    boolean adopted = status == ItemStatus.CLAIMED && claim.getStatus() == ClaimStatus.ACCEPTED;
                    claim.setStatus(adopted ? ClaimStatus.APPROVED : ClaimStatus.ENDED);
                    claim.setReviewRemark(status == ItemStatus.CLOSED ? "信息已关闭" : "发布者已确认找回或归还");
                    claim.setReviewedAt(LocalDateTime.now());
                    notices.change(claim, claim.getReviewRemark());
                }
            }
        }
        String message = switch (status) {
            case OPEN -> "信息已重新开启";
            case CLOSED -> "信息已关闭";
            case CLAIMED -> "确认找回或归还 · " + reason.trim();
            case HANDOVER -> throw new IllegalStateException("交接须通过认领申请发起");
        };
        notices.record(item, null, item.getOwner().getId(), message);
        item.setStatus(status);
        itemRepository.save(item);
        return itemMapper.toDto(item, true);
    }

    @Transactional(readOnly = true)
    public Item getItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("物品信息不存在或已被删除"));
    }

    private Specification<Item> buildSpecification(ItemQuery query) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query.getType() != null) {
                predicates.add(cb.equal(root.get("type"), query.getType()));
            }
            if (query.getCategoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), query.getCategoryId()));
            }
            if (query.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), query.getStatus()));
            }
            if (StringUtils.hasText(query.getKeyword())) {
                String like = "%" + query.getKeyword().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), like),
                        cb.like(cb.lower(root.<String>get("description")), like),
                        cb.like(cb.lower(root.<String>get("location")), like)));
            }
            if (StringUtils.hasText(query.getLocation())) {
                String like = "%" + query.getLocation().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.<String>get("location")), like));
            }
            if (query.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("eventTime"), query.getStartDate().atStartOfDay()));
            }
            if (query.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("eventTime"), query.getEndDate().atTime(23, 59, 59)));
            }
            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Sort resolveSort(String sort) {
        if ("eventTime".equals(sort)) {
            return Sort.by(Sort.Order.desc("eventTime"), Sort.Order.desc("id"));
        }
        if ("views".equals(sort)) {
            return Sort.by(Sort.Order.desc("viewCount"), Sort.Order.desc("id"));
        }
        if ("oldest".equals(sort)) {
            return Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"));
        }
        return Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
    }

    private void applyRequest(Item item, ItemRequest request, Category category) {
        item.setType(request.type());
        item.setVerification(request.type() == com.campus.lostfound.entity.ItemType.FOUND ? request.verification() : null);
        item.setTitle(request.title().trim());
        item.setDescription(request.description().trim());
        item.setCategory(category);
        item.setLocation(request.location().trim());
        item.setEventTime(request.eventTime());
        item.setContact(request.contact().trim());
        item.setImageUrl(StringUtils.hasText(request.imageUrl()) ? request.imageUrl().trim() : null);
    }
}
