package com.insurance.claim.controller;

import com.insurance.claim.common.Result;
import com.insurance.claim.entity.Policy;
import com.insurance.claim.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    @PostMapping
    public Result<Policy> createPolicy(@RequestBody Policy policy) {
        return Result.success(policyService.createPolicy(policy));
    }

    @GetMapping("/{id}")
    public Result<Policy> getById(@PathVariable Long id) {
        return Result.success(policyService.getById(id));
    }
}