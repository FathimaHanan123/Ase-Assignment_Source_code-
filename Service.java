package com.mycompany.lhmhanan;

import java.math.BigDecimal;

/** A chargeable item in a treatment course. */
public abstract class Service {

    private final String description;
    private final BigDecimal baseFee;
    private final ServiceProvider provider; // null when supplied by LHM (0..1)
    protected Service(String description, BigDecimal baseFee, ServiceProvider provider) {
        if (baseFee.signum() < 0) throw new IllegalArgumentException("Fee cannot be negative");
        this.description = description;
        this.baseFee = baseFee;
        this.provider = provider;
    }

    public String getDescription() { return description; }
    public ServiceProvider getProvider() { return provider; }

    /** Base fee plus any external provider surcharge. */
    public BigDecimal calculateFee() {
        return provider == null ? baseFee : baseFee.add(provider.getSurcharge()); }

    /** True if insurance policies add a surcharge to this type. */
    public boolean attractsPolicySurcharge() { return false; }
}
