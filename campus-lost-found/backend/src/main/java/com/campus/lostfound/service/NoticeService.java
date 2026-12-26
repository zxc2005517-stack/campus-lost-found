package com.campus.lostfound.service;

import com.campus.lostfound.entity.*;
import com.campus.lostfound.repository.*;
import com.campus.lostfound.security.AuthContext;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@EnableScheduling
public class NoticeService {
    private final NoticeRepository notices;
    private final ClaimRepository claims;

    public NoticeService(NoticeRepository notices, ClaimRepository claims) {
        this.notices = notices;
        this.claims = claims;
    }

    public void record(Item item, Claim claim, Long recipient, String message) {
        Notice notice = new Notice();
        notice.actor = AuthContext.get() == null ? null : AuthContext.get().id();
        notice.itemId = item.getId();
        notice.claimId = claim == null ? null : claim.getId();
        notice.recipient = recipient;
        notice.message = item.getTitle() + " · " + message;
        notices.save(notice);
    }

    public void change(Claim claim, String message) {
        Item item = claim.getItem();
        record(item, claim, claim.getApplicant().getId(), message);
        record(item, claim, item.getOwner().getId(), message);
    }

    @Scheduled(fixedDelay = 900000, initialDelay = 30000)
    @Transactional
    public void remind() {
        for (Claim claim : claims.findByStatusInAndReviewedAtBefore(
                List.of(ClaimStatus.HANDOVER, ClaimStatus.DELIVERED), LocalDateTime.now().minusHours(48))) {
            String text = "交接已等待 48 小时，请确认进度或申请介入";
            if (!notices.existsByClaimIdAndMessage(claim.getId(), claim.getItem().getTitle() + " · " + text))
                change(claim, text);
        }
    }
}
