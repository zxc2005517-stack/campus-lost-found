package com.campus.lostfound.common;

import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果，缓存到 Redis 时使用 JDK 序列化，因此需要实现 Serializable。
 */
public record PageResult<T>(List<T> content, long total, int page, int size, int totalPages)
        implements Serializable {

    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(page.getContent(), page.getTotalElements(),
                page.getNumber() + 1, page.getSize(), page.getTotalPages());
    }

    public static <T> PageResult<T> of(List<T> content, long total, int page, int size) {
        int totalPages = size <= 0 ? 0 : (int) Math.ceil((double) total / size);
        return new PageResult<>(content, total, page, size, totalPages);
    }
}
