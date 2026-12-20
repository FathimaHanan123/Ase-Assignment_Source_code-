package com.mycompany.lhmhanan;

import java.math.BigDecimal;

public class ServiceProvider {

    private final String name;
    private final BigDecimal surcharge;
    public ServiceProvider(String name, BigDecimal surcharge) {
        if (surcharge.signum() < 0) throw new IllegalArgumentException("Surcharge cannot be negative");
        this.name = name;
        this.surcharge = surcharge;
    }

    public String getName() { return name; }
    public BigDecimal getSurcharge() { return surcharge; }
}
