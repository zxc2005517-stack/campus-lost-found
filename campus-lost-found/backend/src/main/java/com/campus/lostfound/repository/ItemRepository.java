package com.campus.lostfound.repository;

import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Item i where i.id = ?1")
    java.util.Optional<Item> lockItem(Long id);

    @org.springframework.data.jpa.repository.Modifying
    @Query("update Item i set i.viewCount = i.viewCount + 1 where i.id = ?1")
    void incrementViews(Long id);

    Page<Item> findByOwnerIdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);

    Page<Item> findByStatusOrderByCreatedAtDesc(ItemStatus status, Pageable pageable);

    long countByType(ItemType type);

    long countByStatus(ItemStatus status);

    long countByTypeAndStatus(ItemType type, ItemStatus status);

    long countByCategoryId(Long categoryId);

    long countByOwnerId(Long ownerId);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(LocalDateTime start, LocalDateTime end);

    @Query("select i.category.name, count(i) from Item i group by i.category.name order by count(i) desc")
    List<Object[]> countByCategory();

    @Query("select i.location, count(i) from Item i group by i.location order by count(i) desc")
    List<Object[]> countByLocation(Pageable pageable);
}
