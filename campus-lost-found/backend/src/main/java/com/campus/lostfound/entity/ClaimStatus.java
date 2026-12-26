package com.campus.lostfound.entity;

public enum ClaimStatus {
    /** 待审核 */
    PENDING,
    WAITING, HANDOVER, DELIVERED, DISPUTED, ACCEPTED, ENDED,
    /** 已完成 */
    APPROVED,
    /** 审核驳回 */
    REJECTED,
    /** 已取消 / 已失效 */
    CANCELLED
}
