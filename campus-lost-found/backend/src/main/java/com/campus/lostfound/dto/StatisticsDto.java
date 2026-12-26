package com.campus.lostfound.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 首页招领统计与可视化数据。
 */
public record StatisticsDto(
        long totalItems,
        long lostCount,
        long foundCount,
        long openCount,
        long claimedCount,
        long closedCount,
        long pendingClaims,
        long totalUsers,
        long categoryCount,
        double successRate,
        double lostRate, double foundRate, long disputes,
        List<NameCount> categoryStats,
        List<MonthCount> monthlyStats,
        List<NameCount> topLocations,
        List<ItemDto> recentItems
) implements Serializable {

    public record NameCount(String name, long count) implements Serializable {
    }

    public record MonthCount(String month, long count) implements Serializable {
    }
}
