package com.campus.lostfound.service;

import com.campus.lostfound.config.CacheNames;
import com.campus.lostfound.dto.StatisticsDto;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.repository.AnnouncementRepository;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.UserRepository;
import com.campus.lostfound.entity.ClaimStatus;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ItemMapper itemMapper;

    public StatisticsService(ItemRepository itemRepository,
                             ClaimRepository claimRepository,
                             UserRepository userRepository,
                             CategoryRepository categoryRepository,
                             ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.itemMapper = itemMapper;
    }

    /**
     * 首页统计数据：结果缓存到 Redis，物品/认领/分类数据变更时清空缓存。
     */
    @Cacheable(cacheNames = CacheNames.STATISTICS, key = "'overview'")
    @Transactional(readOnly = true)
    public StatisticsDto overview() {
        long totalItems = itemRepository.count();
        long lostCount = itemRepository.countByType(ItemType.LOST);
        long foundCount = itemRepository.countByType(ItemType.FOUND);
        long openCount = itemRepository.countByStatus(ItemStatus.OPEN);
        long claimedCount = itemRepository.countByStatus(ItemStatus.CLAIMED);
        long closedCount = itemRepository.countByStatus(ItemStatus.CLOSED);
        long pendingClaims = claimRepository.countByStatus(ClaimStatus.PENDING);
        long totalUsers = userRepository.count();
        long categoryCount = categoryRepository.count();
        double successRate = totalItems == 0 ? 0.0 : Math.round(claimedCount * 1000.0 / totalItems) / 10.0;

        List<StatisticsDto.NameCount> categoryStats = itemRepository.countByCategory().stream()
                .map(row -> new StatisticsDto.NameCount((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toCollection(ArrayList::new));

        List<StatisticsDto.NameCount> topLocations = itemRepository.countByLocation(PageRequest.of(0, 5)).stream()
                .map(row -> new StatisticsDto.NameCount((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toCollection(ArrayList::new));

        List<StatisticsDto.MonthCount> monthlyStats = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = currentMonth.minusMonths(i);
            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
            long count = itemRepository.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(start, end);
            monthlyStats.add(new StatisticsDto.MonthCount(month.getYear() + "-" + String.format("%02d", month.getMonthValue()), count));
        }

        List<com.campus.lostfound.dto.ItemDto> recentItems = itemRepository
                .findByStatusOrderByCreatedAtDesc(ItemStatus.OPEN, PageRequest.of(0, 6))
                .getContent().stream()
                .map(itemMapper::toDto)
                .collect(Collectors.toCollection(ArrayList::new));

        return new StatisticsDto(totalItems, lostCount, foundCount, openCount, claimedCount, closedCount,
                pendingClaims, totalUsers, categoryCount, successRate, rate(ItemType.LOST, lostCount), rate(ItemType.FOUND, foundCount),
                claimRepository.countByStatus(ClaimStatus.DISPUTED), categoryStats, monthlyStats,
                topLocations, recentItems);
    }

    private double rate(ItemType type, long total) {
        return total == 0 ? 0 : Math.round(itemRepository.countByTypeAndStatus(type, ItemStatus.CLAIMED) * 1000.0 / total) / 10.0;
    }
}
