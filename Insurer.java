package com.mycompany.lhmhanan;

public interface Insurer {
    boolean verifyCover(String policyNumber);
}

InsurancePolicy.java
package com.mycompany.lhmhanan;

import java.math.BigDecimal;

public class InsurancePolicy {

    private final String policyNumber;
    private final BigDecimal coverageLimit;
    private final BigDecimal surchargeRate; // 0.10 means 10%
    private final Insurer insurer;
    public InsurancePolicy(String policyNumber, BigDecimal coverageLimit,
            BigDecimal surchargeRate, Insurer insurer) {
        if (coverageLimit.signum() < 0 || surchargeRate.signum() < 0)
            throw new IllegalArgumentException("Limit and rate cannot be negative"); this.policyNumber = policyNumber;
        this.coverageLimit = coverageLimit;
        this.surchargeRate = surchargeRate;
        this.insurer = insurer;
    }

    public BigDecimal getSurchargeRate() { return surchargeRate; }
    public boolean verify() { return insurer.verifyCover(policyNumber); }

    /** Cover is the estimate, capped at the policy limit. */
    public BigDecimal calculateCover(BigDecimal estimate) { return estimate.min(coverageLimit); }
}
