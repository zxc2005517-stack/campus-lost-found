package com.campus.lostfound.repository;

import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long>, JpaSpecificationExecutor<Claim> {

    @Query("select c.item.id from Claim c where c.id = ?1")
    java.util.Optional<Long> itemIdFor(Long id);

    boolean existsByItemId(Long id);
    boolean existsByItemIdAndApplicantIdAndStatusIn(Long itemId, Long applicantId, List<ClaimStatus> statuses);

    List<Claim> findByStatusInAndReviewedAtBefore(List<ClaimStatus> states, java.time.LocalDateTime time);

    long countByStatus(ClaimStatus status);

    List<Claim> findByItemIdAndStatus(Long itemId, ClaimStatus status);

    @Query("""
            select c from Claim c
            join fetch c.item i
            join fetch c.applicant a
            left join fetch c.reviewer
            where c.applicant.id = :applicantId
            order by c.createdAt desc
            """)
    List<Claim> findMyClaims(@Param("applicantId") Long applicantId);

    @Query("""
            select c from Claim c
            join fetch c.item i
            join fetch c.applicant a
            left join fetch c.reviewer
            where i.id = :itemId
            order by c.createdAt desc
            """)
    List<Claim> findClaimsByItemId(@Param("itemId") Long itemId);

    @Query("""
            select c from Claim c
            join fetch c.item i
            join fetch c.applicant a
            left join fetch c.reviewer
            where (:status is null or c.status = :status)
              and (:keyword is null or :keyword = ''
                   or lower(i.title) like lower(concat('%', :keyword, '%'))
                   or lower(a.nickname) like lower(concat('%', :keyword, '%'))
                   or lower(a.username) like lower(concat('%', :keyword, '%')))
            order by c.createdAt desc
            """)
    Page<Claim> searchAdmin(@Param("status") ClaimStatus status, @Param("keyword") String keyword, Pageable pageable);


}
