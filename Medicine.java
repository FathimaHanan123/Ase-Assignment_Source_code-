package com.mycompany.lhmhanan;

import java.math.BigDecimal;

public class Medicine extends Service {

    public Medicine(String description, BigDecimal price) { super(description, price, null); }

    @Override
    public boolean attractsPolicySurcharge() { return true; }
}
