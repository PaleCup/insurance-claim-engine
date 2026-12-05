package com.insurance.claim.enums;

import java.util.Set;

public enum ClaimStatus {
    DRAFT,          // 草稿
    PENDING_AUDIT,  // 待审核
    APPROVED,       // 已审核
    PAID,           // 已支付
    REJECTED;       // 已拒绝

    /**
     * 状态机流转规则：
     * DRAFT         -> PENDING_AUDIT
     * PENDING_AUDIT -> APPROVED / REJECTED
     * APPROVED      -> PAID
     * PAID / REJECTED 为终态，不可再流转
     */
    public boolean canTransitTo(ClaimStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case DRAFT -> target == PENDING_AUDIT;
            case PENDING_AUDIT -> Set.of(APPROVED, REJECTED).contains(target);
            case APPROVED -> target == PAID;
            case PAID, REJECTED -> false;
        };
    }

    public static ClaimStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        for (ClaimStatus status : values()) {
            if (status.name().equals(value.trim().toUpperCase())) {
                return status;
            }
        }
        return null;
    }
}
