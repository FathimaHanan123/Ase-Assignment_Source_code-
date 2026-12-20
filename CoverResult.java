package com.mycompany.lhmhanan;

import java.math.BigDecimal;

public record CoverResult(BigDecimal insurerPays, boolean pending) {

    public BigDecimal clientShare(BigDecimal estimate) {
        return estimate.subtract(insurerPays);
    }
}

