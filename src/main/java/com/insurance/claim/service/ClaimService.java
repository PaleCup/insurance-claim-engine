package com.insurance.claim.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.IService;
import com.insurance.claim.dto.ClaimAuditDTO;
import com.insurance.claim.entity.ClaimOrder;

public interface ClaimService extends IService<ClaimOrder> {
    ClaimOrder submitClaim(ClaimOrder request);

    ClaimOrder auditClaim(Long id, ClaimAuditDTO dto);

    Page<ClaimOrder> pageClaims(long pageNum, long pageSize, String status, Long policyId);
}
