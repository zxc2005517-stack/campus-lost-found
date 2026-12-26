package com.campus.lostfound.entity;

public enum ItemStatus {
    /** 待认领 / 寻找中 */
    OPEN, HANDOVER,
    /** 已认领 / 已归还 */
    CLAIMED,
    /** 已关闭 */
    CLOSED
}
