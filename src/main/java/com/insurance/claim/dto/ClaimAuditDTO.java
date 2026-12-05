package com.insurance.claim.dto;

import lombok.Data;

@Data
public class ClaimAuditDTO {
    /** 目标状态：APPROVED / REJECTED / PAID */
    private String targetStatus;
    /** 审核备注（可选） */
    private String remark;
}
