package com.artisantz.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PpnTaxCalculator implements TaxCalculator {
    private static final BigDecimal PPN_RATE = new BigDecimal("0.11");

    @Override
    public BigDecimal calculateTax(BigDecimal subtotal) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return subtotal.multiply(PPN_RATE).setScale(0, RoundingMode.HALF_UP);
    }
}
