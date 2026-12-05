package com.insurance.claim.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.insurance.claim.entity.Policy;
import com.insurance.claim.enums.PolicyType;
import com.insurance.claim.exception.BusinessException;
import com.insurance.claim.mapper.PolicyMapper;
import com.insurance.claim.service.CustomerService;
import com.insurance.claim.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PolicyServiceImpl extends ServiceImpl<PolicyMapper, Policy> implements PolicyService {

    private final CustomerService customerService;

    @Override
    public Policy createPolicy(Policy policy) {
        // 1. 校验必填参数
        if (policy.getCustomerId() == null) {
            throw new BusinessException(400, "客户ID不能为空");
        }
        if (policy.getCoverageAmount() == null || policy.getCoverageAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "保额上限必须大于0");
        }
        BigDecimal deductible = policy.getDeductible() == null ? BigDecimal.ZERO : policy.getDeductible();
        if (deductible.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "免赔额不能小于0");
        }

        // 2. 校验险种（只允许 MEDICAL / ACCIDENT / CRITICAL）
        String insuranceType = policy.getInsuranceType() == null ? null : policy.getInsuranceType().trim().toUpperCase();
        if (!PolicyType.isValue(insuranceType)) {
            throw new BusinessException(400, "不支持的险种类型，仅支持: MEDICAL, ACCIDENT, CRITICAL");
        }

        // 3. 校验客户是否存在
        if (customerService.getById(policy.getCustomerId()) == null) {
            throw new BusinessException(400, "客户不存在，customerId=" + policy.getCustomerId());
        }

        // 4. 校验保单号（未传则自动生成；传了则判重）
        String policyNo = StringUtils.hasText(policy.getPolicyNo())
                ? policy.getPolicyNo().trim()
                : "POL-" + System.currentTimeMillis();
        if (this.exists(new LambdaQueryWrapper<Policy>().eq(Policy::getPolicyNo, policyNo))) {
            throw new BusinessException(400, "保单号已存在: " + policyNo);
        }

        // 5. 组装并落库
        Policy newPolicy = new Policy();
        newPolicy.setPolicyNo(policyNo);
        newPolicy.setCustomerId(policy.getCustomerId());
        newPolicy.setInsuranceType(insuranceType);
        newPolicy.setCoverageAmount(policy.getCoverageAmount());
        newPolicy.setDeductible(deductible);
        newPolicy.setStatus("ACTIVE");
        this.save(newPolicy);
        return newPolicy;
    }
}