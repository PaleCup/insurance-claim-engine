package com.insurance.claim.strategy;

import com.insurance.claim.entity.Policy;

import java.math.BigDecimal;

public interface ClaimCalculator {
    BigDecimal calculate(Policy policy, BigDecimal claimAmount);
}
