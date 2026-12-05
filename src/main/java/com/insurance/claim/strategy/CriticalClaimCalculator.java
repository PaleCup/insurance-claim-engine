package com.insurance.claim.strategy;

import com.insurance.claim.entity.Policy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("CRITICAL")
public class CriticalClaimCalculator implements ClaimCalculator {

    @Override
    public BigDecimal calculate(Policy policy, BigDecimal claimAmount) {
        return policy.getCoverageAmount().setScale(2, RoundingMode.HALF_UP);
    }
}
