package com.mycompany.lhmhanan;

import java.math.BigDecimal;

public class Operation extends Service {

    private static final BigDecimal THEATRE_FEE = new BigDecimal("500");
    public Operation(String description, BigDecimal fee, ServiceProvider provider) {
        super(description, fee, provider);
    }

    @Override
    public BigDecimal calculateFee() { return super.calculateFee().add(THEATRE_FEE); }

    @Override
    public boolean attractsPolicySurcharge() { return true; }
}
