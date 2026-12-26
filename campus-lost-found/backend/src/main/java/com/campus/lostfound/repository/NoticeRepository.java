package com.campus.lostfound.repository;

import com.campus.lostfound.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findTop50ByRecipientOrderByIdDesc(Long recipient);
    boolean existsByClaimIdAndMessage(Long claimId, String message);
}
