package com.insurance.claim.strategy;

import com.insurance.claim.entity.Policy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("MEDICAL")
public class MedicalClaimCalculator implements ClaimCalculator {

    private static final BigDecimal RATE = new BigDecimal("0.80");

    @Override
    public BigDecimal calculate(Policy policy, BigDecimal claimAmount) {
        BigDecimal deductible = policy.getDeductible() == null ? BigDecimal.ZERO : policy.getDeductible();
        BigDecimal afterDeductible = claimAmount.subtract(deductible);
        if (afterDeductible.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal payout = afterDeductible.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
        return payout.min(policy.getCoverageAmount());
    }
}
