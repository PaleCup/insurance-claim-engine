package com.insurance.claim.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.insurance.claim.common.Result;
import com.insurance.claim.dto.ClaimAuditDTO;
import com.insurance.claim.entity.ClaimOrder;
import com.insurance.claim.service.ClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    public Result<ClaimOrder> submitClaim(@RequestBody ClaimOrder request) {
        return Result.success(claimService.submitClaim(request));
    }

    @GetMapping("/{id}")
    public Result<ClaimOrder> getById(@PathVariable Long id) {
        return Result.success(claimService.getById(id));
    }

    @PutMapping("/{id}/audit")
    public Result<ClaimOrder> auditClaim(@PathVariable Long id, @RequestBody ClaimAuditDTO dto) {
        return Result.success(claimService.auditClaim(id, dto));
    }

    @GetMapping
    public Result<Page<ClaimOrder>> pageClaims(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long policyId) {
        return Result.success(claimService.pageClaims(pageNum, pageSize, status, policyId));
    }
}
